package net.twisterrob.ghlint.rules.permissions

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class IsUsingGitHubTokenKtTest {

	@Test fun `only the selected input can override the default token`() {
		val inputs = mapOf("token" to "\${{ secrets.PAT }}")

		null.isUsingGitHubToken("token") shouldBe true
		inputs.isUsingGitHubToken("other-token") shouldBe true
		inputs.isUsingGitHubToken("TOKEN") shouldBe false
	}

	@ParameterizedTest
	@ValueSource(
		strings = [
			"\${{ github.token }}",
			"\${{github.token}}",
			"  \${{   github.token}}  ",
			"\${{ secrets.GITHUB_TOKEN }}",
			"\${{secrets.github_token   }}",
			"\${{ github['token'] }}",
			"\${{ secrets[ 'GITHUB_TOKEN' ] }}",
		],
	)
	fun `recognizes explicit references to the default token`(value: String) {
		mapOf("token" to value).isUsingGitHubToken("token") shouldBe true
	}

	@ParameterizedTest
	@ValueSource(
		strings = [
			"\${{ secrets.MY_TOKEN }}",
			"\${{ inputs.token }}",
			"\${{ secrets.PAT || github.token }}",
			"\${{ secretsXGITHUB_TOKEN }}",
			"prefix\${{ github.token }}",
			"literal",
		],
	)
	fun `does not guess the permissions of other credentials`(value: String) {
		mapOf("token" to value).isUsingGitHubToken("token") shouldBe false
	}
}
