package net.twisterrob.ghlint.rules

import net.twisterrob.ghlint.model.WorkflowStep
import net.twisterrob.ghlint.model.effectivePermissions
import net.twisterrob.ghlint.model.effectiveScopes
import net.twisterrob.ghlint.rule.Example
import net.twisterrob.ghlint.rule.Issue
import net.twisterrob.ghlint.rule.Reporting
import net.twisterrob.ghlint.rule.report
import net.twisterrob.ghlint.rule.visitor.VisitorRule
import net.twisterrob.ghlint.rule.visitor.WorkflowVisitor
import net.twisterrob.ghlint.rules.permissions.InferRequiredPermissions
import net.twisterrob.ghlint.rules.permissions.checkoutPermissions
import net.twisterrob.ghlint.rules.permissions.uploadSarifPermissions

public class RequiredPermissionsRule internal constructor(
	private val definitions: Map<String, InferRequiredPermissions>,
) : VisitorRule, WorkflowVisitor {

	public constructor() : this(REQUIRED_PERMISSIONS)

	override val issues: List<Issue> = listOf(MissingRequiredActionPermissions)

	override fun visitWorkflowUsesStep(reporting: Reporting, step: WorkflowStep.Uses) {
		super.visitWorkflowUsesStep(reporting, step)

		val action = step.uses.action
		val infer = definitions[action] ?: return
		val permissions = step.parent.effectivePermissions ?: return
		val requirements = infer(step)
		if (requirements.isEmpty()) return

		val granted = permissions.effectiveScopes
		requirements.filterNot { it.scope in granted }.forEach { required ->
			reporting.report(MissingRequiredActionPermissions, step) {
				"${it} requires `${required.scope}` for `${action}` to ${required.reason}."
			}
		}
	}

	private companion object {

		val REQUIRED_PERMISSIONS: Map<String, InferRequiredPermissions> = mapOf(
			"actions/checkout" to ::checkoutPermissions,
			"github/codeql-action/upload-sarif" to ::uploadSarifPermissions,
		)

		val MissingRequiredActionPermissions = Issue(
			id = "MissingRequiredActionPermissions",
			title = "An action needs a permission that the workflow or job does not grant.",
			description = """
				When a step uses the built-in `GITHUB_TOKEN`, grant it the access its action needs.

				* [actions/checkout](https://github.com/actions/checkout#recommended-permissions) needs
				  `contents: read` to fetch the repository unless you provide an SSH key or another token.
				* [github/codeql-action/upload-sarif](https://github.com/github/codeql-action/blob/main/upload-sarif/action.yml)
				  needs `security-events: write` to upload results. GitHub allows uploads with a read-only token
				  for workflows triggered only by `pull_request`.

				[Job permissions](https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-syntax#jobsjob_idpermissions)
				replace workflow permissions. Omitted scopes get no access and write access includes read access.
				If neither level declares permissions, the repository defaults are unknown and this rule skips the step.
			""".trimIndent(),
			compliant = listOf(
				Example(
					explanation = "The job grants checkout access to the repository contents.",
					content = """
						on: push
						jobs:
						  example:
						    runs-on: ubuntu-latest
						    permissions:
						      contents: read
						    steps:
						      - uses: actions/checkout@v7
					""".trimIndent(),
				),
				Example(
					explanation = "The job inherits read access from the workflow.",
					content = """
						on: push
						permissions:
						  contents: read
						jobs:
						  example:
						    runs-on: ubuntu-latest
						    steps:
						      - uses: actions/checkout@v7
					""".trimIndent(),
				),
			),
			nonCompliant = listOf(
				Example(
					explanation = "Granting only pull request access leaves checkout without access to the contents.",
					content = """
						on: push
						jobs:
						  example:
						    runs-on: ubuntu-latest
						    permissions:
						      pull-requests: write
						    steps:
						      - uses: actions/checkout@v7
					""".trimIndent(),
				),
				Example(
					explanation = "Read access alone does not allow the job to upload SARIF results on push.",
					content = """
						on: push
						jobs:
						  example:
						    runs-on: ubuntu-latest
						    permissions:
						      security-events: read
						    steps:
						      - uses: github/codeql-action/upload-sarif@v4
						        with:
						          sarif_file: results.sarif
					""".trimIndent(),
				),
			),
		)
	}
}
