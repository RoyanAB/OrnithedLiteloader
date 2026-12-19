package cn.royan.ornithedliteloader.remap;

import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.ModCandidate;
import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.ModDiscovererConfig;

import java.nio.file.Path;
import java.util.Locale;

public class LiteLoaderCandidate implements ModCandidate
{
    private final String id;
    private final String version;
    private final String destinationName;
    private final ModDiscovererConfig config;
    private Path path;
    private Path destination;

    public LiteLoaderCandidate(String id, String version, Path path, ModDiscovererConfig config)
    {
        this.id = id;
        this.version = version;
        this.path = path;
        this.config = config;
        String fileName = path.getFileName().toString();
        // MRA's TinyRemapper output consumer writes exploded directories for unknown extensions.
        // Keep remapped litemod outputs as zip/jar files.
        this.destinationName = fileName.toLowerCase(Locale.ENGLISH).endsWith(".jar") ? fileName : fileName + ".jar";
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public Path getPath()
    {
        return this.path;
    }

    @Override
    public String getType()
    {
        return "liteloader";
    }

    @Override
    public String getAccessWidenerPath()
    {
        return null;
    }

    @Override
    public ModCandidate getParent()
    {
        return null;
    }

    @Override
    public String getVersion()
    {
        return this.version;
    }

    @Override
    public String getParentSubPath()
    {
        return null;
    }

    @Override
    public String getDestinationName()
    {
        return this.destinationName;
    }

    @Override
    public ModDiscovererConfig getDiscovererConfig()
    {
        return this.config;
    }

    @Override
    public void setAccessWidener(byte[] data)
    {
    }

    @Override
    public byte[] getAccessWidener()
    {
        return null;
    }

    @Override
    public void setDestination(Path destination)
    {
        this.destination = destination;
    }

    @Override
    public Path getDestination()
    {
        return this.destination;
    }

    @Override
    public void setPath(Path path)
    {
        this.path = path;
    }
}
