package cn.royan.ornithedliteloader.loader;

import cn.royan.ornithedliteloader.api.FabricAPIProvider;
import cn.royan.ornithedliteloader.api.FabricCoreAPI;
import com.mumfrey.liteloader.api.manager.APIAdapter;
import com.mumfrey.liteloader.api.manager.APIProvider;
import com.mumfrey.liteloader.core.EnabledModsList;
import com.mumfrey.liteloader.core.LiteLoaderVersion;
import com.mumfrey.liteloader.core.api.repository.Repository;
import com.mumfrey.liteloader.interfaces.LoaderEnumerator;
import com.mumfrey.liteloader.launch.ClassTransformerManager;
import com.mumfrey.liteloader.launch.LoaderEnvironment;
import com.mumfrey.liteloader.launch.LoaderProperties;

import java.io.File;

/**
 * Fabric implementation of LiteLoader's LoaderEnvironment.
 */
public class FabricEnvironment implements LoaderEnvironment
{
    private final EnvironmentType type;
    private final File gameDir;
    private final File assetsDir;
    private final File modsFolder;
    private final File versionedModsFolder;
    private final File configBaseFolder;
    private final File commonConfigFolder;
    private final File versionedConfigFolder;
    private final String profile = "Fabric";
    private final EnabledModsList enabledModsList;
    private final Repository repository;
    private final FabricCoreAPI coreAPI;
    private final FabricAPIProvider apiProvider;
    private final FabricModEnumerator enumerator;

    public FabricEnvironment(EnvironmentType type, File gameDir, File assetsDir, LoaderProperties properties)
    {
        this.type = type;
        this.gameDir = gameDir;
        this.assetsDir = assetsDir == null ? new File(gameDir, "assets") : assetsDir;
        this.modsFolder = new File(gameDir, "mods");
        this.versionedModsFolder = new File(this.modsFolder, LiteLoaderVersion.CURRENT.getMinecraftVersion());
        this.configBaseFolder = new File(gameDir, "liteconfig");
        this.commonConfigFolder = new File(this.configBaseFolder, "common");
        this.versionedConfigFolder = this.inflectVersionedConfigPath(LiteLoaderVersion.CURRENT);

        this.modsFolder.mkdirs();
        this.versionedModsFolder.mkdirs();
        this.configBaseFolder.mkdirs();
        this.commonConfigFolder.mkdirs();
        this.versionedConfigFolder.mkdirs();

        this.enabledModsList = EnabledModsList.createFrom(new File(this.configBaseFolder, "liteloader.profiles.json"));
        this.repository = new Repository(this.gameDir, this.versionedModsFolder);
        this.coreAPI = new FabricCoreAPI();
        this.apiProvider = new FabricAPIProvider(this.coreAPI);
        this.coreAPI.init(this, properties);
        this.enumerator = new FabricModEnumerator(this, properties);
    }

    @Override
    public EnvironmentType getType()
    {
        return this.type;
    }

    @Override
    public APIAdapter getAPIAdapter()
    {
        return this.apiProvider;
    }

    @Override
    public APIProvider getAPIProvider()
    {
        return this.apiProvider;
    }

    @Override
    public EnabledModsList getEnabledModsList()
    {
        return this.enabledModsList;
    }

    @Override
    public Repository getModRepository()
    {
        return this.repository;
    }

    @Override
    public LoaderEnumerator getEnumerator()
    {
        return this.enumerator;
    }

    @Override
    public File getVersionedModsFolder()
    {
        return this.versionedModsFolder;
    }

    @Override
    public File getConfigBaseFolder()
    {
        return this.configBaseFolder;
    }

    @Override
    public File getCommonConfigFolder()
    {
        return this.commonConfigFolder;
    }

    @Override
    public File getVersionedConfigFolder()
    {
        return this.versionedConfigFolder;
    }

    @Override
    public File inflectVersionedConfigPath(LiteLoaderVersion version)
    {
        if (version.equals(LiteLoaderVersion.LEGACY))
        {
            return this.modsFolder;
        }
        return new File(this.configBaseFolder, String.format("config.%s", version.getMinecraftVersion()));
    }

    @Override
    public boolean addCascadedTweaker(String tweakClass, int priority)
    {
        return false;
    }

    @Override
    public ClassTransformerManager getTransformerManager()
    {
        //port: LiteLoader's LaunchWrapper ClassTransformerManager is replaced by LiteLoaderTransformerRegistry
        return null;
    }

    @Override
    public File getGameDirectory()
    {
        return this.gameDir;
    }

    @Override
    public File getAssetsDirectory()
    {
        return this.assetsDir;
    }

    @Override
    public String getProfile()
    {
        return this.profile;
    }

    @Override
    public File getModsFolder()
    {
        return this.modsFolder;
    }

    @Override
    public String getModsRepoFile()
    {
        return null;
    }
}
