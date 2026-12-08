package dev.hy300.revival.launcher

data class AppEntry(
    val packageName: String,
    val label: String,
)

internal fun sortAppEntries(entries: Collection<AppEntry>): List<AppEntry> =
    entries.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
