package com.mumfrey.webprefs.interfaces;

import com.mumfrey.webprefs.framework.RequestFailureReason;

import java.util.Map;
import java.util.Set;

public interface IWebPreferencesClient {
	void onGetRequestSuccess(String uuid, Map<String, String> values);

	void onSetRequestSuccess(String uuid, Set<String> keys);

	void onGetRequestFailed(String uuid, Set<String> keys, RequestFailureReason reason);

	void onSetRequestFailed(String uuid, Set<String> keys, RequestFailureReason reason);
}
