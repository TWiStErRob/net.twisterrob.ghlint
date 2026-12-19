package net.twisterrob.ghlint.model

/**
 * Includes `none` for omitted permissions and the implicit read access granted by write.
 * GitHub only supports `write` and `none` for `id-token`.
 */
public val Permissions.effectiveScopes: Set<Scope>
	get() = buildSet {
		for (permission in Permission.entries) {
			val access = this@effectiveScopes[permission]
			add(Scope(permission, access))
			if (access == Access.WRITE && permission != Permission.ID_TOKEN) {
				add(Scope(permission, Access.READ))
			}
		}
	}
