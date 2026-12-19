/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.launch;

import com.mumfrey.liteloader.api.manager.APIAdapter;
import com.mumfrey.liteloader.api.manager.APIProvider;
import com.mumfrey.liteloader.core.EnabledModsList;
import com.mumfrey.liteloader.core.LiteLoaderVersion;
import com.mumfrey.liteloader.core.api.repository.Repository;
import com.mumfrey.liteloader.interfaces.LoaderEnumerator;

import java.io.File;

/**
 * The Loader Environment, contains accessors for getting information about the
 * current Loader session such as the game directories, profile, and API
 * management classes.
 * <p>
 * Launch namespace, so loaded by the AppClassLoader
 *
 * @author Adam Mummery-Smith
 */
public interface LoaderEnvironment extends GameEnvironment {
	enum EnvironmentType {
		CLIENT,
		DEDICATEDSERVER
	}

	EnvironmentType getType();

	/**
	 * Get the API Adapter, the API Adapter provides functionality for working
	 * with all loaded APIs.
	 */
	APIAdapter getAPIAdapter();

	/**
	 * Get the API Provider, the API Provider contains API instances for the
	 * current session.
	 */
	APIProvider getAPIProvider();

	/**
	 * The enabled mods list is a serialisable class which contains information
	 * about which mods are enabled/disabled.
	 */
	EnabledModsList getEnabledModsList();

	/**
	 * The mod repository defined by command-line option which specifies a JSON
	 * file defining a mod repository
	 */
	Repository getModRepository();

	/**
	 * The enumerator manages mod container and class discovery
	 */
	LoaderEnumerator getEnumerator();

	/**
	 * Get the version-specific mods folder
	 */
	File getVersionedModsFolder();

	/**
	 * Get the configuration base folder
	 */
	File getConfigBaseFolder();

	/**
	 * Get the version-agnostic mod config folder
	 */
	File getCommonConfigFolder();

	/**
	 * Get the version-specific config folder
	 */
	File getVersionedConfigFolder();

	/**
	 * Inflect a versioned configuration path for a specific version
	 *
	 * @param version
	 */
	File inflectVersionedConfigPath(LiteLoaderVersion version);

	boolean addCascadedTweaker(String tweakClass, int priority);

	ClassTransformerManager getTransformerManager();
}
