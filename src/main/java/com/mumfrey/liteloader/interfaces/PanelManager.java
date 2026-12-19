/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import com.mumfrey.liteloader.api.PostRenderObserver;
import com.mumfrey.liteloader.api.TickObserver;
import com.mumfrey.liteloader.core.LiteLoaderMods;
import com.mumfrey.liteloader.modconfig.ConfigManager;

/**
 * Interface for the liteloader panel manager, abstracted because we don't have
 * the class GuiScreen on the server.
 *
 * @param <TParentScreen> GuiScreen class, must be generic because we don't have
 *                        GuiScreen on the server side
 * @author Adam Mummery-Smith
 */
public interface PanelManager<TParentScreen> extends TickObserver, PostRenderObserver {
	/**
	 * @param mods
	 * @param configManager
	 */
	void init(LiteLoaderMods mods, ConfigManager configManager);

	/**
	 *
	 */
	void onStartupComplete();

	/**
	 * Hide the LiteLoader tab
	 */
	void hideTab();

	/**
	 * Set the LiteLoader tab's visibility
	 */
	void setTabVisible(boolean show);

	/**
	 * Get whether the LiteLoader tab is visible
	 */
	boolean isTabVisible();

	/**
	 * Set whether the LiteLoader tab should remain expanded
	 */
	void setTabAlwaysExpanded(boolean expand);

	/**
	 * Get whether the LiteLoader tab should remain expanded
	 */
	boolean isTabAlwaysExpanded();

	/**
	 * Display the LiteLoader panel
	 *
	 * @param parentScreen Parent screen to display the panel on top of
	 */
	void displayLiteLoaderPanel(TParentScreen parentScreen);

	/**
	 * Get the number of startup errors
	 */
	int getStartupErrorCount();

	/**
	 * Get the number of critical startup errors
	 */
	int getCriticalErrorCount();

	/**
	 * Set the current notification text
	 */
	void setNotification(String notification);
}
