package net.twisterrob.ghlint.rules.permissions

import net.twisterrob.ghlint.model.Access
import net.twisterrob.ghlint.model.Permission
import net.twisterrob.ghlint.model.Scope
import net.twisterrob.ghlint.model.WorkflowStep

/** https://github.com/github/codeql-action/blob/main/upload-sarif/action.yml */
internal fun uploadSarifPermissions(step: WorkflowStep.Uses): Set<RequiredScope> {
	// Code scanning accepts uploads from pull_request runs with a read-only token.
	// https://docs.github.com/en/code-security/reference/code-scanning/troubleshoot-analysis-errors/resource-not-accessible
	if (!step.with.isUsingGitHubToken("token") || step.parent.parent.events == setOf("pull_request")) {
		return emptySet()
	}
	return setOf(
		RequiredScope(Scope(Permission.SECURITY_EVENTS, Access.WRITE), "upload SARIF results to code scanning"),
	)
}
