package net.twisterrob.ghlint.model

import io.kotest.matchers.shouldBe
import net.twisterrob.ghlint.testing.load
import net.twisterrob.ghlint.testing.workflow
import org.junit.jupiter.api.Test

class EffectiveScopesKtTest {

	@Test fun `empty permissions grant no access`() {
		val file = workflow(
			"""
				on: push
				permissions: {}
				jobs:
				  test:
				    uses: reusable/workflow.yml
			""".trimIndent(),
		)

		val permissions = (load(file).content as Workflow).permissions!!

		permissions.effectiveScopes shouldBe Permission.entries.map { Scope(it, Access.NONE) }.toSet()
	}

	@Test fun `write includes read only for permissions that support it`() {
		val file = workflow(
			"""
				on: push
				permissions:
				  actions: none
				  contents: read
				  id-token: write
				  security-events: write
				jobs:
				  test:
				    uses: reusable/workflow.yml
			""".trimIndent(),
		)

		val permissions = (load(file).content as Workflow).permissions!!

		val granted = setOf(
			Scope(Permission.CONTENTS, Access.READ),
			Scope(Permission.ID_TOKEN, Access.WRITE),
			Scope(Permission.SECURITY_EVENTS, Access.READ),
			Scope(Permission.SECURITY_EVENTS, Access.WRITE),
		)
		val denied = Permission.entries - granted.map { it.permission }.toSet()
		permissions.effectiveScopes shouldBe granted + denied.map { Scope(it, Access.NONE) }
	}
}
