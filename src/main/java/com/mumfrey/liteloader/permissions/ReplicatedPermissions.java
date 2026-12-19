/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.permissions;

/**
 * Represents a set of permissions assigned by a remote authority such as a
 * server.
 *
 * @author Adam Mummery-Smith
 */
public interface ReplicatedPermissions extends Permissions {
	/**
	 * Get the time that this object was received from the remote authority
	 */
	long getReplicationTime();

	/**
	 * Return true if this permissions object is valid (within cache period)
	 */
	boolean isValid();

	/**
	 * Forcibly invalidate this permission container, forces update at the next
	 * opportunity.
	 */
	void invalidate();

	/**
	 * Temporarily forces the permissions object to be valid to prevent repeated
	 * revalidation.
	 */
	void notifyRefreshPending();
}
