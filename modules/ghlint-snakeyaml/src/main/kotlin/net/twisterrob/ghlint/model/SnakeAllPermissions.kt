package net.twisterrob.ghlint.model

import org.snakeyaml.engine.v2.nodes.ScalarNode

internal class SnakeAllPermissions(
	override val factory: SnakeComponentFactory,
	override val node: ScalarNode,
) : Permissions, HasSnakeNode<ScalarNode>, SnakeElement {

	override val target: ScalarNode = node

	private val access = when (node.value) {
		"read-all" -> Access.READ
		"write-all" -> Access.WRITE
		else -> error("Unknown permissions: ${node.value}")
	}

	override val actions: Access = access
	override val attestations: Access = access
	override val checks: Access = access
	override val contents: Access = access
	override val deployments: Access = access
	override val discussions: Access = access
	override val idToken: Access = if (access == Access.WRITE) Access.WRITE else Access.NONE
	override val issues: Access = access
	override val packages: Access = access
	override val pages: Access = access
	override val pullRequests: Access = access
	override val repositoryProjects: Access = access
	override val securityEvents: Access = access
	override val statuses: Access = access

	override val map: Map<String, String>
		get() = Permission.entries.associate { it.value to this[it].value }
}
