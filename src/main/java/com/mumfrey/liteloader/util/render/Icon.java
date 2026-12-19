/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.util.render;

public interface Icon {
	int getIconWidth();

	int getIconHeight();

	float getMinU();

	float getMaxU();

	float getInterpolatedU(double slice);

	float getMinV();

	float getMaxV();

	float getInterpolatedV(double slice);

	String getIconName();
}
