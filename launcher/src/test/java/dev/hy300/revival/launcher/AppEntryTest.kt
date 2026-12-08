package dev.hy300.revival.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class AppEntryTest {
    @Test fun sortsLabelsIgnoringCase() {
        val sorted = sortAppEntries(listOf(AppEntry("z", "youtube"), AppEntry("a", "Arquivos")))
        assertEquals(listOf("Arquivos", "youtube"), sorted.map { it.label })
    }

    @Test fun selectionFollowsSamePackageAfterListChanges() {
        val entries = listOf(
            AppEntry("pkg.alpha", "Alpha"),
            AppEntry("pkg.inserted", "Inserted"),
            AppEntry("pkg.zulu", "Zulu"),
        )

        assertEquals(2, restoredSelectionIndex(entries, "pkg.zulu", 1))
    }

    @Test fun selectionFallsBackToValidNearbyPosition() {
        val entries = listOf(AppEntry("pkg.alpha", "Alpha"), AppEntry("pkg.beta", "Beta"))

        assertEquals(1, restoredSelectionIndex(entries, "pkg.removed", 8))
        assertEquals(0, restoredSelectionIndex(entries, null, 0))
        assertEquals(-1, restoredSelectionIndex(emptyList(), "pkg.removed", 1))
    }
}
