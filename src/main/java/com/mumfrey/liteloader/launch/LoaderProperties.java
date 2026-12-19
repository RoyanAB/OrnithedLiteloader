/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.launch;

/**
 * Interface for the object which will manage loader properties (internal and
 * volatile).
 *
 * @author Adam Mummery-Smith
 */
public interface LoaderProperties {
	/**
	 * True if the "load tweaks" option is enabled and enumerator modules
	 */
	boolean loadTweaksEnabled();

	/**
	 * Get the mod pack branding from the non-volatile store
	 */
	String getBranding();

	/**
	 * Set a boolean property in the properties file
	 *
	 * @param propertyName
	 * @param value
	 */
	void setBooleanProperty(String propertyName, boolean value);

	/**
	 * Get a boolean property from the properties file
	 *
	 * @param propertyName
	 */
	boolean getBooleanProperty(String propertyName);

	/**
	 * Get a boolean property but write and return the supplied default value if
	 * the property doesn't exist
	 *
	 * @param propertyName
	 * @param defaultValue
	 */
	boolean getAndStoreBooleanProperty(String propertyName, boolean defaultValue);

	/**
	 * Set an integer property in the properties file
	 *
	 * @param propertyName
	 * @param value
	 */
	void setIntegerProperty(String propertyName, int value);

	/**
	 * Get an integer property from the properties file
	 *
	 * @param propertyName
	 */
	int getIntegerProperty(String propertyName);

	/**
	 * Get an integer property but write and return the supplied default value
	 * if the property doesn't exist
	 *
	 * @param propertyName
	 * @param defaultValue
	 */
	int getAndStoreIntegerProperty(String propertyName, int defaultValue);

	/**
	 * Get a stored mod revision number from the properties file
	 *
	 * @param modKey
	 */
	int getLastKnownModRevision(String modKey);

	/**
	 * Store a mod revision number in the properties file
	 *
	 * @param modKey
	 */
	void storeLastKnownModRevision(String modKey);

	/**
	 * Write the properties to disk
	 */
	void writeProperties();

	// General properties
	String OPTION_SOUND_MANAGER_FIX = "soundManagerFix";
	String OPTION_MOD_INFO_SCREEN = "modInfoScreen";
	String OPTION_NO_HIDE_TAB = "tabAlwaysExpanded";
	String OPTION_BRAND = "brand";
	String OPTION_LOADING_BAR = "loadingbar";
	String OPTION_JINPUT_DISABLE = "disableJInput";

	// Enumerator properties
	String OPTION_SEARCH_MODS = "search.mods";
	String OPTION_SEARCH_CLASSPATH = "search.classpath";
	String OPTION_SEARCH_JARFILES = "search.jarfiles";
	String OPTION_FORCE_INJECTION = "forceInjection";
}
