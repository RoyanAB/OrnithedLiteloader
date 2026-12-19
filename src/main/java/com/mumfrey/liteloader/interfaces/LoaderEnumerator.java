/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import com.mumfrey.liteloader.LiteMod;
import com.mumfrey.liteloader.core.ModInfo;

import java.util.Collection;
import java.util.Map;

/**
 * Interface for the enumerator
 *
 * @author Adam Mummery-Smith
 */
public interface LoaderEnumerator extends ModularEnumerator {
	/**
	 * Perform pre-init tasks (container discovery)
	 */
	void onPreInit();

	/**
	 * Perform init tasks (injection and mod discovery)
	 */
	void onInit();

	/**
	 * Check API requirements for the supplied container
	 *
	 * @param container
	 */
	boolean checkAPIRequirements(LoadableMod<?> container);

	/**
	 * Check intra-mod dependencies for the supplied container
	 *
	 * @param base
	 */
	boolean checkDependencies(LoadableMod<?> base);

	/**
	 * Inflect mod identifier from the supplied mod class
	 *
	 * @param modClass
	 */
	String getIdentifier(Class<? extends LiteMod> modClass);

	/**
	 * Get the container which the specified mod is loaded from
	 *
	 * @param modClass
	 */
	LoadableMod<?> getContainer(Class<? extends LiteMod> modClass);

	/**
	 * Get the container for the specified mod identifier
	 *
	 * @param identifier
	 */
	LoadableMod<?> getContainer(String identifier);

	/**
	 * Get all containers identified at discover-time as disabled
	 */
	Collection<? extends ModInfo<Loadable<?>>> getDisabledContainers();

	/**
	 * Get all bad containers
	 */
	Collection<? extends ModInfo<Loadable<?>>> getBadContainers();

	/**
	 * @param modClass
	 * @param metaDataKey
	 * @param defaultValue
	 */
	String getModMetaData(Class<? extends LiteMod> modClass, String metaDataKey, String defaultValue);

	/**
	 * Get the total number of mods to load
	 */
	int modsToLoadCount();

	/**
	 * Get all mods to load
	 */
	Collection<? extends ModInfo<LoadableMod<?>>> getModsToLoad();

	/**
	 * Get all tweakers which were injected
	 */
	Collection<? extends ModInfo<Loadable<?>>> getInjectedTweaks();

	/**
	 * Get the shared modlist data
	 */
	Map<String, Map<String, String>> getSharedModList();
}
