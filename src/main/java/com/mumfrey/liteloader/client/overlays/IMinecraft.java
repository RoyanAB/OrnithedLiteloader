/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.client.overlays;

import net.minecraft.client.resources.IResourcePack;
import net.minecraft.util.Timer;

import java.util.List;

/**
 * Interface containing injected accessors for Minecraft
 *
 * @author Adam Mummery-Smith
 */
public interface IMinecraft {
	/**
	 * Get the timer instance
	 */
	Timer getTimer();

	/**
	 * Get the "running" flag
	 */
	boolean isRunning();

	/**
	 * Get the default resource packs set
	 */
	List<IResourcePack> getDefaultResourcePacks();

	/**
	 * Get the current server address (from connection)
	 */
	String getServerName();

	/**
	 * Get the current server port (from connection)
	 */
	int getServerPort();

	/**
	 * Notify the client that the window was resized
	 *
	 * @param width
	 * @param height
	 */
	void onResizeWindow(int width, int height);

}
