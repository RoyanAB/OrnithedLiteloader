/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.client.overlays;

import net.minecraft.util.ResourceLocation;

/**
 * Adapter for EntityRenderer to expose some private functionality
 *
 * @author Adam Mummery-Smith
 */
public interface IEntityRenderer {
	boolean getUseShader();

	void setUseShader(boolean useShader);

	ResourceLocation[] getShaders();

	int getShaderIndex();

	void setShaderIndex(int shaderIndex);

	void selectShader(ResourceLocation shader);

	float getFOV(float partialTicks, boolean armFOV);

	void setupCamera(float partialTicks, int pass);
}
