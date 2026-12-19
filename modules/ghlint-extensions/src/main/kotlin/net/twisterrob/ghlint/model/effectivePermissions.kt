package net.twisterrob.ghlint.model

/**
 * Job permissions replace the entire workflow declaration, even for `permissions: {}`.
 * Without either declaration the repository defaults are unknown.
 */
public val Job.effectivePermissions: Permissions?
	get() = permissions ?: parent.permissions
