package net.twisterrob.ghlint.rules.permissions

import io.kotest.matchers.shouldBe
import net.twisterrob.ghlint.model.Access
import net.twisterrob.ghlint.model.Job
import net.twisterrob.ghlint.model.Permission
import net.twisterrob.ghlint.model.Scope
import net.twisterrob.ghlint.model.Workflow
import net.twisterrob.ghlint.model.WorkflowStep
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

class ActionPermissionsTest {

	@Test fun `checkout requires contents read for default or explicit GitHub token`() {
		val expected = setOf(RequiredScope(Scope(Permission.CONTENTS, Access.READ), "read the repository contents"))

		checkoutPermissions(step()) shouldBe expected
		checkoutPermissions(step(mapOf("token" to "\${{ secrets.GITHUB_TOKEN }}"))) shouldBe expected
		checkoutPermissions(step(mapOf("fetch-depth" to "0"))) shouldBe expected
	}

	@Test fun `checkout can authenticate with another token or SSH key`() {
		checkoutPermissions(step(mapOf("token" to "\${{ secrets.PAT }}"))) shouldBe emptySet()
		checkoutPermissions(step(mapOf("ssh-key" to "\${{ secrets.SSH_KEY }}"))) shouldBe emptySet()
	}

	@Test fun `SARIF uploads require security events write for the built-in token`() {
		val expected = setOf(
			RequiredScope(Scope(Permission.SECURITY_EVENTS, Access.WRITE), "upload SARIF results to code scanning"),
		)

		uploadSarifPermissions(step()) shouldBe expected
		uploadSarifPermissions(step(mapOf("token" to "\${{ github.token }}"))) shouldBe expected
		uploadSarifPermissions(step(mapOf("token" to "\${{ inputs.token }}"))) shouldBe emptySet()
	}

	@Test fun `only pull_request uploads are exempt`() {
		uploadSarifPermissions(step(events = setOf("pull_request"))) shouldBe emptySet()
		uploadSarifPermissions(step(events = setOf("pull_request_target"))) shouldBe uploadSarifPermissions(step())
	}

	private fun step(
		inputs: Map<String, String>? = null,
		events: Set<String> = setOf("push"),
	): WorkflowStep.Uses {
		val workflow: Workflow = mock()
		val job: Job.NormalJob = mock()
		val step: WorkflowStep.Uses = mock()
		whenever(workflow.events).thenReturn(events)
		whenever(job.parent).thenReturn(workflow)
		whenever(step.parent).thenReturn(job)
		whenever(step.with).thenReturn(inputs)
		return step
	}
}
