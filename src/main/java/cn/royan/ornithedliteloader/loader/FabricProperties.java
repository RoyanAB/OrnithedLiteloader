package cn.royan.ornithedliteloader.loader;

import com.mumfrey.liteloader.core.LiteLoaderVersion;
import com.mumfrey.liteloader.launch.LoaderProperties;
import cn.royan.ornithedliteloader.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.util.Properties;

public class FabricProperties implements LoaderProperties
{
    private final File propertiesFile;
    private final Properties properties = new Properties();
    private String branding;

    public FabricProperties(File propertiesFile)
    {
        this.propertiesFile = propertiesFile;
        this.load();
    }

    private void load()
    {
        try (InputStream stream = FabricProperties.class.getResourceAsStream("/liteloader.properties"))
        {
            if (stream != null)
            {
                this.properties.load(stream);
            }
        }
        catch (Throwable th)
        {
            Log.warning(th, "Error reading internal LiteLoader properties");
        }

        try
        {
            if (this.propertiesFile.isFile())
            {
                try (InputStream stream = new FileInputStream(this.propertiesFile))
                {
                    this.properties.load(stream);
                }
            }
        }
        catch (Throwable th)
        {
            Log.warning(th, "Error reading LiteLoader properties from %s", this.propertiesFile);
        }

        this.branding = this.properties.getProperty(LoaderProperties.OPTION_BRAND, null);
        if (this.branding != null)
        {
            this.branding = this.branding.trim();
            if (this.branding.isEmpty())
            {
                this.branding = null;
                this.properties.remove(LoaderProperties.OPTION_BRAND);
            }
        }
    }

    @Override
    public boolean loadTweaksEnabled()
    {
        return true;
    }

    @Override
    public String getBranding()
    {
        return this.branding;
    }

    @Override
    public void setBooleanProperty(String propertyName, boolean value)
    {
        this.properties.setProperty(propertyName, String.valueOf(value));
    }

    @Override
    public boolean getBooleanProperty(String propertyName)
    {
        return Boolean.parseBoolean(this.properties.getProperty(propertyName, "false"));
    }

    @Override
    public boolean getAndStoreBooleanProperty(String propertyName, boolean defaultValue)
    {
        boolean value = Boolean.parseBoolean(this.properties.getProperty(propertyName, String.valueOf(defaultValue)));
        this.properties.setProperty(propertyName, String.valueOf(value));
        return value;
    }

    @Override
    public void setIntegerProperty(String propertyName, int value)
    {
        this.properties.setProperty(propertyName, String.valueOf(value));
    }

    @Override
    public int getIntegerProperty(String propertyName)
    {
        return parseInt(this.properties.getProperty(propertyName, "0"), 0);
    }

    @Override
    public int getAndStoreIntegerProperty(String propertyName, int defaultValue)
    {
        int value = parseInt(this.properties.getProperty(propertyName, String.valueOf(defaultValue)), defaultValue);
        this.properties.setProperty(propertyName, String.valueOf(value));
        return value;
    }

    @Override
    public int getLastKnownModRevision(String modKey)
    {
        return parseInt(this.properties.getProperty(modKey, "0"), 0);
    }

    @Override
    public void storeLastKnownModRevision(String modKey)
    {
        this.properties.setProperty(modKey, String.valueOf(LiteLoaderVersion.CURRENT.getLoaderRevision()));
    }

    @Override
    public void writeProperties()
    {
        try
        {
            File parent = this.propertiesFile.getParentFile();
            if (parent != null)
            {
                parent.mkdirs();
            }
            try (FileWriter writer = new FileWriter(this.propertiesFile))
            {
                this.properties.store(writer, "Properties for LiteLoader " + LiteLoaderVersion.CURRENT);
            }
        }
        catch (Throwable th)
        {
            Log.warning(th, "Error writing LiteLoader properties");
        }
    }

    private static int parseInt(String value, int defaultValue)
    {
        try
        {
            return Integer.parseInt(value);
        }
        catch (Exception ex)
        {
            return defaultValue;
        }
    }
}
