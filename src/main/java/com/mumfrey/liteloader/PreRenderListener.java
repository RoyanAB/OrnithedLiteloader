/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader;

import net.minecraft.client.renderer.RenderGlobal;

/**
 * Render callbacks that get called before certain render events
 *
 * @author Adam Mummery-Smith
 */
public interface PreRenderListener extends LiteMod {
	/**
	 * Called immediately before rendering of the world (including the sky) is
	 * started.
	 *
	 * @param partialTicks
	 */
	void onRenderWorld(float partialTicks);

	/**
	 * Called <b>after</b> the world camera transform is initialised, may be
	 * called more than once per frame if anaglyph is enabled.
	 *
	 * @param partialTicks
	 * @param pass
	 * @param timeSlice
	 */
	void onSetupCameraTransform(float partialTicks, int pass, long timeSlice);

	/**
	 * Called when the sky is rendered, may be called more than once per frame
	 * if anaglyph is enabled.
	 *
	 * @param partialTicks
	 * @param pass
	 */
	void onRenderSky(float partialTicks, int pass);

	/**
	 * Called immediately before the clouds are rendered, may be called more
	 * than once per frame if anaglyph is enabled.
	 *
	 * @param renderGlobal
	 * @param partialTicks
	 * @param pass
	 */
	void onRenderClouds(float partialTicks, int pass, RenderGlobal renderGlobal);

	/**
	 * Called before the terrain is rendered, may be called more than once per
	 * frame if anaglyph is enabled.
	 *
	 * @param partialTicks
	 * @param pass
	 */
	void onRenderTerrain(float partialTicks, int pass);
}
