package dev.hy300.revival.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class AppEntryTest {
    @Test fun sortsLabelsIgnoringCase() {
        val sorted = sortAppEntries(listOf(AppEntry("z", "youtube"), AppEntry("a", "Arquivos")))
        assertEquals(listOf("Arquivos", "youtube"), sorted.map { it.label })
    }
}
