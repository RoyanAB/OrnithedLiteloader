/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.api.manager;

import com.mumfrey.liteloader.api.LiteAPI;

import java.util.regex.Pattern;

/**
 * Interface for the API Provider, which manages API instances and lifecycle
 *
 * @author Adam Mummery-Smith
 */
public interface APIProvider {
	Pattern idAndRevisionPattern = Pattern.compile("^([^@]+)@([0-9]{1,5})$");

	/**
	 * Get all available API instances in an array
	 */
	LiteAPI[] getAPIs();

	/**
	 * Returns true if the specified API is available
	 *
	 * @param identifier API identifier (case sensitive) or API
	 *                   identifier-plus-minrevision in the form "identifier@minver"
	 */
	boolean isAPIAvailable(String identifier);

	/**
	 * Returns true if the specified API is available
	 *
	 * @param identifier  API identifier (case sensitive)
	 * @param minRevision minimum required revision
	 */
	boolean isAPIAvailable(String identifier, int minRevision);

	/**
	 * Gets a specific API by identifier
	 *
	 * @param identifier API identifier (case sensitive)
	 */
	LiteAPI getAPI(String identifier);

	/**
	 * Gets a specific API by class
	 *
	 * @param apiClass
	 */
	<T extends LiteAPI> T getAPI(Class<T> apiClass);
}
