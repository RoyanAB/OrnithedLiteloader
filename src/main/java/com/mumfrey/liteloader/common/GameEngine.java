/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.common;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;

import java.util.List;

/**
 * @param <TClient> Type of the client runtime, "Minecraft" on client and null
 *                  on the server
 * @param <TServer> Type of the server runtime, "IntegratedServer" on the
 *                  client, "MinecraftServer" on the server
 * @author Adam Mummery-Smith
 */
public interface GameEngine<TClient, TServer extends MinecraftServer> {
	/**
	 * True if the environment is a client environment
	 */
	boolean isClient();

	/**
	 * True if the current environment is a server environment, always true on
	 * dedicated and true in single player.
	 */
	boolean isServer();

	/**
	 * True if the client is "in game", always true on server
	 */
	boolean isInGame();

	/**
	 * True if the game loop's "isRunning" flag is true
	 */
	boolean isRunning();

	/**
	 * True if the current world is single player, always false on the server
	 */
	boolean isSinglePlayer();

	/**
	 * Get the underlying client instance, returns a dummy on the server
	 */
	TClient getClient();

	/**
	 * Get the underlying server instance
	 */
	TServer getServer();

	/**
	 * Get the resources manager
	 */
	Resources<?, ?> getResources();

	/**
	 * Get the profiler instance
	 */
	Profiler getProfiler();

	/**
	 * Get the keybinding list, only supported on client will throw an exception
	 * on the server.
	 */
	List<KeyBinding> getKeyBindings();

	/**
	 * Set the keybinding list, only supported on client will throw an exception
	 * on the server.
	 *
	 * @param keyBindings
	 */
	void setKeyBindings(List<KeyBinding> keyBindings);
}
