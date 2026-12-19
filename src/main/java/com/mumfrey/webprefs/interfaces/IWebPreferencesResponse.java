package com.mumfrey.webprefs.interfaces;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

public interface IWebPreferencesResponse extends Serializable {
	String getResponse();

	String getMessage();

	Throwable getThrowable();

	String getUUID();

	String getServerId();

	boolean hasSetters();

	Set<String> getSetters();

	boolean hasValues();

	Map<String, String> getValues();
}
