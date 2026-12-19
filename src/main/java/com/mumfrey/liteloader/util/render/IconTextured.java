/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.util.render;

import net.minecraft.util.ResourceLocation;

/**
 * Icon with a texture and tooltip allocated to it
 *
 * @author Adam Mummery-Smith
 */
public interface IconTextured extends Icon {
	/**
	 * Get tooltip text, return null for no tooltip
	 */
	String getDisplayText();

	/**
	 * Get the texture resource for this icon
	 */
	ResourceLocation getTextureResource();

	/**
	 * Get the U coordinate on the texture for this icon
	 */
	int getUPos();

	/**
	 * Get the V coordinate on the texture for this icon
	 */
	int getVPos();
}
