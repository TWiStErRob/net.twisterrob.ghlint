package net.twisterrob.ghlint.rules.permissions

/** For actions whose token input defaults to the built-in GitHub token. */
internal fun Map<String, String>?.isUsingGitHubToken(inputName: String): Boolean {
	val token = input(inputName) ?: return true
	return GITHUB_TOKEN.matches(token.trim())
}

internal fun Map<String, String>?.input(name: String): String? =
	this?.entries?.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value

private val GITHUB_TOKEN = Regex(
	"""
		\$\{\{ \s*
		(?:
			github  \s* (?: \. \s* token        | \[ \s* 'token'        \s* ] )
		  | secrets \s* (?: \. \s* GITHUB_TOKEN | \[ \s* 'GITHUB_TOKEN' \s* ] )
		)
		\s* }}
	""".trimIndent(),
	setOf(RegexOption.IGNORE_CASE, RegexOption.COMMENTS),
)
