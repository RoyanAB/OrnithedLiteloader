package com.mumfrey.webprefs.interfaces;

import net.minecraft.util.Session;

import java.util.Map;
import java.util.Set;

public interface IWebPreferencesProvider {
	boolean isActive();

	String getHostName();

	Session getSession();

	IWebPreferencesService getService();

	boolean requestGet(IWebPreferencesClient client, String uuid, Set<String> keys, boolean getPrivate);

	boolean requestSet(IWebPreferencesClient client, String uuid, Map<String, String> values, boolean setPrivate);
}
