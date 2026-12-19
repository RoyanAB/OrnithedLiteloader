package com.mumfrey.webprefs.interfaces;

public interface IWebPreferencesServiceMonitor {
	void onKeyRequestFailed();

	void onRequestFailed(Throwable th, int severity);
}
