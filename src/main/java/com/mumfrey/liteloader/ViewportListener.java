/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader;

import net.minecraft.client.gui.ScaledResolution;

public interface ViewportListener extends LiteMod {
	void onViewportResized(ScaledResolution resolution, int displayWidth, int displayHeight);

	void onFullScreenToggled(boolean fullScreen);
}
