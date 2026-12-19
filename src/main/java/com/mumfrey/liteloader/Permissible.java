/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader;

import com.mumfrey.liteloader.permissions.PermissionsManager;
import com.mumfrey.liteloader.permissions.PermissionsManagerClient;

/**
 * Interface for mods which use the ClientPermissions system
 *
 * @author Adam Mummery-Smith
 */
public interface Permissible extends LiteMod {
	/**
	 * Returns the node name of the mod, replicated permissions will be of the
	 * form mod.<name>.permission.node so this method must return a valid name
	 * for use in permission nodes. This method must also return the same value
	 * every time it is called since permissible names are not necessarily
	 * cached.
	 *
	 * @return Permissible name
	 */
	String getPermissibleModName();

	/**
	 * The mod version to replicate to the server
	 *
	 * @return Mod version as a float
	 */
	float getPermissibleModVersion();

	/**
	 * Called by the permissions manager at initialisation to instruct the mod
	 * to populate the list of permissions it supports. This method should call
	 * back against the supplied permissions manager to register the permissions
	 * to be sent to the server when connecting.
	 *
	 * @param permissionsManager Client permissions manager
	 */
	void registerPermissions(PermissionsManagerClient permissionsManager);

	/**
	 * Called when the permissions set is cleared
	 *
	 * @param manager
	 */
	void onPermissionsCleared(PermissionsManager manager);

	/**
	 * Called when the permissions are changed (eg. when new permissions are
	 * received from the server)
	 *
	 * @param manager
	 */
	void onPermissionsChanged(PermissionsManager manager);
}
