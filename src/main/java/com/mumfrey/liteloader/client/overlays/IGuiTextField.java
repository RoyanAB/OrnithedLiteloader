/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.client.overlays;

/**
 * Adapter for GuiTextField to expose internal properties, mainly to allow
 * sensible subclassing.
 *
 * @author Adam Mummery-Smith
 */
public interface IGuiTextField {
	int getXPosition();

	void setXPosition(int xPosition);

	int getYPosition();

	void setYPosition(int yPosition);

	int getInternalWidth();

	void setInternalWidth(int width);

	int getHeight();

	void setHeight(int height);

	boolean isEnabled();

	int getLineScrollOffset();

	int getTextColor();

	int getDisabledTextColour();

}
