package cn.royan.ornithedliteloader.loader;

import com.mumfrey.liteloader.interfaces.LoadableMod;
import com.mumfrey.liteloader.interfaces.MixinContainer;
import com.mumfrey.liteloader.launch.InjectionStrategy;
import com.mumfrey.liteloader.launch.LoaderEnvironment;
import cn.royan.ornithedliteloader.util.Log;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraft.launchwrapper.LaunchClassLoader;

/**
 * A litemod container backed by the jar remapped by Mod Remapping API.
 */
public class FabricLoadableModFile implements LoadableMod<File>, MixinContainer<File>
{
    private final File file;
    private final Map<String, Object> metadata;
    private final boolean valid;
    private final String modName;
    private final String displayName;
    private final String version;
    private final String author;
    private final String targetVersion;
    private final float revision;
    private final InjectionStrategy injectionStrategy;
    private final Set<String> dependencies = new HashSet<String>();
    private final Set<String> requiredAPIs = new HashSet<String>();
    private final Set<String> missingDependencies = new HashSet<String>();
    private final Set<String> missingAPIs = new HashSet<String>();
    private final Set<String> mixinConfigs = new HashSet<String>();
    private final List<Throwable> mixinErrors = new ArrayList<Throwable>();
    private final List<String> classTransformerClassNames = new ArrayList<String>();
    private boolean injected;
    private List<String> classNames;

    public FabricLoadableModFile(File file, String metadataJson)
    {
        this.file = file;
        Map<String, Object> parsed = LiteModMetadata.parse(metadataJson);
        this.metadata = parsed == null ? new HashMap<String, Object>() : parsed;
        this.valid = parsed != null;

        String defaultName = file.getName().replaceAll("[^a-zA-Z0-9]", "");
        if (defaultName.isEmpty())
        {
            defaultName = "Litemod";
        }
        this.modName = LiteModMetadata.getString(this.metadata, "name", defaultName);
        this.displayName = LiteModMetadata.getString(this.metadata, "displayName", this.modName);
        this.version = LiteModMetadata.getString(this.metadata, "version", "Unknown");
        this.author = LiteModMetadata.getString(this.metadata, "author", "Unknown");

        String mcVersion = LiteModMetadata.getString(this.metadata, "mcversion", "*");
        this.targetVersion = mcVersion == null || mcVersion.isEmpty() ? "*" : mcVersion;

        float parsedRevision = 0.0F;
        try
        {
            String revisionValue = LiteModMetadata.getString(this.metadata, "revision", null);
            if (revisionValue != null && !revisionValue.isEmpty() && !"*".equals(revisionValue) && !"?".equals(revisionValue))
            {
                parsedRevision = Float.parseFloat(revisionValue);
            }
        }
        catch (Exception ignored)
        {
        }
        this.revision = parsedRevision;
        this.injectionStrategy = InjectionStrategy.parseStrategy(LiteModMetadata.getString(this.metadata, "injectAt", null), InjectionStrategy.DEFAULT);
        this.dependencies.addAll(LiteModMetadata.getList(this.metadata, "dependsOn", ","));
        this.requiredAPIs.addAll(LiteModMetadata.getList(this.metadata, "requiredAPIs", ","));
        this.mixinConfigs.addAll(LiteModMetadata.getList(this.metadata, "mixinConfigs", ","));
        this.classTransformerClassNames.addAll(LiteModMetadata.getList(this.metadata, "classTransformerClasses", ","));
        this.readManifestMixinConfigs();
    }

    /**
     * Older litemods may declare MixinConfigs in META-INF/MANIFEST.MF rather than litemod.json.
     */
    private void readManifestMixinConfigs()
    {
        if (!this.file.isFile())
        {
            return;
        }
        try (JarFile jar = new JarFile(this.file))
        {
            Manifest manifest = jar.getManifest();
            if (manifest == null)
            {
                return;
            }
            String configs = manifest.getMainAttributes().getValue("MixinConfigs");
            if (configs == null)
            {
                return;
            }
            for (String config : configs.split(","))
            {
                config = config.trim();
                if (!config.isEmpty())
                {
                    this.mixinConfigs.add(config);
                }
            }
        }
        catch (IOException ignored)
        {
        }
    }

    public List<String> getClassTransformerClassNames()
    {
        return Collections.unmodifiableList(this.classTransformerClassNames);
    }

    @Override
    public File getTarget()
    {
        return this.file;
    }

    @Override
    public String getName()
    {
        return this.file.getName();
    }

    @Override
    public String getDisplayName()
    {
        return this.displayName;
    }

    @Override
    public String getLocation()
    {
        return this.file.getAbsolutePath();
    }

    @Override
    public String getIdentifier()
    {
        return this.modName.toLowerCase(Locale.ENGLISH);
    }

    @Override
    public String getVersion()
    {
        return this.version;
    }

    @Override
    public String getAuthor()
    {
        return this.author;
    }

    @Override
    public String getDescription(String key)
    {
        if (!this.missingAPIs.isEmpty())
        {
            return "Missing APIs: " + this.missingAPIs;
        }
        if (!this.missingDependencies.isEmpty())
        {
            return "Missing dependencies: " + this.missingDependencies;
        }
        String descriptionKey = "description";
        if (key != null && !key.isEmpty())
        {
            descriptionKey = descriptionKey + "." + key.toLowerCase(Locale.ENGLISH);
        }
        return LiteModMetadata.getString(this.metadata, descriptionKey, LiteModMetadata.getString(this.metadata, "description", ""));
    }

    @Override
    public boolean isExternalJar()
    {
        return false;
    }

    @Override
    public boolean isToggleable()
    {
        return true;
    }

    @Override
    public boolean isEnabled(LoaderEnvironment environment)
    {
        return this.missingDependencies.isEmpty() && this.missingAPIs.isEmpty()
                && environment.getEnabledModsList().isEnabled(environment.getProfile(), this.getIdentifier());
    }

    @Override
    public boolean isFile()
    {
        return this.file.isFile();
    }

    @Override
    public boolean isDirectory()
    {
        return this.file.isDirectory();
    }

    @Override
    public File toFile()
    {
        return this.file;
    }

    @Override
    public boolean requiresPreInitInjection()
    {
        return !this.mixinConfigs.isEmpty() || !this.classTransformerClassNames.isEmpty();
    }

    @Override
    public URL getURL() throws MalformedURLException
    {
        return this.file.toURI().toURL();
    }

    @Override
    public boolean isInjected()
    {
        return this.injected;
    }

    @Override
    public boolean injectIntoClassPath(LaunchClassLoader classLoader, boolean injectIntoParent) throws MalformedURLException
    {
        if (this.injected)
        {
            return false;
        }
        LiteModCacheScanner.addToClassPath(this.file.toPath());
        this.injected = true;
        return true;
    }

    @Override
    public InjectionStrategy getInjectionStrategy()
    {
        return this.injectionStrategy;
    }

    @Override
    public Set<String> getModSystems()
    {
        return Collections.singleton("liteloader");
    }

    @Override
    public String getModName()
    {
        return this.modName;
    }

    @Override
    public String getTargetVersion()
    {
        return this.targetVersion;
    }

    @Override
    public float getRevision()
    {
        return this.revision;
    }

    @Override
    public boolean hasValidMetaData()
    {
        return this.valid;
    }

    @Override
    public boolean hasDependencies()
    {
        return !this.dependencies.isEmpty();
    }

    @Override
    public Set<String> getDependencies()
    {
        return this.dependencies;
    }

    @Override
    public void registerMissingDependency(String dependency)
    {
        this.missingDependencies.add(dependency.toLowerCase(Locale.ENGLISH));
    }

    @Override
    public Set<String> getMissingDependencies()
    {
        return this.missingDependencies;
    }

    @Override
    public Set<String> getRequiredAPIs()
    {
        return this.requiredAPIs;
    }

    @Override
    public void registerMissingAPI(String identifier)
    {
        this.missingAPIs.add(identifier);
    }

    @Override
    public Set<String> getMissingAPIs()
    {
        return this.missingAPIs;
    }

    @Override
    public String getMetaValue(String metaKey, String defaultValue)
    {
        return LiteModMetadata.getString(this.metadata, metaKey, defaultValue);
    }

    @Override
    public Set<String> getMetaDataKeys()
    {
        return Collections.unmodifiableSet(this.metadata.keySet());
    }

    @Override
    public boolean hasResources()
    {
        return true;
    }

    @Override
    public List<String> getContainedClassNames()
    {
        if (this.classNames == null)
        {
            this.classNames = this.enumerateClassNames();
        }
        return this.classNames;
    }

    private List<String> enumerateClassNames()
    {
        List<String> result = new ArrayList<String>();
        if (this.file.isDirectory())
        {
            this.collectDirectoryClasses(this.file, "", result);
            return result;
        }

        try (ZipFile zip = new ZipFile(this.file))
        {
            java.util.Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements())
            {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory())
                {
                    continue;
                }
                String name = entry.getName();
                if (name.endsWith(".class") && !name.startsWith("META-INF/"))
                {
                    result.add(name.substring(0, name.length() - 6).replace('/', '.'));
                }
            }
        }
        catch (IOException ex)
        {
            Log.warning(ex, "Unable to enumerate classes in %s", this.file);
        }
        return result;
    }

    private void collectDirectoryClasses(File dir, String prefix, List<String> result)
    {
        File[] children = dir.listFiles();
        if (children == null)
        {
            return;
        }
        for (File child : children)
        {
            if (child.isDirectory())
            {
                this.collectDirectoryClasses(child, prefix + child.getName() + ".", result);
            }
            else if (child.getName().endsWith(".class"))
            {
                result.add(prefix + child.getName().substring(0, child.getName().length() - 6));
            }
        }
    }

    @Override
    public void addContainedMod(String modName)
    {
    }

    @Override
    public int compareTo(File other)
    {
        return this.file.compareTo(other);
    }

    @Override
    public boolean hasMixins()
    {
        return !this.mixinConfigs.isEmpty();
    }

    @Override
    public Set<String> getMixinConfigs()
    {
        return this.mixinConfigs;
    }

    @Override
    public void registerMixinError(Throwable th)
    {
        this.mixinErrors.add(th);
    }

    @Override
    public Collection<Throwable> getMixinErrors()
    {
        return this.mixinErrors;
    }
}
