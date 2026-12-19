package cn.royan.ornithedliteloader.util;

import io.github.fabriccompatibilitylayers.modremappingapi.api.v2.MappingUtils;

/**
 * Runtime namespace helpers. Litemods use official (Notch) names; the current
 * Fabric runtime namespace is "named" in development and "intermediary" in production.
 */
public final class RuntimeNames
{
    public static final String CONTEXT_ID = "liteloader";

    private RuntimeNames()
    {
    }

    public static String toOfficial(String runtimeClassName)
    {
        try
        {
            return MappingUtils.unmapClass(CONTEXT_ID, runtimeClassName.replace('.', '/'));
        }
        catch (Throwable th)
        {
            return null;
        }
    }

    public static String fromOfficial(String officialInternalName)
    {
        try
        {
            return MappingUtils.mapClass(CONTEXT_ID, officialInternalName.replace('.', '/'));
        }
        catch (Throwable th)
        {
            return null;
        }
    }
}
