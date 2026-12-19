package cn.royan.ornithedliteloader.api;

import com.mumfrey.liteloader.api.EnumeratorModule;
import com.mumfrey.liteloader.api.Observer;
import com.mumfrey.liteloader.client.api.LiteLoaderCoreAPIClient;

import java.util.Collections;
import java.util.List;

/**
 * Client LiteLoader core API adapted to Fabric.
 * LiteLoader's LaunchWrapper transformers and ModEvents transformer injection are not used.
 */
public class FabricCoreAPI extends LiteLoaderCoreAPIClient
{
    @Override
    public String[] getRequiredTransformers()
    {
        return new String[0];
    }

    @Override
    public String[] getRequiredDownstreamTransformers()
    {
        return new String[0];
    }

    @Override
    public String[] getMixinConfigs()
    {
        // Mixin configs are declared statically in fabric.mod.json
        return new String[0];
    }

    @Override
    public String[] getErrorHandlers()
    {
        return null;
    }

    @Override
    public List<Observer> getPreInitObservers()
    {
        //port: ModEvents installs LaunchWrapper event transformers, which do not exist on Fabric
        return Collections.emptyList();
    }

    @Override
    public List<EnumeratorModule> getEnumeratorModules()
    {
        // FabricModEnumerator handles discovery itself
        return Collections.emptyList();
    }
}
