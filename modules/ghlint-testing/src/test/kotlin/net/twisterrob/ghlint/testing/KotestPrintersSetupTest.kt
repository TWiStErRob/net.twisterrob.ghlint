package net.twisterrob.ghlint.testing

import io.kotest.assertions.print.Printers
import net.twisterrob.ghlint.results.Finding
import net.twisterrob.ghlint.results.Location
import net.twisterrob.ghlint.rule.Issue
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class KotestPrintersSetupTest {
	@Test
	fun customPrintersAreRegisteredBeforeTestsRun() {
		val registered = Printers.all().keys
		assertTrue(Finding::class in registered, "Finding printer is not registered: $registered")
		assertTrue(Issue::class in registered, "Issue printer is not registered: $registered")
		assertTrue(Location::class in registered, "Location printer is not registered: $registered")
	}
}
