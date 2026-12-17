package net.twisterrob.ghlint.rules

import io.kotest.matchers.shouldHave
import net.twisterrob.ghlint.model.Access
import net.twisterrob.ghlint.model.Permission
import net.twisterrob.ghlint.model.Scope
import net.twisterrob.ghlint.rules.permissions.RequiredScope
import net.twisterrob.ghlint.testing.aFinding
import net.twisterrob.ghlint.testing.check
import net.twisterrob.ghlint.testing.exactFindings
import net.twisterrob.ghlint.testing.invoke
import net.twisterrob.ghlint.testing.noFindings
import net.twisterrob.ghlint.testing.singleFinding
import net.twisterrob.ghlint.testing.test
import net.twisterrob.ghlint.testing.workflow
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

class RequiredPermissionsRuleTest {

	@TestFactory fun metadata() = test(RequiredPermissionsRule::class)

	@Test fun `reports each missing scope with its own reason on the step that requires it`() {
		val rule = RequiredPermissionsRule(
			mapOf(
				"some/action" to { step ->
					if (step.uses.ref == "v2") {
						setOf(
							RequiredScope(Scope(Permission.CONTENTS, Access.READ), "read files"),
							RequiredScope(Scope(Permission.CHECKS, Access.WRITE), "publish checks"),
							RequiredScope(Scope(Permission.ISSUES, Access.WRITE), "close issues"),
						)
					} else {
						emptySet()
					}
				},
			),
		)
		val file = workflow(
			"""
				on: push
				permissions:
				  contents: write
				  issues: read
				jobs:
				  test:
				    runs-on: test
				    steps:
				      - uses: some/action@v1
				      - uses: some/action@v2
			""".trimIndent(),
		)

		val results = rule.check(file)

		results shouldHave exactFindings(
			aFinding(
				issue = "MissingRequiredActionPermissions",
				message = "Step[some/action@v2] in Job[test] requires `checks: write` for `some/action` to publish checks.",
				location = file("-", 3),
			),
			aFinding(
				issue = "MissingRequiredActionPermissions",
				message = "Step[some/action@v2] in Job[test] requires `issues: write` for `some/action` to close issues.",
				location = file("-", 3),
			),
		)
	}

	@Test fun `an empty job declaration overrides workflow permissions`() {
		val file = workflow(
			"""
				on: push
				permissions: write-all
				jobs:
				  test:
				    runs-on: test
				    permissions: {}
				    steps:
				      - uses: actions/checkout@v4
				        with:
				          token: ${'$'}{{ github.token }}
			""".trimIndent(),
		)

		val results = check<RequiredPermissionsRule>(file)

		results shouldHave singleFinding(
			issue = "MissingRequiredActionPermissions",
			message = "Step[actions/checkout@v4] in Job[test] requires `contents: read` for `actions/checkout` " +
					"to read the repository contents.",
			location = file("-", 3),
		)
	}

	@Test fun `only the upload requires write access when the workflow grants read-all`() {
		val file = workflow(
			"""
				on: [push, pull_request]
				permissions: read-all
				jobs:
				  test:
				    runs-on: test
				    steps:
				      - uses: actions/checkout@v7
				      - uses: github/codeql-action/upload-sarif@v4
			""".trimIndent(),
		)

		val results = check<RequiredPermissionsRule>(file)

		results shouldHave singleFinding(
			issue = "MissingRequiredActionPermissions",
			message = "Step[github/codeql-action/upload-sarif@v4] in Job[test] requires `security-events: write` " +
					"for `github/codeql-action/upload-sarif` to upload SARIF results to code scanning.",
			location = file("-", 4),
		)
	}

	@Test fun `does not assume repository defaults or permissions for unknown actions`() {
		val file = workflow(
			"""
				on: push
				jobs:
				  defaults:
				    runs-on: test
				    steps:
				      - uses: actions/checkout@v7
				      - uses: github/codeql-action/upload-sarif@v4
				  unknown:
				    runs-on: test
				    permissions: {}
				    steps:
				      - uses: someone/checkout@v7
				      - uses: github/codeql-action/analyze@v4
			""".trimIndent(),
		)

		check<RequiredPermissionsRule>(file) shouldHave noFindings()
	}

	@Test fun `alternative checkout credentials and pull request uploads need no extra grants`() {
		val file = workflow(
			"""
				on:
				  pull_request:
				    branches: [main]
				jobs:
				  test:
				    runs-on: test
				    permissions: {}
				    steps:
				      - uses: actions/checkout@v7
				        with:
				          token: ${'$'}{{ secrets.PAT }}
				      - uses: actions/checkout@v7
				        with:
				          ssh-key: ${'$'}{{ secrets.SSH_KEY }}
				      - uses: github/codeql-action/upload-sarif@v4
			""".trimIndent(),
		)

		check<RequiredPermissionsRule>(file) shouldHave noFindings()
	}

	@Test fun `the two actions have sufficient permissions`() {
		val file = workflow(
			"""
				on: push
				jobs:
				  test:
				    runs-on: test
				    permissions:
				      contents: write
				      security-events: write
				    steps:
				      - uses: actions/checkout@v7
				      - uses: github/codeql-action/upload-sarif@v4
			""".trimIndent(),
		)

		check<RequiredPermissionsRule>(file) shouldHave noFindings()
	}
}
