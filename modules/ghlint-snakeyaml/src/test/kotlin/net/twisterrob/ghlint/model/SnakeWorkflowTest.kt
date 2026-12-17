package net.twisterrob.ghlint.model

import io.kotest.matchers.maps.beEmpty
import io.kotest.matchers.maps.haveSize
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import net.twisterrob.ghlint.testing.load
import net.twisterrob.ghlint.testing.loadUnsafe
import net.twisterrob.ghlint.testing.workflow
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class SnakeWorkflowTest {

	private val File.theWorkflow: Workflow
		get() = this.content as Workflow

	@ParameterizedTest
	@ValueSource(strings = ["[push, pull_request]", "{push: {}, pull_request: {branches: [main]}}"])
	fun `event names exclude filters`(on: String) {
		val file = workflow(
			"""
				on: ${on}
				jobs:
				  test:
				    uses: reusable/workflow.yml
			""".trimIndent(),
		)

		load(file).theWorkflow.events shouldBe setOf("push", "pull_request")
	}

	@Test fun `zero jobs`() {
		val file = workflow(
			"""
				on: push
				jobs: {}
			""".trimIndent()
		)
		val workflow = loadUnsafe(file).theWorkflow

		workflow.jobs should beEmpty()
	}

	@Test fun `has jobs`() {
		val file = workflow(
			"""
				on: push
				jobs:
				  job1:
				    uses: reusable/workflow.yml
				  job2:
				    uses: reusable/workflow.yml
			""".trimIndent(),
		)
		val workflow = load(file).theWorkflow

		workflow.events shouldBe setOf("push")
		workflow.jobs should haveSize(2)
	}
}
