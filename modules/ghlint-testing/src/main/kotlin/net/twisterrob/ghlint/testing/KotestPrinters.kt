package net.twisterrob.ghlint.testing

import io.kotest.assertions.print.Printers
import net.twisterrob.ghlint.results.Finding
import net.twisterrob.ghlint.results.Location
import net.twisterrob.ghlint.rule.Issue
import org.junit.platform.launcher.LauncherSession
import org.junit.platform.launcher.LauncherSessionListener

/**
 * Registers custom Kotest printers before JUnit starts parallel test execution.
 *
 * Kotest's printer registry is backed by a plain [LinkedHashMap], so adding to it while
 * other tests copy it via `Printers.all()` (which string matchers do on every assertion)
 * can throw [java.util.ConcurrentModificationException].
 * Registering once when the launcher session opens keeps the registry read-only during tests.
 */
public class KotestPrintersLauncherSessionListener : LauncherSessionListener {
	override fun launcherSessionOpened(session: LauncherSession) {
		KotestPrinters.register()
	}
}

internal object KotestPrinters {
	@Volatile
	private var registered: Boolean = false

	fun register() {
		synchronized(this) {
			if (registered) {
				return
			}
			Printers.safeAdd(Finding::testString)
			Printers.safeAdd(Issue::testString)
			Printers.safeAdd(Location::testString)
			registered = true
		}
	}
}
