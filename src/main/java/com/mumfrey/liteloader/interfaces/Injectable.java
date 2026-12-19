/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import com.mumfrey.liteloader.launch.InjectionStrategy;
import net.minecraft.launchwrapper.LaunchClassLoader;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * Interface for objects which can be injected into the classpath
 *
 * @author Adam Mummery-Smith
 */
public interface Injectable {
	/**
	 * Get the URL of this injectable resource
	 *
	 * @throws MalformedURLException
	 */
	URL getURL() throws MalformedURLException;

	/**
	 * Returns true if this object has been injected already
	 */
	boolean isInjected();

	/**
	 * @param classLoader
	 * @param injectIntoParent
	 * @return whether the injection was successful or not
	 * @throws MalformedURLException
	 */
	boolean injectIntoClassPath(LaunchClassLoader classLoader, boolean injectIntoParent) throws MalformedURLException;

	/**
	 * Get the injection strategy for this object
	 */
	InjectionStrategy getInjectionStrategy();
}
