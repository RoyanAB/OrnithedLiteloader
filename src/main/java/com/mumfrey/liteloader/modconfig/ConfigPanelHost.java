/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.modconfig;

import com.mumfrey.liteloader.LiteMod;

/**
 * Interface for object which can host configuration panels
 *
 * @author Adam Mummery-Smith
 */
public interface ConfigPanelHost {
	/**
	 * Get the mod instance which owns the panel
	 */
	<TModClass extends LiteMod> TModClass getMod();

	/**
	 * Get the width of the configuration panel area
	 */
	int getWidth();

	/**
	 * Get the height of the configuration panel area
	 */
	int getHeight();

	/**
	 * Notify the panel host that the panel wishes to close
	 */
	void close();

	/**
	 * Notify the panel host that the panel wishes to advance to the next panel
	 */
//    public abstract void next();

	/**
	 * Notify the panel host that the panel wishes to go back to the previous
	 * panel.
	 */
//    public abstract void previous();
}
