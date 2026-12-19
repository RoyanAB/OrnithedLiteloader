/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.client.ducks;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;

import java.util.Map;

public interface IRenderManager {
	Map<Class<? extends Entity>, Render<? extends Entity>> getRenderMap();
}
