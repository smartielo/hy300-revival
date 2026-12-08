package dev.hy300.revival.launcher

import android.content.Context

class FavoriteStore(context: Context) {
    private val preferences = context.getSharedPreferences("launcher_favorites", Context.MODE_PRIVATE)

    fun packages(): Set<String> = preferences.getStringSet(KEY_PACKAGES, emptySet())?.toSet().orEmpty()

    fun toggle(packageName: String): Boolean {
        val updated = packages().toMutableSet()
        val added = if (packageName in updated) {
            updated.remove(packageName)
            false
        } else {
            updated.add(packageName)
            true
        }
        preferences.edit().putStringSet(KEY_PACKAGES, updated).apply()
        return added
    }

    private companion object { const val KEY_PACKAGES = "packages" }
}
