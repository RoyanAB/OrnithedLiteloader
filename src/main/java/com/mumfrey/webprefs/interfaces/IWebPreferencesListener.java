package com.mumfrey.webprefs.interfaces;

import java.util.Set;

public interface IWebPreferencesListener {
	void onCommitSuccess(IReliableWebPreferences preferences, Set<String> keys);

	void onCommitFailed(IReliableWebPreferences preferences, Set<String> keys);
}
