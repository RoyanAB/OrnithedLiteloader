/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.interfaces;

import java.util.Collection;
import java.util.Set;

public interface MixinContainer<L> extends Loadable<L>, Injectable {

	/**
	 * Get whether this container has any mixins
	 */
	boolean hasMixins();

	/**
	 * Get this mod's list of mixin configs
	 */
	Set<String> getMixinConfigs();

	/**
	 * Register a mixin error with the container
	 *
	 * @param th caught throwable
	 */
	void registerMixinError(Throwable th);

	/**
	 * @return mixin errors
	 */
	Collection<Throwable> getMixinErrors();

}
