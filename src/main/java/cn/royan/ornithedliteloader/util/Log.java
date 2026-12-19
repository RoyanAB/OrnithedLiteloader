package cn.royan.ornithedliteloader.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Log4j2 logger used by the Fabric layer so messages appear in the normal game log.
 */
public final class Log
{
    private static final Logger LOGGER = LogManager.getLogger("OrnithedLiteLoader");

    private Log()
    {
    }

    public static void info(String format, Object... args)
    {
        LOGGER.info(format(format, args));
    }

    public static void warning(String format, Object... args)
    {
        LOGGER.warn(format(format, args));
    }

    public static void warning(Throwable throwable, String format, Object... args)
    {
        LOGGER.warn(format(format, args), throwable);
    }

    public static void severe(Throwable throwable, String format, Object... args)
    {
        LOGGER.error(format(format, args), throwable);
    }

    public static void debug(Throwable throwable, String format, Object... args)
    {
        LOGGER.debug(format(format, args), throwable);
    }

    private static String format(String format, Object... args)
    {
        if (args == null || args.length == 0)
        {
            return format;
        }
        try
        {
            return String.format(format, args);
        }
        catch (Exception ex)
        {
            return format;
        }
    }
}
