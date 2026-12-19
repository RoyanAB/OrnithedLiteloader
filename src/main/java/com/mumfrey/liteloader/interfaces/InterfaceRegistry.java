/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import com.mumfrey.liteloader.api.InterfaceProvider;
import com.mumfrey.liteloader.api.Listener;
import com.mumfrey.liteloader.api.LiteAPI;

/**
 *
 * @author Adam Mummery-Smith
 */
public interface InterfaceRegistry {
	void registerAPI(LiteAPI api);

	void registerInterface(InterfaceProvider provider, Class<? extends Listener> interfaceType);

	void registerInterface(InterfaceProvider provider, Class<? extends Listener> interfaceType, int priority);

	void registerInterface(InterfaceProvider provider, Class<? extends Listener> interfaceType, int priority, boolean exclusive);
}
