package cn.royan.ornithedliteloader.loader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * litemod.json reading helpers shared by the remapper and the loader.
 */
public final class LiteModMetadata
{
    public static final String FILENAME = "litemod.json";
    private static final Gson GSON = new GsonBuilder().setLenient().create();

    private LiteModMetadata()
    {
    }

    public static String read(File file)
    {
        if (file == null || !file.exists())
        {
            return null;
        }

        if (file.isDirectory())
        {
            File metadata = new File(file, FILENAME);
            if (!metadata.isFile())
            {
                return null;
            }
            try (InputStream stream = new FileInputStream(metadata))
            {
                return readString(stream);
            }
            catch (IOException ex)
            {
                return null;
            }
        }

        try (ZipFile zip = new ZipFile(file))
        {
            ZipEntry entry = zip.getEntry(FILENAME);
            if (entry == null)
            {
                return null;
            }
            try (InputStream stream = zip.getInputStream(entry))
            {
                return readString(stream);
            }
        }
        catch (IOException ex)
        {
            return null;
        }
    }

    private static String readString(InputStream stream) throws IOException
    {
        try (InputStream in = stream)
        {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1)
            {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parse(String json)
    {
        if (json == null || json.isEmpty())
        {
            return null;
        }

        try
        {
            JsonReader reader = new JsonReader(new StringReader(removeCommentsAndTrailingCommas(json)));
            reader.setLenient(true);
            Map<String, Object> parsed = GSON.fromJson(reader, HashMap.class);
            return parsed == null ? new HashMap<String, Object>() : parsed;
        }
        catch (Exception ex)
        {
            return null;
        }
    }

    public static Map<String, Object> readMap(File file)
    {
        return parse(read(file));
    }

    private static String removeCommentsAndTrailingCommas(String json)
    {
        String text = json.length() > 0 && json.charAt(0) == '\uFEFF' ? json.substring(1) : json;
        text = text.replaceAll("/\\*[\\s\\S]*?\\*/", "");
        StringBuilder builder = new StringBuilder();
        for (String line : text.split("\\r?\\n", -1))
        {
            String trimmed = line.trim();
            if (trimmed.startsWith("//") || trimmed.startsWith("#"))
            {
                continue;
            }
            builder.append(line).append('\n');
        }
        return builder.toString().replaceAll(",\\s*([}\\]])", "$1");
    }

    public static Object get(Map<String, Object> metadata, String key)
    {
        if (metadata == null || key == null)
        {
            return null;
        }
        Object value = metadata.get(key);
        if (value != null)
        {
            return value;
        }
        value = metadata.get(key.toLowerCase(Locale.ENGLISH));
        if (value != null)
        {
            return value;
        }
        for (Map.Entry<String, Object> entry : metadata.entrySet())
        {
            if (entry.getKey().equalsIgnoreCase(key))
            {
                return entry.getValue();
            }
        }
        return null;
    }

    public static String getString(Map<String, Object> metadata, String key, String defaultValue)
    {
        Object value = get(metadata, key);
        return value == null ? defaultValue : value.toString();
    }

    @SuppressWarnings("unchecked")
    public static List<String> getList(Map<String, Object> metadata, String key, String separator)
    {
        Object value = get(metadata, key);
        if (value == null)
        {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<String>();
        if (value instanceof String)
        {
            for (String part : ((String)value).split(separator))
            {
                if (!part.trim().isEmpty())
                {
                    result.add(part.trim());
                }
            }
        }
        else if (value instanceof Collection)
        {
            for (Object element : (Collection<Object>)value)
            {
                if (element != null && !element.toString().trim().isEmpty())
                {
                    result.add(element.toString().trim());
                }
            }
        }
        return result;
    }

    public static String getIdentifier(Map<String, Object> metadata, File file)
    {
        String name = getString(metadata, "name", null);
        if (name == null || name.trim().isEmpty())
        {
            name = file == null ? "unknown" : file.getName().replaceAll("\\.[^.]+$", "");
        }
        return name.trim().toLowerCase(Locale.ENGLISH);
    }
}
