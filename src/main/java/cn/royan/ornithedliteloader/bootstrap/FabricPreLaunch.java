package cn.royan.ornithedliteloader.bootstrap;

import cn.royan.ornithedliteloader.loader.FabricLoadableModFile;
import cn.royan.ornithedliteloader.loader.LiteModCacheScanner;
import cn.royan.ornithedliteloader.transform.LiteLoaderTransformerRegistry;
import cn.royan.ornithedliteloader.util.Log;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import java.util.List;

/**
 * Runs after Mod Remapping API has remapped litemods and before Minecraft classes load.
 */
public class FabricPreLaunch implements PreLaunchEntrypoint
{
    @Override
    public void onPreLaunch()
    {
        FabricLoader loader = FabricLoader.getInstance();
        String namespace = loader.getMappingResolver().getCurrentRuntimeNamespace();
        Log.info("OrnithedLiteLoader preLaunch (runtime namespace: %s, development: %s)",
                namespace, loader.isDevelopmentEnvironment());

        List<FabricLoadableModFile> containers = LiteModCacheScanner.prepare();
        Log.info("OrnithedLiteLoader preLaunch: %d litemod(s), %d class transformer(s) ready",
                containers.size(), LiteLoaderTransformerRegistry.getTransformerCount());
    }
}
