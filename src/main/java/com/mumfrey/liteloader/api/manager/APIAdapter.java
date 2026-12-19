/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.api.manager;

import com.mumfrey.liteloader.api.CoreProvider;
import com.mumfrey.liteloader.api.LiteAPI;
import com.mumfrey.liteloader.api.Observer;
import com.mumfrey.liteloader.interfaces.InterfaceRegistry;

import java.util.List;

/**
 * API Adapter provides convenience methods for invoking actions on ALL
 * registered APIs
 *
 * @author Adam Mummery-Smith
 */
public interface APIAdapter {
	/**
	 * APIs should register their mixin configs and set up the mixin environment
	 * here.
	 */
	void initMixins();

	/**
	 * Aggregate and return required transformers from all registered APIs
	 */
	List<String> getRequiredTransformers();

	/**
	 * Aggregate and return required downstream transformers from all registered
	 * APIs
	 */
	List<String> getRequiredDownstreamTransformers();

	/**
	 * Register interfaces from all registered APIs with the specified registry
	 */
	void registerInterfaces(InterfaceRegistry interfaceManager);

	/**
	 * Get the CoreProviders for the specified API. Consuming classes should
	 * call this method instead of calling API::getCoreProviders() directly
	 * since getCoreProviders() should only be invoked once and the resulting
	 * collection is cached by the API Adapter
	 */
	List<CoreProvider> getCoreProviders();

	/**
	 * Get the observers for the specified API. Consuming classes should call
	 * this method instead of calling API::getObservers() directly since
	 * getObservers() should only be invoked once and the resulting list is
	 * cached by the API Adapter
	 *
	 * @param api API to get observers for
	 */
	List<? extends Observer> getObservers(LiteAPI api);

	/**
	 * Get the observers for the specified API which implement the specified
	 * Observer interface. Always returns a valid list (even if empty) and
	 * doesn't return null.
	 *
	 * @param api          API to get observers for
	 * @param observerType type of observer to search for
	 */
	<T extends Observer> List<T> getObservers(LiteAPI api, Class<T> observerType);

	/**
	 * Get the observers for all registered APIs which implement the specified
	 * Observer interface. Always returns a valid list (even if empty) and
	 * doesn't return null. Also includes core providers
	 *
	 * @param observerType type of observer to search for
	 */
	<T extends Observer> List<T> getAllObservers(Class<T> observerType);

	/**
	 * @param api
	 */
	List<? extends Observer> getPreInitObservers(LiteAPI api);

	/**
	 * @param observerType
	 */
	<T extends Observer> List<T> getPreInitObservers(Class<T> observerType);
}
