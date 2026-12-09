package com.aim.games.data

import android.content.Context

/** Small local storage: player name, recently played games, cached game catalog. */
class Prefs(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("aims_zone", Context.MODE_PRIVATE)

    var playerName: String
        get() = sp.getString("player_name", "") ?: ""
        set(value) = sp.edit().putString("player_name", value.take(20)).apply()

    var catalogJson: String?
        get() = sp.getString("catalog_json", null)
        set(value) = sp.edit().putString("catalog_json", value).apply()

    val recents: List<String>
        get() = (sp.getString("recents", "") ?: "").split(",").filter { it.isNotBlank() }

    fun addRecent(id: String) {
        val list = (listOf(id) + recents.filter { it != id }).take(8)
        sp.edit().putString("recents", list.joinToString(",")).apply()
    }

    fun clearRecents() {
        sp.edit().remove("recents").apply()
    }
}
