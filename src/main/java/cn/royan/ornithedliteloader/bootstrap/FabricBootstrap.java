package cn.royan.ornithedliteloader.bootstrap;

import cn.royan.ornithedliteloader.loader.FabricEnvironment;
import cn.royan.ornithedliteloader.loader.FabricProperties;
import com.mumfrey.liteloader.core.LiteLoader;
import com.mumfrey.liteloader.launch.LoaderEnvironment;
import cn.royan.ornithedliteloader.util.Log;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;

/**
 * Fabric entry point into LiteLoader's original lifecycle.
 */
public final class FabricBootstrap
{
    private static boolean initialized;
    private static boolean postInitialized;

    private FabricBootstrap()
    {
    }

    public static synchronized void init()
    {
        if (initialized)
        {
            return;
        }
        initialized = true;
        try
        {
            FabricLoader loader = FabricLoader.getInstance();
            String namespace = loader.getMappingResolver().getCurrentRuntimeNamespace();
            Log.info("OrnithedLiteLoader INIT on Fabric (runtime namespace: %s, development: %s)",
                    namespace, loader.isDevelopmentEnvironment());

            File gameDir = loader.getGameDir().toFile();
            File configBase = new File(gameDir, "liteconfig");
            configBase.mkdirs();
            FabricProperties properties = new FabricProperties(new File(configBase, "liteloader.properties"));
            FabricEnvironment environment = new FabricEnvironment(
                    LoaderEnvironment.EnvironmentType.CLIENT,
                    gameDir,
                    new File(gameDir, "assets"),
                    properties
            );
            environment.getEnumerator().onPreInit();
            LiteLoader.createFabricInstance(environment, properties);
            LiteLoader.invokeFabricInit();
        }
        catch (Throwable th)
        {
            Log.severe(th, "Error initialising OrnithedLiteLoader");
            throw new RuntimeException("Error initialising OrnithedLiteLoader", th);
        }
    }

    public static synchronized void postInit()
    {
        if (postInitialized)
        {
            return;
        }
        postInitialized = true;
        try
        {
            LiteLoader.invokeFabricPostInit();
        }
        catch (Throwable th)
        {
            Log.severe(th, "Error during OrnithedLiteLoader POSTINIT");
            throw new RuntimeException("Error during OrnithedLiteLoader POSTINIT", th);
        }
    }
}
