/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.client.gui.modlist;

import com.mumfrey.liteloader.client.gui.GuiLiteLoaderPanel;

public interface ModListContainer {
	GuiLiteLoaderPanel getParentScreen();

	void setEnableButtonVisible(boolean visible);

	void setConfigButtonVisible(boolean visible);

	void setEnableButtonText(String displayString);

	void showConfig();

	void scrollTo(int yPos, int modHeight);
}
