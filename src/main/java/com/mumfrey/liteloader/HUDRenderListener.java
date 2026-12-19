/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader;

/**
 * Interface for mods which want callbacks when the HUD is rendered
 *
 * @author Adam Mummery-Smith
 */
public interface HUDRenderListener extends LiteMod {
	void onPreRenderHUD(int screenWidth, int screenHeight);

	void onPostRenderHUD(int screenWidth, int screenHeight);
}
