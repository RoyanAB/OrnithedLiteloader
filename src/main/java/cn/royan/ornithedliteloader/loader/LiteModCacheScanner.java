package cn.royan.ornithedliteloader.loader;

import cn.royan.ornithedliteloader.transform.LiteLoaderTransformerRegistry;
import cn.royan.ornithedliteloader.transform.PacketEventTransformer;
import cn.royan.ornithedliteloader.util.Log;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.CacheHandler;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import org.spongepowered.asm.mixin.Mixins;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Discovers litemod jars produced by Mod Remapping API and hooks them into Fabric.
 */
public final class LiteModCacheScanner
{
    public static final String CONTEXT_ID = "liteloader";
    private static final Set<String> ADDED_CLASSPATH = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<String> REGISTERED_MIXINS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private LiteModCacheScanner()
    {
    }

    public static List<Path> getCacheDirectories()
    {
        CacheHandler cacheHandler = CacheHandler.getCacheHandler(CONTEXT_ID);
        List<Path> directories = new ArrayList<Path>();
        directories.add(cacheHandler.resolveCache("mods"));
        directories.add(cacheHandler.resolveCache("mods/1.12.2"));
        return directories;
    }

    public static List<FabricLoadableModFile> scanContainers()
    {
        List<FabricLoadableModFile> containers = new ArrayList<FabricLoadableModFile>();
        Set<String> identifiers = new LinkedHashSet<String>();
        for (Path directory : getCacheDirectories())
        {
            if (!Files.isDirectory(directory))
            {
                continue;
            }
            try (java.nio.file.DirectoryStream<Path> stream = Files.newDirectoryStream(directory))
            {
                List<Path> paths = new ArrayList<Path>();
                for (Path path : stream)
                {
                    paths.add(path);
                }
                // Keep duplicate-mod resolution deterministic regardless of filesystem enumeration order.
                Collections.sort(paths);
                for (Path path : paths)
                {
                    if (!Files.isRegularFile(path) && !Files.isDirectory(path))
                    {
                        continue;
                    }
                    File file = path.toFile();
                    String metadataJson = LiteModMetadata.read(file);
                    if (metadataJson == null)
                    {
                        continue;
                    }
                    Map<String, Object> metadata = LiteModMetadata.parse(metadataJson);
                    if (metadata == null)
                    {
                        continue;
                    }
                    String identifier = LiteModMetadata.getIdentifier(metadata, file);
                    if (!identifiers.add(identifier))
                    {
                        Log.warning("Duplicate litemod identifier '%s' in %s, ignoring", identifier, file);
                        continue;
                    }
                    containers.add(new FabricLoadableModFile(file, metadataJson));
                }
            }
            catch (Exception ex)
            {
                Log.warning(ex, "Unable to scan remapped litemod directory %s", directory);
            }
        }
        return containers;
    }

    public static void addToClassPath(Path path)
    {
        if (path == null)
        {
            return;
        }
        Path absolute = path.toAbsolutePath().normalize();
        String key = absolute.toString();
        if (!ADDED_CLASSPATH.add(key))
        {
            return;
        }
        try
        {
            FabricLauncherBase.getLauncher().addToClassPath(absolute);
            Log.info("Added remapped litemod to Fabric classpath: %s", absolute);
        }
        catch (Throwable th)
        {
            ADDED_CLASSPATH.remove(key);
            Log.warning(th, "Unable to add litemod to Fabric classpath: %s", absolute);
        }
    }

    public static void registerMixins(Collection<FabricLoadableModFile> containers)
    {
        for (FabricLoadableModFile container : containers)
        {
            for (String config : container.getMixinConfigs())
            {
                if (config == null || config.trim().isEmpty())
                {
                    continue;
                }
                config = config.trim();
                if (!config.endsWith(".json"))
                {
                    Log.warning("Skipping unsupported mixin config '%s' in %s", config, container.getIdentifier());
                    continue;
                }
                if (REGISTERED_MIXINS.add(config))
                {
                    try
                    {
                        Mixins.addConfiguration(config);
                        Log.info("Registered mixin config %s for litemod %s", config, container.getIdentifier());
                    }
                    catch (Throwable th)
                    {
                        Log.warning(th, "Error registering mixin config %s for %s", config, container.getIdentifier());
                    }
                }
            }
        }
    }

    public static List<FabricLoadableModFile> prepare()
    {
        List<FabricLoadableModFile> containers = scanContainers();
        LegacyMixinPatcher.patch(containers);
        for (FabricLoadableModFile container : containers)
        {
            addToClassPath(container.toFile().toPath());
        }
        registerMixins(containers);
        PacketEventTransformer.initialize();
        LiteLoaderTransformerRegistry.loadTransformers(containers);
        return containers;
    }
}
