package com.mumfrey.webprefs.interfaces;

/**
 * Reliable WebPreferences, no this isn't implemented yet
 *
 * @author Adam Mummery-Smith
 */
public interface IReliableWebPreferences extends IWebPreferences {
	void isSynchronised(String key);

	void setWithNotify(String key, String value, IWebPreferencesListener listener);
}
