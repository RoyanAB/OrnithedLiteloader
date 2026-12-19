/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.client.gui;

import net.minecraft.client.gui.GuiButton;

public interface ScrollPanelContent {
	int getScrollPanelContentHeight(GuiScrollPanel source);

	void drawScrollPanelContent(GuiScrollPanel source, int mouseX, int mouseY, float partialTicks, int scrollAmt, int visibleHeight);

	void scrollPanelActionPerformed(GuiScrollPanel source, GuiButton control);

	void scrollPanelMousePressed(GuiScrollPanel source, int mouseX, int mouseY, int mouseButton);
}
