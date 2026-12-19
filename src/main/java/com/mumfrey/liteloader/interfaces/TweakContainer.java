/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import java.util.List;

/**
 * Interface for loadables which can contain tweaks and transformers
 *
 * @author Adam Mummery-Smith
 */
public interface TweakContainer<L> extends MixinContainer<L> {
	/**
	 * Get whether this tweak container has a defined tweak class in its
	 * metadata.
	 */
	boolean hasTweakClass();

	/**
	 * Get the tweak class name defined in the metadata
	 */
	String getTweakClassName();

	/**
	 * Get the priority value for this tweak
	 */
	int getTweakPriority();

	/**
	 * Get classpath entries defined in the metadata
	 */
	String[] getClassPathEntries();

	/**
	 * Get whether this container defines any transformer classes
	 */
	boolean hasClassTransformers();

	/**
	 * Get class transformers defined in the metadata
	 */
	List<String> getClassTransformerClassNames();

	/**
	 * True if this container defines event transformers via JSON
	 */
	boolean hasEventTransformers();
}
