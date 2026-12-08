package dev.hy300.revival.launcher

data class AppEntry(
    val packageName: String,
    val label: String,
)

internal fun sortAppEntries(entries: Collection<AppEntry>): List<AppEntry> =
    entries.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })

internal fun restoredSelectionIndex(
    entries: List<AppEntry>,
    previousPackage: String?,
    previousPosition: Int,
): Int {
    if (entries.isEmpty()) return -1
    val packagePosition = entries.indexOfFirst { it.packageName == previousPackage }
    if (packagePosition >= 0) return packagePosition
    return previousPosition.coerceIn(0, entries.lastIndex)
}
