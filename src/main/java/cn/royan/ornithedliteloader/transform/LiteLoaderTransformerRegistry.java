package cn.royan.ornithedliteloader.transform;

import cn.royan.ornithedliteloader.loader.FabricLoadableModFile;
import com.google.common.collect.ImmutableSet;
import cn.royan.ornithedliteloader.util.Log;
import net.mine_diver.spasm.api.transform.RawClassTransformer;
import net.mine_diver.spasm.api.transform.TransformationPhase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import net.minecraft.launchwrapper.IClassTransformer;

/**
 * Runs legacy LiteLoader {@code classTransformerClasses} through SPASM before mixins are applied.
 */
public class LiteLoaderTransformerRegistry implements RawClassTransformer
{
    private static final List<IClassTransformer> TRANSFORMERS = new ArrayList<IClassTransformer>();
    private static final Object TRANSFORM_LOCK = new Object();
    private static volatile boolean loading = true;
    private static volatile boolean loaded;

    public static void loadTransformers(Collection<FabricLoadableModFile> containers)
    {
        if (loaded)
        {
            return;
        }
        loading = true;
        synchronized (TRANSFORM_LOCK)
        {
            try
            {
                for (FabricLoadableModFile container : containers)
                {
                    for (String className : container.getClassTransformerClassNames())
                    {
                        try
                        {
                            Class<?> transformerClass = Class.forName(className, true, LiteLoaderTransformerRegistry.class.getClassLoader());
                            if (!IClassTransformer.class.isAssignableFrom(transformerClass))
                            {
                                Log.warning("Class transformer %s from %s does not implement IClassTransformer",
                                        className, container.getIdentifier());
                                continue;
                            }
                            Object instance = transformerClass.getDeclaredConstructor().newInstance();
                            TRANSFORMERS.add((IClassTransformer)instance);
                            Log.info("Loaded litemod class transformer %s from %s", className, container.getIdentifier());
                        }
                        catch (Throwable th)
                        {
                            Log.severe(th, "Failed to load litemod class transformer %s from %s",
                                    className, container.getIdentifier());
                        }
                    }
                }
            }
            finally
            {
                loaded = true;
                loading = false;
            }
        }
        Log.info("Loaded %d litemod class transformer(s)", TRANSFORMERS.size());
    }

    @Override
    public Optional<byte[]> transform(ClassLoader classLoader, String className, byte[] bytes)
    {
        if (!loaded || loading || bytes == null)
        {
            return Optional.empty();
        }

        byte[] current = bytes;
        boolean changed = false;
        byte[] packetResult = PacketEventTransformer.transform(className, current);
        if (packetResult != null)
        {
            current = packetResult;
            changed = true;
        }

        if (TRANSFORMERS.isEmpty())
        {
            return changed ? Optional.of(current) : Optional.empty();
        }

        String transformedName = className.replace('/', '.');
        synchronized (TRANSFORM_LOCK)
        {
            for (IClassTransformer transformer : TRANSFORMERS)
            {
                try
                {
                    // LiteLoader/LaunchWrapper pass dotted class names to transformers
                    byte[] result = transformer.transform(transformedName, transformedName, current);
                    if (result != null && result != current)
                    {
                        current = result;
                        changed = true;
                        Log.info("Litemod class transformer %s transformed %s",
                                transformer.getClass().getName(), transformedName);
                    }
                }
                catch (Throwable th)
                {
                    Log.severe(th, "Class transformer %s failed on %s",
                            transformer.getClass().getName(), transformedName);
                    throw new RuntimeException("LiteLoader class transformer failed on " + transformedName, th);
                }
            }
        }

        return changed ? Optional.of(current) : Optional.empty();
    }

    @Override
    public ImmutableSet<TransformationPhase> getPhases()
    {
        return ImmutableSet.of(TransformationPhase.BEFORE_MIXINS);
    }

    /**
     * Applies the other registered litemod class transformers to the supplied
     * class bytes, matching LiteLoader's ByteCodeUtilities.applyTransformers API.
     */
    public static byte[] applyTransformers(String className, byte[] basicClass, IClassTransformer source)
    {
        if (basicClass == null || TRANSFORMERS.isEmpty())
        {
            return basicClass;
        }

        byte[] current = basicClass;
        String transformedName = className.replace('/', '.');
        synchronized (TRANSFORM_LOCK)
        {
            for (IClassTransformer transformer : TRANSFORMERS)
            {
                if (transformer == source)
                {
                    continue;
                }
                try
                {
                    byte[] result = transformer.transform(transformedName, transformedName, current);
                    if (result != null && result != current)
                    {
                        current = result;
                    }
                }
                catch (Throwable th)
                {
                    Log.severe(th, "Class transformer %s failed on %s",
                            transformer.getClass().getName(), transformedName);
                    throw new RuntimeException("LiteLoader class transformer failed on " + transformedName, th);
                }
            }
        }
        return current;
    }

    public static int getTransformerCount()
    {
        return TRANSFORMERS.size();
    }

    public static List<String> getTransformerNames()
    {
        List<String> names = new ArrayList<String>();
        for (IClassTransformer transformer : TRANSFORMERS)
        {
            names.add(transformer.getClass().getName());
        }
        return Collections.unmodifiableList(names);
    }
}
