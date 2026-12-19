/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import com.mumfrey.liteloader.api.EnumeratorModule;
import com.mumfrey.liteloader.api.EnumeratorPlugin;
import com.mumfrey.liteloader.core.ModInfo;

import java.io.File;

/**
 * Interface for the mod enumerator
 *
 * @author Adam Mummery-Smith
 */
public interface ModularEnumerator {
	/**
	 * Register a pluggable module into the enumerator
	 *
	 * @param module
	 */
	void registerModule(EnumeratorModule module);

	/**
	 * Register a plugin into the enumerator
	 *
	 * @param plugin
	 */
	void registerPlugin(EnumeratorPlugin plugin);

	/**
	 * @param container
	 */
	boolean registerModContainer(LoadableMod<?> container);

	/**
	 * @param container
	 * @param reason
	 */
	void registerBadContainer(Loadable<?> container, String reason);

	/**
	 * @param container
	 */
	boolean registerTweakContainer(TweakContainer<File> container);

	/**
	 * @param container
	 * @param registerContainer
	 */
	void registerModsFrom(LoadableMod<?> container, boolean registerContainer);

	/**
	 * @param mod
	 */
	void registerMod(ModInfo<LoadableMod<?>> mod);
}
