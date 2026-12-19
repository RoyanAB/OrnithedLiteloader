package com.mumfrey.webprefs.interfaces;

import java.io.Serializable;
import java.net.URI;
import java.util.Map;
import java.util.Set;

public interface IWebPreferencesRequest extends Serializable {
	IWebPreferencesServiceDelegate getDelegate();

	boolean isValidationRequired();

	URI getRequestURI();

	String getUUID();

	Set<String> getKeys();

	Map<String, String> getPostVars();

	void onReceivedResponse(IWebPreferencesResponse response);
}
