package net.twisterrob.ghlint.rules.permissions

import net.twisterrob.ghlint.model.Scope
import net.twisterrob.ghlint.model.WorkflowStep

internal typealias InferRequiredPermissions = (WorkflowStep.Uses) -> Set<RequiredScope>

internal data class RequiredScope(
	val scope: Scope,
	val reason: String,
)
