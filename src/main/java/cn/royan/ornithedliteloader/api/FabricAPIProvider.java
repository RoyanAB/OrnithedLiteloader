package cn.royan.ornithedliteloader.api;

import com.mumfrey.liteloader.api.CoreProvider;
import com.mumfrey.liteloader.api.LiteAPI;
import com.mumfrey.liteloader.api.MixinConfigProvider;
import com.mumfrey.liteloader.api.Observer;
import com.mumfrey.liteloader.api.manager.APIAdapter;
import com.mumfrey.liteloader.api.manager.APIProvider;
import com.mumfrey.liteloader.interfaces.InterfaceRegistry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

import org.spongepowered.asm.mixin.Mixins;

/**
 * Adapts the single Fabric LiteLoader core API to LiteLoader's APIProvider/APIAdapter interfaces.
 */
public class FabricAPIProvider implements APIProvider, APIAdapter
{
    private final LiteAPI api;
    private final Map<LiteAPI, List<? extends Observer>> observers = new HashMap<LiteAPI, List<? extends Observer>>();
    private final Map<LiteAPI, List<? extends Observer>> preInitObservers = new HashMap<LiteAPI, List<? extends Observer>>();
    private List<CoreProvider> coreProviders;

    public FabricAPIProvider(LiteAPI api)
    {
        this.api = api;
    }

    @Override
    public LiteAPI[] getAPIs()
    {
        return new LiteAPI[] { this.api };
    }

    @Override
    public boolean isAPIAvailable(String identifier)
    {
        if (identifier != null && identifier.contains("@"))
        {
            Matcher matcher = APIProvider.idAndRevisionPattern.matcher(identifier);
            if (matcher.matches())
            {
                return this.isAPIAvailable(matcher.group(1), Integer.parseInt(matcher.group(2)));
            }
        }
        return identifier != null && identifier.equals(this.api.getIdentifier());
    }

    @Override
    public boolean isAPIAvailable(String identifier, int minRevision)
    {
        return identifier != null && identifier.equals(this.api.getIdentifier()) && this.api.getRevision() >= minRevision;
    }

    @Override
    public LiteAPI getAPI(String identifier)
    {
        return identifier != null && identifier.equals(this.api.getIdentifier()) ? this.api : null;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends LiteAPI> T getAPI(Class<T> apiClass)
    {
        return apiClass != null && apiClass.isAssignableFrom(this.api.getClass()) ? (T)this.api : null;
    }

    @Override
    public void initMixins()
    {
        MixinConfigProvider mixins = this.api.getMixins();
        if (mixins == null)
        {
            return;
        }
        String[] configs = mixins.getMixinConfigs();
        if (configs != null)
        {
            for (String config : configs)
            {
                Mixins.addConfiguration(config);
            }
        }
        String[] errorHandlers = mixins.getErrorHandlers();
        if (errorHandlers != null)
        {
            for (String handler : errorHandlers)
            {
                Mixins.registerErrorHandlerClass(handler);
            }
        }
    }

    @Override
    public List<String> getRequiredTransformers()
    {
        String[] transformers = this.api.getRequiredTransformers();
        return transformers == null ? Collections.<String>emptyList() : new ArrayList<String>(Arrays.asList(transformers));
    }

    @Override
    public List<String> getRequiredDownstreamTransformers()
    {
        String[] transformers = this.api.getRequiredDownstreamTransformers();
        return transformers == null ? Collections.<String>emptyList() : new ArrayList<String>(Arrays.asList(transformers));
    }

    @Override
    public void registerInterfaces(InterfaceRegistry interfaceManager)
    {
        interfaceManager.registerAPI(this.api);
    }

    @Override
    public List<CoreProvider> getCoreProviders()
    {
        if (this.coreProviders == null)
        {
            List<CoreProvider> providers = this.api.getCoreProviders();
            this.coreProviders = providers == null ? Collections.<CoreProvider>emptyList() : Collections.unmodifiableList(providers);
        }
        return this.coreProviders;
    }

    @Override
    public List<? extends Observer> getObservers(LiteAPI api)
    {
        if (!this.observers.containsKey(api))
        {
            List<Observer> list = api.getObservers();
            this.observers.put(api, Collections.unmodifiableList(list == null ? Collections.<Observer>emptyList() : list));
        }
        return this.observers.get(api);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Observer> List<T> getObservers(LiteAPI api, Class<T> observerType)
    {
        List<T> result = new ArrayList<T>();
        for (Observer observer : this.getObservers(api))
        {
            if (observerType.isAssignableFrom(observer.getClass()) && !result.contains(observer))
            {
                result.add((T)observer);
            }
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Observer> List<T> getAllObservers(Class<T> observerType)
    {
        List<T> result = new ArrayList<T>();
        for (LiteAPI api : this.getAPIs())
        {
            result.addAll(this.<T>getObservers(api, observerType));
        }
        for (CoreProvider provider : this.getCoreProviders())
        {
            if (observerType.isAssignableFrom(provider.getClass()) && !result.contains(provider))
            {
                result.add((T)provider);
            }
        }
        return result;
    }

    @Override
    public List<? extends Observer> getPreInitObservers(LiteAPI api)
    {
        if (!this.preInitObservers.containsKey(api))
        {
            List<Observer> list = api.getPreInitObservers();
            this.preInitObservers.put(api, Collections.unmodifiableList(list == null ? Collections.<Observer>emptyList() : list));
        }
        return this.preInitObservers.get(api);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Observer> List<T> getPreInitObservers(Class<T> observerType)
    {
        List<T> result = new ArrayList<T>();
        for (LiteAPI api : this.getAPIs())
        {
            for (Observer observer : this.getPreInitObservers(api))
            {
                if (observerType.isAssignableFrom(observer.getClass()) && !result.contains(observer))
                {
                    result.add((T)observer);
                }
            }
        }
        return result;
    }
}
