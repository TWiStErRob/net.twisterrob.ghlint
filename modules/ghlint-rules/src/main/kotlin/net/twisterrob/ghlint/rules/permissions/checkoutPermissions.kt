package net.twisterrob.ghlint.rules.permissions

import net.twisterrob.ghlint.model.Access
import net.twisterrob.ghlint.model.Permission
import net.twisterrob.ghlint.model.Scope
import net.twisterrob.ghlint.model.WorkflowStep

/** https://github.com/actions/checkout#recommended-permissions */
internal fun checkoutPermissions(step: WorkflowStep.Uses): Set<RequiredScope> {
	val inputs = step.with
	if (!inputs.isUsingGitHubToken("token") || !inputs.input("ssh-key").isNullOrBlank()) {
		return emptySet()
	}
	return setOf(
		RequiredScope(Scope(Permission.CONTENTS, Access.READ), "read the repository contents"),
	)
}
