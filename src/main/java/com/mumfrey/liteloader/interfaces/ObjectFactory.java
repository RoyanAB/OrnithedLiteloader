/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import com.mumfrey.liteloader.common.GameEngine;
import com.mumfrey.liteloader.core.ClientPluginChannels;
import com.mumfrey.liteloader.core.LiteLoaderEventBroker;
import com.mumfrey.liteloader.core.PacketEvents;
import com.mumfrey.liteloader.core.ServerPluginChannels;
import com.mumfrey.liteloader.permissions.PermissionsManagerClient;
import com.mumfrey.liteloader.permissions.PermissionsManagerServer;
import com.mumfrey.liteloader.util.Input;
import net.minecraft.server.MinecraftServer;

/**
 * Factory for generating loader managament objects based on the environment
 *
 * @param <TClient> Type of the client runtime, "Minecraft" on client and null
 *                  on the server
 * @param <TServer> Type of the server runtime, "IntegratedServer" on the client
 *                  "MinecraftServer" on the server
 * @author Adam Mummery-Smith
 */
public interface ObjectFactory<TClient, TServer extends MinecraftServer> {
	LiteLoaderEventBroker<TClient, TServer> getEventBroker();

	PacketEvents getPacketEventBroker();

	Input getInput();

	GameEngine<TClient, TServer> getGameEngine();

	PanelManager<?> getPanelManager();

	ClientPluginChannels getClientPluginChannels();

	ServerPluginChannels getServerPluginChannels();

	PermissionsManagerClient getClientPermissionManager();

	PermissionsManagerServer getServerPermissionManager();

	void preBeginGame();
}
