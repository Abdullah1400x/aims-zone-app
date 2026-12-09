package com.aim.games.data

import android.content.Context
import android.graphics.Color as AColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * One game in the library. New games are added by adding an entry to games.json on
 * Firebase Hosting (see docs/games.json) - no app update needed.
 */
data class Game(
    val id: String,
    val title: String,
    val tagline: String,
    val category: String,
    val multiplayer: Boolean,
    val minPlayers: Int,
    val maxPlayers: Int,
    val emoji: String,
    val colorStart: Int,
    val colorEnd: Int,
    /** Absolute URL, or a path relative to the portal (e.g. "/Game/games/ludo/"). */
    val url: String,
    /** Only for the legacy single-page portal: which tab to open ("ludo" / "ttt"). */
    val tab: String?,
    /** "portrait", "landscape" or "auto". */
    val orientation: String,
    val featured: Boolean,
    /** yyyy-MM-dd, used for "Recently added". */
    val added: String
) {
    val playersLabel: String
        get() = if (minPlayers == maxPlayers) "$minPlayers player${if (maxPlayers > 1) "s" else ""}"
        else "$minPlayers\u2013$maxPlayers players"
}

object GameCatalog {
    const val BASE = "https://aimszone.web.app"
    private const val CATALOG_URL = "$BASE/Game/games.json"

    /** Built-in list: the app always works, even offline or before games.json exists. */
    val builtIn: List<Game> = listOf(
        Game(
            id = "ludo",
            title = "Traditional Ludo",
            tagline = "Classic dice race with friends",
            category = "Board",
            multiplayer = true, minPlayers = 2, maxPlayers = 4,
            emoji = "\uD83C\uDFB2",
            colorStart = AColor.parseColor("#EF4444"), colorEnd = AColor.parseColor("#F59E0B"),
            url = "/Game/", tab = "ludo", orientation = "portrait",
            featured = true, added = "2026-01-01"
        ),
        Game(
            id = "tictactoe",
            title = "Neon Tic Tac Toe",
            tagline = "Online, vs computer or local",
            category = "Classic",
            multiplayer = true, minPlayers = 2, maxPlayers = 2,
            emoji = "\u26A1",
            colorStart = AColor.parseColor("#7C3AED"), colorEnd = AColor.parseColor("#06B6D4"),
            url = "/Game/", tab = "ttt", orientation = "portrait",
            featured = true, added = "2026-01-02"
        )
    )

    fun resolveUrl(game: Game): String =
        if (game.url.startsWith("http")) game.url else BASE + game.url

    fun load(prefs: Prefs): List<Game> {
        val cached = prefs.catalogJson ?: return builtIn
        return try {
            parse(cached).ifEmpty { builtIn }
        } catch (e: Exception) {
            builtIn
        }
    }

    /** Downloads games.json. Returns null if it is missing/unreachable (built-in list is used). */
    suspend fun refresh(prefs: Prefs): List<Game>? = withContext(Dispatchers.IO) {
        try {
            val conn = URL(CATALOG_URL).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.useCaches = false
            if (conn.responseCode != 200) return@withContext null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val games = parse(text)
            if (games.isEmpty()) null else {
                prefs.catalogJson = text
                games
            }
        } catch (e: Exception) {
            null
        }
    }

    fun parse(json: String): List<Game> {
        val arr = JSONObject(json).getJSONArray("games")
        val out = mutableListOf<Game>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val id = o.optString("id")
            val url = o.optString("url")
            if (id.isBlank() || url.isBlank()) continue
            val colors = o.optJSONArray("colors")
            out += Game(
                id = id,
                title = o.optString("title", id),
                tagline = o.optString("tagline", ""),
                category = o.optString("category", "Games"),
                multiplayer = o.optBoolean("multiplayer", false),
                minPlayers = o.optInt("minPlayers", 1),
                maxPlayers = o.optInt("maxPlayers", 1),
                emoji = o.optString("emoji", "\uD83C\uDFAE"),
                colorStart = parseColor(colors?.optString(0), "#334155"),
                colorEnd = parseColor(colors?.optString(1), "#0F172A"),
                url = url,
                tab = o.optString("tab").ifBlank { null },
                orientation = o.optString("orientation", "portrait"),
                featured = o.optBoolean("featured", false),
                added = o.optString("added", "")
            )
        }
        return out
    }

    private fun parseColor(s: String?, fallback: String): Int =
        try {
            AColor.parseColor(if (s.isNullOrBlank()) fallback else s)
        } catch (e: Exception) {
            AColor.parseColor(fallback)
        }
}
