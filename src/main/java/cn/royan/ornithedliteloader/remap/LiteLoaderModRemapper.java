package cn.royan.ornithedliteloader.remap;

import cn.royan.ornithedliteloader.util.Log;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.CacheHandler;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.MappingBuilder;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.MappingsConfig;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.ModCandidate;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.ModDiscovererConfig;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.ModRemapper;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.RemapLibrary;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.RemappingFlags;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.VisitorInfos;
import net.fabricmc.api.EnvType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Mod Remapping API context for LiteLoader litemods.
 *
 * Production litemods are obfuscated to official (Notch) names because LiteLoader
 * has no runtime deobfuscation. MRA maps them to the current Fabric runtime
 * namespace (named in development, intermediary in production).
 */
public class LiteLoaderModRemapper implements ModRemapper
{
    private final List<LiteLoaderCandidate> candidates = Collections.synchronizedList(new ArrayList<LiteLoaderCandidate>());

    public void track(LiteLoaderCandidate candidate)
    {
        this.candidates.add(candidate);
    }

    @Override
    public String getContextId()
    {
        return "liteloader";
    }

    @Override
    public void init(CacheHandler cacheHandler)
    {
    }

    @Override
    public List<ModDiscovererConfig> getModDiscoverers()
    {
        return Arrays.asList(
                ModDiscovererConfig.builder("mods")
                        .fileNameMatcher("(?i).+\\.(litemod|jar|zip)$")
                        .candidateCollector(new LiteLoaderCandidateCollector(this))
                        .build(),
                ModDiscovererConfig.builder("mods/1.12.2")
                        .fileNameMatcher("(?i).+\\.(litemod|jar|zip)$")
                        .candidateCollector(new LiteLoaderCandidateCollector(this))
                        .build()
        );
    }

    @Override
    public List<ModRemapper> collectSubRemappers(List<ModCandidate> discoveredMods)
    {
        return Collections.emptyList();
    }

    @Override
    public MappingsConfig getMappingsConfig()
    {
        return new MappingsConfig()
        {
            @Override
            public String getSourceNamespace()
            {
                return "official";
            }

            @Override
            public Supplier<String> getExtraMappings()
            {
                return null;
            }

            @Override
            public Map<String, String> getRenamingMap()
            {
                return Collections.emptyMap();
            }

            @Override
            public String getDefaultPackage()
            {
                return null;
            }
        };
    }

    @Override
    public List<RemappingFlags> getRemappingFlags()
    {
        return Collections.singletonList(RemappingFlags.MIXIN);
    }

    @Override
    public void afterRemapping()
    {
        Log.info("LiteLoaderModRemapper remapped %d litemod candidate(s)", this.candidates.size());
    }

    @Override
    public void afterAllRemappings()
    {
    }

    @Override
    public void addRemappingLibraries(List<RemapLibrary> libraries, EnvType environment)
    {
    }

    @Override
    public void registerAdditionalMappings(MappingBuilder mappingBuilder)
    {
    }

    @Override
    public void registerPreVisitors(VisitorInfos visitorInfos)
    {
    }

    @Override
    public void registerPostVisitors(VisitorInfos visitorInfos)
    {
    }
}
