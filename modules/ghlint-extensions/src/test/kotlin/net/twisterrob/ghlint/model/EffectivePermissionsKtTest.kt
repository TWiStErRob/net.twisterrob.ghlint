package net.twisterrob.ghlint.model

import io.kotest.matchers.nulls.beNull
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import net.twisterrob.ghlint.testing.load
import net.twisterrob.ghlint.testing.workflow
import org.junit.jupiter.api.Test

class EffectivePermissionsKtTest {

	@Test fun `absent permissions leave repository defaults unknown`() {
		val file = workflow(
			"""
				on: push
				jobs:
				  test:
				    runs-on: test
				    steps:
				      - uses: some/action@v1
				  call:
				    uses: reusable/workflow.yml
			""".trimIndent(),
		)

		val jobs = (load(file).content as Workflow).jobs

		jobs.getValue("test").effectivePermissions should beNull()
		jobs.getValue("call").effectivePermissions should beNull()
	}

	@Test fun `jobs inherit the workflow declaration unless they replace it`() {
		val file = workflow(
			"""
				on: push
				permissions:
				  contents: read
				jobs:
				  inherit:
				    runs-on: test
				    steps:
				      - uses: some/action@v1
				  replace:
				    runs-on: test
				    permissions:
				      checks: write
				    steps:
				      - uses: some/action@v1
				  call:
				    uses: reusable/workflow.yml
				  deny:
				    uses: reusable/workflow.yml
				    permissions: {}
			""".trimIndent(),
		)

		val jobs = (load(file).content as Workflow).jobs

		jobs.getValue("inherit").effectivePermissions?.map shouldBe mapOf("contents" to "read")
		jobs.getValue("replace").effectivePermissions?.map shouldBe mapOf("checks" to "write")
		jobs.getValue("call").effectivePermissions?.map shouldBe mapOf("contents" to "read")
		jobs.getValue("deny").effectivePermissions?.map shouldBe emptyMap()
	}
}
