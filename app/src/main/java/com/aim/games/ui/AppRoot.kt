package com.aim.games.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.aim.games.GameActivity
import com.aim.games.data.Game
import com.aim.games.data.GameCatalog
import com.aim.games.data.Prefs

private data class NavItem(val label: String, val icon: ImageVector)

private val navItems = listOf(
    NavItem("Home", Icons.Filled.Home),
    NavItem("Games", Icons.Filled.PlayArrow),
    NavItem("Multiplayer", Icons.Filled.Face),
    NavItem("Profile", Icons.Filled.Person)
)

@Composable
fun AppRoot(onCheckUpdates: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var games by remember { mutableStateOf(GameCatalog.load(prefs)) }
    var recents by remember { mutableStateOf(prefs.recents) }
    var name by remember { mutableStateOf(prefs.playerName) }
    val online = rememberOnline()
    var tab by rememberSaveable { mutableStateOf(0) }
    var lastBack by remember { mutableLongStateOf(0L) }

    // Pick up new games from games.json whenever we are online.
    LaunchedEffect(online) {
        if (online) GameCatalog.refresh(prefs)?.let { games = it }
    }

    // Back: any tab -> Home; on Home press twice to exit.
    BackHandler {
        if (tab != 0) {
            tab = 0
        } else {
            val now = System.currentTimeMillis()
            if (now - lastBack < 2000) {
                ctx.findActivity()?.finish()
            } else {
                lastBack = now
                Toast.makeText(ctx, "Press back again to exit AIM's Zone", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val play: (Game) -> Unit = { g ->
        if (!online) {
            Toast.makeText(ctx, "No internet connection", Toast.LENGTH_SHORT).show()
        } else {
            prefs.addRecent(g.id)
            recents = prefs.recents
            ctx.startActivity(GameActivity.intent(ctx, g, prefs.playerName))
        }
    }

    val versionName = remember {
        try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    Scaffold(
        containerColor = Brand.Bg,
        contentColor = Brand.TextPrimary,
        bottomBar = {
            NavigationBar(containerColor = Brand.Surface) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Brand.Bg,
                            selectedTextColor = Brand.Gold,
                            indicatorColor = Brand.Gold,
                            unselectedIconColor = Brand.TextMuted,
                            unselectedTextColor = Brand.TextMuted
                        )
                    )
                }
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner).fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen(games, recents, name, online, play)
                1 -> LibraryScreen(games, online, play)
                2 -> MultiplayerScreen(games, online, play)
                else -> ProfileScreen(
                    playerName = name,
                    versionName = versionName,
                    onNameChange = { name = it; prefs.playerName = it },
                    onClearRecents = { prefs.clearRecents(); recents = prefs.recents },
                    onCheckUpdates = onCheckUpdates
                )
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

@Composable
private fun rememberOnline(): Boolean {
    val ctx = LocalContext.current
    val cm = remember { ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager }
    fun check(): Boolean {
        val n = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(n) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    var online by remember { mutableStateOf(check()) }
    DisposableEffect(cm) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { online = true }
            override fun onLost(network: Network) { online = check() }
        }
        cm.registerDefaultNetworkCallback(callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }
    return online
}
