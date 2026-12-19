package com.mumfrey.webprefs.interfaces;

import com.mumfrey.webprefs.framework.RequestFailureReason;
import net.minecraft.util.Session;

public interface IWebPreferencesServiceDelegate {
	String getHostName();

	Session getSession();

	void onReceivedResponse(IWebPreferencesRequest request, IWebPreferencesResponse response);

	void onRequestFailed(IWebPreferencesRequest request, Throwable th, RequestFailureReason reason);
}
