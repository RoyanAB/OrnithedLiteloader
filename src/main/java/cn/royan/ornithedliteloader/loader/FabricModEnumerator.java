package cn.royan.ornithedliteloader.loader;

import com.mumfrey.liteloader.LiteMod;
import com.mumfrey.liteloader.api.EnumeratorModule;
import com.mumfrey.liteloader.api.EnumeratorPlugin;
import com.mumfrey.liteloader.core.LiteLoaderVersion;
import com.mumfrey.liteloader.core.Mod;
import com.mumfrey.liteloader.core.ModInfo;
import com.mumfrey.liteloader.core.NonMod;
import com.mumfrey.liteloader.interfaces.Loadable;
import com.mumfrey.liteloader.interfaces.LoadableMod;
import com.mumfrey.liteloader.interfaces.LoaderEnumerator;
import com.mumfrey.liteloader.interfaces.TweakContainer;
import com.mumfrey.liteloader.launch.LoaderEnvironment;
import com.mumfrey.liteloader.launch.LoaderProperties;
import cn.royan.ornithedliteloader.util.Log;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * LiteLoader enumerator backed by remapped litemods in the Mod Remapping API cache.
 */
public class FabricModEnumerator implements LoaderEnumerator
{
    private final LoaderEnvironment environment;
    private final LoaderProperties properties;
    private final ClassLoader classLoader;
    private final List<FabricLoadableModFile> containers = new ArrayList<FabricLoadableModFile>();
    private final List<ModInfo<LoadableMod<?>>> modsToLoad = new ArrayList<ModInfo<LoadableMod<?>>>();
    private final List<ModInfo<Loadable<?>>> disabledContainers = new ArrayList<ModInfo<Loadable<?>>>();
    private final List<ModInfo<Loadable<?>>> badContainers = new ArrayList<ModInfo<Loadable<?>>>();
    private final Map<Class<? extends LiteMod>, LoadableMod<?>> containersByClass = new HashMap<Class<? extends LiteMod>, LoadableMod<?>>();
    private final Map<String, LoadableMod<?>> containersById = new HashMap<String, LoadableMod<?>>();
    private final Map<String, Map<String, String>> sharedModList = new LinkedHashMap<String, Map<String, String>>();
    private boolean scanned;
    private boolean initialized;

    public FabricModEnumerator(LoaderEnvironment environment, LoaderProperties properties)
    {
        this.environment = environment;
        this.properties = properties;
        this.classLoader = FabricModEnumerator.class.getClassLoader();
    }

    private void scan()
    {
        if (this.scanned)
        {
            return;
        }
        this.scanned = true;
        this.containers.clear();
        this.containers.addAll(LiteModCacheScanner.scanContainers());
        Log.info("LiteLoader enumerator found %d remapped litemod container(s)", this.containers.size());
    }

    @Override
    public void onPreInit()
    {
        this.scan();
    }

    @Override
    public void onInit()
    {
        if (this.initialized)
        {
            return;
        }
        this.initialized = true;
        this.scan();
        this.modsToLoad.clear();
        this.disabledContainers.clear();
        this.badContainers.clear();
        this.containersByClass.clear();
        this.containersById.clear();

        Map<String, FabricLoadableModFile> candidates = new LinkedHashMap<String, FabricLoadableModFile>();
        for (FabricLoadableModFile container : this.containers)
        {
            if (!container.hasValidMetaData())
            {
                Log.warning("Skipping %s: invalid litemod.json", container.getLocation());
                this.badContainers.add(new NonMod(container, false));
                continue;
            }
            String version = container.getTargetVersion();
            if (!"*".equals(version) && !LiteLoaderVersion.CURRENT.isVersionSupported(version)
                    && !LiteLoaderVersion.CURRENT.getMinecraftVersion().equals(version))
            {
                Log.warning("Skipping %s: unsupported mcversion %s", container.getLocation(), version);
                this.disabledContainers.add(new NonMod(container, false));
                continue;
            }
            String identifier = container.getIdentifier();
            if (candidates.containsKey(identifier))
            {
                Log.warning("Duplicate litemod identifier %s in %s, ignoring", identifier, container.getLocation());
                continue;
            }
            candidates.put(identifier, container);
            this.containersById.put(identifier, container);
        }

        Map<String, FabricLoadableModFile> enabledCandidates = new LinkedHashMap<String, FabricLoadableModFile>();
        for (FabricLoadableModFile container : candidates.values())
        {
            if (!this.checkAPIRequirements(container))
            {
                Log.warning("Skipping %s: missing required APIs %s", container.getIdentifier(), container.getMissingAPIs());
                this.disabledContainers.add(new NonMod(container, false));
                continue;
            }
            if (!container.isEnabled(this.environment))
            {
                Log.info("Litemod %s is disabled in the enabled mods list", container.getIdentifier());
                this.disabledContainers.add(new NonMod(container, false));
                continue;
            }
            enabledCandidates.put(container.getIdentifier(), container);
        }

        // Resolve dependencies against enabled containers to a fixed point, so a
        // missing or disabled dependency also disables everything that depends on it.
        boolean changed = true;
        while (changed)
        {
            changed = false;
            for (FabricLoadableModFile container : new ArrayList<FabricLoadableModFile>(enabledCandidates.values()))
            {
                if (!this.checkDependencies(container))
                {
                    Log.warning("Skipping %s: missing dependencies %s", container.getIdentifier(), container.getMissingDependencies());
                    enabledCandidates.remove(container.getIdentifier());
                    this.disabledContainers.add(new NonMod(container, false));
                    changed = true;
                }
            }
        }

        for (FabricLoadableModFile container : enabledCandidates.values())
        {
            boolean found = false;
            for (String className : container.getContainedClassNames())
            {
                if (className.indexOf('$') >= 0)
                {
                    continue;
                }
                try
                {
                    Class<?> candidate = Class.forName(className, false, this.classLoader);
                    if (candidate != LiteMod.class && LiteMod.class.isAssignableFrom(candidate)
                            && !candidate.isInterface() && !Modifier.isAbstract(candidate.getModifiers()))
                    {
                        @SuppressWarnings("unchecked")
                        Class<? extends LiteMod> modClass = (Class<? extends LiteMod>)candidate;
                        if (this.registerModInfo(container, modClass))
                        {
                            found = true;
                        }
                    }
                }
                catch (Throwable th)
                {
                    Log.debug(th, "Unable to inspect class %s in %s", className, container.getLocation());
                }
            }

            if (!found)
            {
                Log.info("Litemod %s has no LiteMod class", container.getIdentifier());
            }
        }
    }

    private boolean registerModInfo(FabricLoadableModFile container, Class<? extends LiteMod> modClass)
    {
        if (this.containersByClass.containsKey(modClass))
        {
            Log.warning("Mod class %s is already provided by another container", modClass.getName());
            return false;
        }
        this.containersByClass.put(modClass, container);
        this.modsToLoad.add(new Mod(container, modClass));
        return true;
    }

    @Override
    public boolean registerModContainer(LoadableMod<?> container)
    {
        this.containersById.put(container.getIdentifier().toLowerCase(Locale.ENGLISH), container);
        return true;
    }

    @Override
    public void registerBadContainer(Loadable<?> container, String reason)
    {
        this.badContainers.add(new NonMod(container, false));
    }

    @Override
    public boolean registerTweakContainer(TweakContainer<File> container)
    {
        return false;
    }

    @Override
    public void registerModule(EnumeratorModule module)
    {
    }

    @Override
    public void registerPlugin(EnumeratorPlugin plugin)
    {
    }

    @Override
    public void registerModsFrom(LoadableMod<?> container, boolean registerContainer)
    {
    }

    @Override
    public void registerMod(ModInfo<LoadableMod<?>> mod)
    {
        this.modsToLoad.add(mod);
    }

    @Override
    public boolean checkAPIRequirements(LoadableMod<?> container)
    {
        boolean result = true;
        for (String identifier : container.getRequiredAPIs())
        {
            if (!this.environment.getAPIProvider().isAPIAvailable(identifier))
            {
                container.registerMissingAPI(identifier);
                result = false;
            }
        }
        return result;
    }

    @Override
    public boolean checkDependencies(LoadableMod<?> base)
    {
        if (base == null || !base.hasDependencies())
        {
            return true;
        }
        boolean result = true;
        for (String dependency : base.getDependencies())
        {
            LoadableMod<?> dependencyContainer = this.containersById.get(dependency.toLowerCase(Locale.ENGLISH));
            if (dependencyContainer == null
                    || !dependencyContainer.getMissingAPIs().isEmpty()
                    || !dependencyContainer.getMissingDependencies().isEmpty()
                    || !dependencyContainer.isEnabled(this.environment))
            {
                base.registerMissingDependency(dependency);
                result = false;
            }
        }
        return result;
    }

    @Override
    public String getIdentifier(Class<? extends LiteMod> modClass)
    {
        LoadableMod<?> container = this.containersByClass.get(modClass);
        return container == null ? modClass.getSimpleName().toLowerCase(Locale.ENGLISH) : container.getIdentifier();
    }

    @Override
    public LoadableMod<?> getContainer(Class<? extends LiteMod> modClass)
    {
        LoadableMod<?> container = this.containersByClass.get(modClass);
        return container == null ? LoadableMod.NONE : container;
    }

    @Override
    public LoadableMod<?> getContainer(String identifier)
    {
        if (identifier == null)
        {
            return LoadableMod.NONE;
        }
        LoadableMod<?> container = this.containersById.get(identifier.toLowerCase(Locale.ENGLISH));
        return container == null ? LoadableMod.NONE : container;
    }

    @Override
    public String getModMetaData(Class<? extends LiteMod> modClass, String metaDataKey, String defaultValue)
    {
        return this.getContainer(modClass).getMetaValue(metaDataKey, defaultValue);
    }

    @Override
    public int modsToLoadCount()
    {
        return this.modsToLoad.size();
    }

    @Override
    public Collection<? extends ModInfo<LoadableMod<?>>> getModsToLoad()
    {
        return Collections.unmodifiableList(this.modsToLoad);
    }

    @Override
    public Collection<? extends ModInfo<Loadable<?>>> getDisabledContainers()
    {
        return Collections.unmodifiableList(this.disabledContainers);
    }

    @Override
    public Collection<? extends ModInfo<Loadable<?>>> getBadContainers()
    {
        return Collections.unmodifiableList(this.badContainers);
    }

    @Override
    public Collection<? extends ModInfo<Loadable<?>>> getInjectedTweaks()
    {
        return Collections.emptyList();
    }

    @Override
    public Map<String, Map<String, String>> getSharedModList()
    {
        return this.sharedModList;
    }
}
