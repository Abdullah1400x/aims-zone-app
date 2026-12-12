package com.aim.games.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aim.games.GameActivity
import com.aim.games.data.Game
import com.aim.games.data.GameCatalog
import com.aim.games.data.Prefs

private val navLabels = listOf("Home", "Games", "Arena", "Profile")
private val navA11y = listOf("Home tab", "Games library tab", "Multiplayer arena tab", "Profile and about tab")

@Composable
fun AppRoot(onCheckUpdates: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var games by remember { mutableStateOf(GameCatalog.load(prefs)) }
    var recents by remember { mutableStateOf(prefs.recents) }
    var name by remember { mutableStateOf(prefs.playerName) }
    val online = rememberOnline()
    var tab by rememberSaveable { mutableStateOf(0) }
    var libraryCategory by rememberSaveable { mutableStateOf("All") }
    var lastBack by remember { mutableLongStateOf(0L) }
    val saveableStateHolder = rememberSaveableStateHolder()

    LaunchedEffect(online) {
        if (online) GameCatalog.refresh(prefs)?.let { games = it }
    }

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

    val launchGame: (Game, String?) -> Unit = { g, roomCode ->
        if (!online) {
            Toast.makeText(ctx, "No internet connection", Toast.LENGTH_SHORT).show()
        } else {
            prefs.addRecent(g.id)
            recents = prefs.recents
            ctx.startActivity(GameActivity.intent(ctx, g, prefs.playerName, roomCode))
        }
    }

    val play: (Game) -> Unit = { g -> launchGame(g, null) }

    val versionName = remember {
        try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    val recentGames = remember(games, recents) {
        recents.mapNotNull { id -> games.firstOrNull { it.id == id } }
    }

    Scaffold(
        containerColor = Brand.Bg,
        contentColor = Brand.TextPrimary,
        bottomBar = {
            LiquidGlassNavBar(
                selectedIndex = tab,
                onSelect = { tab = it }
            )
        }
    ) { inner ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = inner.calculateTopPadding(), bottom = inner.calculateBottomPadding())
        ) {
            Crossfade(
                targetState = tab,
                animationSpec = tween(durationMillis = 160),
                label = "tabCrossfade"
            ) { activeTab ->
                saveableStateHolder.SaveableStateProvider(activeTab) {
                    when (activeTab) {
                        0 -> HomeScreen(
                            games = games,
                            recentIds = recents,
                            playerName = name,
                            online = online,
                            onPlay = play,
                            onOpenSolo = {
                                libraryCategory = "Solo"
                                tab = 1
                            },
                            onOpenMultiplayer = { tab = 2 },
                            onOpenProfile = { tab = 3 }
                        )
                        1 -> LibraryScreen(
                            games = games,
                            online = online,
                            selectedCategory = libraryCategory,
                            onCategoryChange = { libraryCategory = it },
                            onPlay = play
                        )
                        2 -> MultiplayerScreen(
                            games = games,
                            online = online,
                            onPlay = play,
                            onJoinRoom = launchGame,
                            playerName = name,
                            onOpenProfile = { tab = 3 }
                        )
                        else -> ProfileScreen(
                            playerName = name,
                            versionName = versionName,
                            onNameChange = { name = it; prefs.playerName = it },
                            onClearRecents = { prefs.clearRecents(); recents = prefs.recents },
                            onCheckUpdates = onCheckUpdates,
                            recentGames = recentGames,
                            onPlay = play
                        )
                    }
                }
            }
        }
    }
}

/**
 * AIMS ZONE Original Liquid Glass floating capsule bottom bar:
 * lightweight translucent navy gradient + specular highlight rim + smooth sliding active pill.
 * Optimized without RenderEffect blur so Helio G91-Ultra keeps 60fps scrolling.
 */
@Composable
private fun LiquidGlassNavBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            shadowElevation = 14.dp,
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color(0x47FFFFFF),
                        Color(0x1E38BDF8),
                        Color(0x16FFFFFF)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB182544),
                                Color(0xF00D1528)
                            )
                        )
                    )
                    .padding(5.dp)
            ) {
                val tabWidth = maxWidth / navLabels.size
                val pillOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "glassPillOffset"
                )

                // Specular top sheen line inside capsule
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0x40FFFFFF),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Smooth sliding glass capsule under active tab
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(2.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0x3D3B82F6),
                                    Color(0x387C3AED)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x5238BDF8),
                                    Color(0x1A8B5CF6)
                                )
                            ),
                            RoundedCornerShape(24.dp)
                        )
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    navLabels.forEachIndexed { index, label ->
                        val selected = selectedIndex == index
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.08f else 0.96f,
                            animationSpec = tween(180),
                            label = "navIconScale"
                        )
                        val tint by animateColorAsState(
                            targetValue = if (selected) Brand.AccentSky else Brand.TextMuted,
                            animationSpec = tween(180),
                            label = "navTint"
                        )
                        val textCol by animateColorAsState(
                            targetValue = if (selected) Brand.TextPrimary else Brand.TextMuted,
                            animationSpec = tween(180),
                            label = "navLabelColor"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onSelect(index) }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AimsNavIcon(
                                tabIndex = index,
                                selected = selected,
                                tint = tint,
                                contentDescriptionText = navA11y[index],
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(iconScale)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = label,
                                fontFamily = AimsBodyFont,
                                fontSize = if (selected) 11.sp else 10.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = textCol,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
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
