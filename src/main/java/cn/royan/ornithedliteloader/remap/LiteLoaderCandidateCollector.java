package cn.royan.ornithedliteloader.remap;

import cn.royan.ornithedliteloader.loader.LiteModMetadata;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.ModCandidate;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.ModDiscovererConfig;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class LiteLoaderCandidateCollector implements ModDiscovererConfig.Collector
{
    private final LiteLoaderModRemapper owner;

    public LiteLoaderCandidateCollector(LiteLoaderModRemapper owner)
    {
        this.owner = owner;
    }

    @Override
    public List<ModCandidate> collect(ModDiscovererConfig config, Path path, List<String> entries)
    {
        boolean hasMetadata = false;
        for (String entry : entries)
        {
            String normalized = entry.replace('\\', '/');
            if (normalized.endsWith("fabric.mod.json") || normalized.endsWith("quilt.mod.json") || normalized.endsWith("quilt.mod.json5"))
            {
                return Collections.emptyList();
            }
            if (normalized.equals("litemod.json") || normalized.endsWith("/litemod.json"))
            {
                hasMetadata = true;
            }
        }
        if (!hasMetadata)
        {
            return Collections.emptyList();
        }

        Map<String, Object> metadata = LiteModMetadata.readMap(path.toFile());
        if (metadata == null)
        {
            return Collections.emptyList();
        }

        String id = LiteModMetadata.getIdentifier(metadata, path.toFile());
        String version = LiteModMetadata.getString(metadata, "version", "Unknown");
        LiteLoaderCandidate candidate = new LiteLoaderCandidate(id, version, path, config);
        if (this.owner != null)
        {
            this.owner.track(candidate);
        }
        List<ModCandidate> result = new ArrayList<ModCandidate>();
        result.add(candidate);
        return result;
    }
}
