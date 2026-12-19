/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import com.mumfrey.liteloader.launch.LoaderEnvironment;

import java.io.File;

/**
 * Interface for things which are loadable, essentially mods and tweaks
 *
 * @param <L> base class type for Comparable<?> so that implementors can specify
 *            their Comparable type.
 * @author Adam Mummery-Smith
 */
public interface Loadable<L> extends Comparable<L> {
	/**
	 * Get the target resource
	 */
	L getTarget();

	/**
	 * Get the name of the loadable (usually the file name)
	 */
	String getName();

	/**
	 * Get the name to use when displaying this loadable, such as file name,
	 * identifier or friendly name
	 */
	String getDisplayName();

	/**
	 * Get the location (path or URL) of this loadable
	 */
	String getLocation();

	/**
	 * Get the identifier (usually "name" from metadata) of this loadable, used
	 * as the exclusivity key for mods and also the metadata key
	 */
	String getIdentifier();

	/**
	 * Get the version specified in the metadata or other location
	 */
	String getVersion();

	/**
	 * Get the author specified in the metadata
	 */
	String getAuthor();

	/**
	 * Get the description
	 */
	String getDescription(String key);

	/**
	 * Returns true if this is an external jar containing a tweak rather than a
	 * mod.
	 */
	boolean isExternalJar();

	/**
	 * Returns true if this loadable supports being enabled and disabled via the
	 * GUI.
	 */
	boolean isToggleable();

	/**
	 * Get whether this loadable is currently enabled in the context of the
	 * supplied mods list.
	 *
	 * @param environment
	 */
	boolean isEnabled(LoaderEnvironment environment);

	/**
	 * Get whether this loadable is a file container
	 */
	boolean isFile();

	/**
	 * Get whether this loadable is a directory container
	 */
	boolean isDirectory();

	/**
	 * If isFile or isDirectory return true then this method returns the inner
	 * File instance, otherwise returns null.
	 */
	File toFile();

	/**
	 * Get whether this container requires early injection, eg. it contains a
	 * tweaker, transformer or mixins
	 */
	boolean requiresPreInitInjection();
}
