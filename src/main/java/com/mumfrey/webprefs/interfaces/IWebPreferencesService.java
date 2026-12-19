package com.mumfrey.webprefs.interfaces;

public interface IWebPreferencesService {
	void addMonitor(IWebPreferencesServiceMonitor monitor);

	void submit(IWebPreferencesRequest request);
}
