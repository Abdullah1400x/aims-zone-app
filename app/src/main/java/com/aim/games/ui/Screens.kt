@file:OptIn(ExperimentalMaterial3Api::class)

package com.aim.games.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aim.games.R
import com.aim.games.data.AboutConfig
import com.aim.games.data.Game

// ------------------------------------------------------------------ HOME

@Composable
fun HomeScreen(
    games: List<Game>,
    recentIds: List<String>,
    playerName: String,
    online: Boolean,
    onPlay: (Game) -> Unit,
    onOpenSolo: () -> Unit = {},
    onOpenMultiplayer: () -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    val featured = games.filter { it.featured }.ifEmpty { games.take(3) }
    val recents = recentIds.mapNotNull { id -> games.firstOrNull { it.id == id } }
    val multiplayer = games.filter { it.supportsOnline }
    val soloCount = games.count { it.supportsSolo }
    val newest = games.sortedByDescending { it.added }.take(4)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            HomeHeader(
                playerName = playerName,
                online = online,
                onAvatarClick = onOpenProfile
            )
        }

        if (!online) {
            item { OfflineBanner(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) }
        }

        if (featured.isNotEmpty()) {
            item { SectionTitle("Featured") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featured, key = { it.id }) { g ->
                        val cardModifier = if (featured.size == 1) {
                            Modifier.fillParentMaxWidth()
                        } else {
                            Modifier.fillParentMaxWidth(0.86f).widthIn(max = 320.dp)
                        }
                        FeaturedCard(g, cardModifier.height(188.dp)) { onPlay(g) }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeEntryCard(
                    title = "Play Online",
                    subtitle = "${multiplayer.size} multiplayer",
                    accent = Brand.AccentBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMultiplayer
                )
                ModeEntryCard(
                    title = "Solo Arcade",
                    subtitle = "$soloCount solo games",
                    accent = Brand.AccentVioletLight,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSolo
                )
            }
        }

        if (recents.isNotEmpty()) {
            item { SectionTitle("Recently played") }
            item { TileRow(recents, onPlay) }
        }

        if (multiplayer.isNotEmpty()) {
            item { Spacer(Modifier.height(6.dp)) }
            item { SectionTitle("Play with friends") }
            item { TileRow(multiplayer, onPlay) }
        }

        if (newest.isNotEmpty()) {
            item { Spacer(Modifier.height(6.dp)) }
            item { SectionTitle("Recently added") }
            items(newest, key = { "new_" + it.id }) { g ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                    GameRow(g) { onPlay(g) }
                }
            }
        }

        if (games.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Brand.Surface,
                    border = BorderStroke(1.dp, Brand.BorderSubtle),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "No games are currently available.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Brand.TextMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(playerName: String, online: Boolean, onAvatarClick: () -> Unit) {
    val trimmed = playerName.trim()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (trimmed.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Brand.AccentBlue, Brand.AccentViolet)))
                    .border(1.dp, Brand.Border, CircleShape)
                    .clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = trimmed.first().uppercaseChar().toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        } else {
            Image(
                painter = painterResource(R.drawable.ic_launcher),
                contentDescription = "AIM's Zone",
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(12.dp))
                    .clickable(onClick = onAvatarClick)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = if (trimmed.isEmpty()) "AIM's Zone" else "Hi, $trimmed",
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Brand.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Play. Compete. Repeat.",
                fontSize = 12.sp,
                color = Brand.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        StatusBadge(online = online)
    }
}

@Composable
private fun ModeEntryCard(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Brand.Surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Brand.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = Brand.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TileRow(games: List<Game>, onPlay: (Game) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(games, key = { it.id }) { g -> GameTile(g) { onPlay(g) } }
    }
}

// --------------------------------------------------------------- LIBRARY

@Composable
fun LibraryScreen(
    games: List<Game>,
    online: Boolean,
    selectedCategory: String = "All",
    onCategoryChange: ((String) -> Unit)? = null,
    onPlay: (Game) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var localCategory by rememberSaveable { mutableStateOf(selectedCategory) }
    var gridMode by rememberSaveable { mutableStateOf(false) }

    val currentCategory = if (onCategoryChange != null) selectedCategory else localCategory
    val setCategory: (String) -> Unit = { next ->
        localCategory = next
        onCategoryChange?.invoke(next)
    }

    val hasSolo = games.any { it.supportsSolo }
    val categories = buildList {
        add("All")
        add("Multiplayer")
        if (hasSolo) add("Solo")
        addAll(games.map { it.category }.distinct().sorted())
    }
    val activeCategory = if (currentCategory in categories) currentCategory else "All"

    val shown = games.filter { g ->
        val matchesCat = when (activeCategory) {
            "All" -> true
            "Multiplayer" -> g.supportsOnline
            "Solo" -> g.supportsSolo
            else -> g.category == activeCategory
        }
        val q = query.trim()
        val matchesQuery = q.isBlank() ||
            g.title.contains(q, ignoreCase = true) ||
            g.category.contains(q, ignoreCase = true) ||
            g.tagline.contains(q, ignoreCase = true)
        matchesCat && matchesQuery
    }

    val subtitle = if (query.isBlank() && activeCategory == "All") {
        "${games.size} games"
    } else {
        "${shown.size} of ${games.size} games"
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                ScreenTitle("Game Library", subtitle)
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Brand.Surface,
                border = BorderStroke(1.dp, Brand.BorderSubtle)
            ) {
                Row(Modifier.padding(3.dp)) {
                    ViewModeTab("List", selected = !gridMode) { gridMode = false }
                    ViewModeTab("Grid", selected = gridMode) { gridMode = true }
                }
            }
        }

        AimsSearchBar(
            query = query,
            onQueryChange = { query = it },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories, key = { it }) { c ->
                CategoryChip(
                    label = c,
                    selected = activeCategory == c,
                    onClick = { setCategory(c) }
                )
            }
        }

        if (!online) {
            OfflineBanner(Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
        }

        if (shown.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Brand.Surface,
                    border = BorderStroke(1.dp, Brand.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brand.SurfaceHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = Brand.AccentSky
                            )
                        }
                        Text(
                            text = "No matching games",
                            style = MaterialTheme.typography.titleMedium,
                            color = Brand.TextPrimary
                        )
                        Text(
                            text = "Try a different search term or clear your category filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Brand.TextMuted,
                            textAlign = TextAlign.Center
                        )
                        if (query.isNotEmpty() || activeCategory != "All") {
                            Spacer(Modifier.height(2.dp))
                            Button(
                                onClick = {
                                    query = ""
                                    setCategory("All")
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Brand.AccentBlue,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Reset filters", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else if (gridMode) {
            val rows = shown.chunked(2)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GameTile(
                            game = pair[0],
                            modifier = Modifier.weight(1f),
                            onClick = { onPlay(pair[0]) }
                        )
                        if (pair.size > 1) {
                            GameTile(
                                game = pair[1],
                                modifier = Modifier.weight(1f),
                                onClick = { onPlay(pair[1]) }
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shown, key = { it.id }) { g ->
                    GameRow(g) { onPlay(g) }
                }
            }
        }
    }
}

@Composable
private fun ViewModeTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) Brand.AccentBlue else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else Brand.TextMuted
        )
    }
}

// ----------------------------------------------------------- MULTIPLAYER

@Composable
fun MultiplayerScreen(
    games: List<Game>,
    online: Boolean,
    onPlay: (Game) -> Unit,
    onJoinRoom: (Game, String?) -> Unit = { g, _ -> onPlay(g) },
    playerName: String = "",
    onOpenProfile: (() -> Unit)? = null
) {
    val list = games.filter { it.supportsOnline }
    val roomGames = list
    var selectedGameId by rememberSaveable { mutableStateOf(roomGames.firstOrNull()?.id ?: "") }
    var roomCode by rememberSaveable { mutableStateOf("") }
    val selectedGame = roomGames.firstOrNull { it.id == selectedGameId } ?: roomGames.firstOrNull()
    val validCode = roomCode.trim().uppercase()
    val isCodeReady = validCode.matches(Regex("^[A-Z0-9]{6}$"))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    ScreenTitle("Multiplayer Arena", "${list.size} live room games")
                }
                StatusBadge(online = online)
            }
        }

        if (!online) {
            item { OfflineBanner(Modifier.padding(horizontal = 20.dp)) }
        }

        if (selectedGame != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Brand.Surface,
                    border = BorderStroke(1.dp, Brand.BorderSubtle),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "QUICK ROOM ENTRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = Brand.AccentSky
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(roomGames, key = { "pick_" + it.id }) { g ->
                                CategoryChip(
                                    label = "${g.emoji} ${g.title}",
                                    selected = selectedGame.id == g.id,
                                    onClick = { selectedGameId = g.id }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = roomCode,
                                onValueChange = { input ->
                                    roomCode = input.uppercase().filter { it.isLetterOrDigit() }.take(6)
                                },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        "6-CHAR CODE",
                                        color = Brand.TextSubtle,
                                        fontSize = 13.sp
                                    )
                                },
                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AimsMonoFont,
                                    letterSpacing = 2.sp,
                                    color = Brand.TextPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Brand.SurfaceHigh,
                                    unfocusedContainerColor = Brand.SurfaceHigh,
                                    focusedBorderColor = Brand.AccentBlue,
                                    unfocusedBorderColor = Brand.BorderSubtle,
                                    focusedTextColor = Brand.TextPrimary,
                                    unfocusedTextColor = Brand.TextPrimary,
                                    cursorColor = Brand.AccentSky
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onJoinRoom(selectedGame, validCode) },
                                enabled = online && isCodeReady,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Brand.AccentBlue,
                                    contentColor = Color.White,
                                    disabledContainerColor = Brand.SurfaceHigh,
                                    disabledContentColor = Brand.TextSubtle
                                ),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Join", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { onPlay(selectedGame) },
                            enabled = online,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Brand.AccentViolet,
                                contentColor = Color.White,
                                disabledContainerColor = Brand.SurfaceHigh,
                                disabledContentColor = Brand.TextSubtle
                            ),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text(
                                text = "Open ${selectedGame.title} Lobby",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (playerName.isBlank() && onOpenProfile != null) {
                            OutlinedButton(
                                onClick = onOpenProfile,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Brand.Border),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.AccentSky),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Set your nickname in Profile", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        item { SectionTitle("All multiplayer games") }

        if (list.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Brand.Surface,
                    border = BorderStroke(1.dp, Brand.BorderSubtle),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "No multiplayer games available right now.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Brand.TextMuted,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(list, key = { it.id }) { g ->
                FeaturedCard(
                    game = g,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(176.dp)
                ) { onPlay(g) }
            }
        }
    }
}

// --------------------------------------------------------------- PROFILE

@Suppress("UNUSED_PARAMETER")
@Composable
fun ProfileScreen(
    playerName: String,
    versionName: String,
    onNameChange: (String) -> Unit,
    onClearRecents: () -> Unit = {},
    onCheckUpdates: () -> Unit,
    recentGames: List<Game> = emptyList(),
    onPlay: (Game) -> Unit = {}
) {
    val context = LocalContext.current
    val trimmedName = playerName.trim()
    var lastShareTapMs by remember { mutableLongStateOf(0L) }
    var lastCopyTapMs by remember { mutableLongStateOf(0L) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenTitle("Profile & Settings", "Customize your lobby identity") }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Brand.Surface,
                border = BorderStroke(1.dp, Brand.BorderSubtle),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Brand.AccentBlue, Brand.AccentViolet)))
                            .border(1.dp, Brand.Border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val initial = trimmedName.firstOrNull()?.uppercaseChar()
                        if (initial != null) {
                            Text(
                                text = initial.toString(),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = trimmedName.ifBlank { "Player" },
                        style = MaterialTheme.typography.titleLarge,
                        color = Brand.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "AIM's ZONE Player · Lobby Identity",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Brand.TextMuted
                    )

                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { onNameChange(it.take(20)) },
                        singleLine = true,
                        label = { Text("Your player name") },
                        placeholder = { Text("Enter nickname", color = Brand.TextSubtle) },
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Used automatically in game lobbies",
                                    color = Brand.TextMuted,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    text = "${playerName.length}/20",
                                    color = Brand.TextSubtle,
                                    maxLines = 1
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Brand.SurfaceHigh,
                            unfocusedContainerColor = Brand.SurfaceHigh,
                            focusedBorderColor = Brand.AccentBlue,
                            unfocusedBorderColor = Brand.BorderSubtle,
                            focusedTextColor = Brand.TextPrimary,
                            unfocusedTextColor = Brand.TextPrimary,
                            focusedLabelColor = Brand.AccentSky,
                            unfocusedLabelColor = Brand.TextMuted,
                            cursorColor = Brand.AccentSky
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            val inviteUrl = "https://aimszone.web.app/"
            InviteFriendsCard(
                websiteUrl = inviteUrl,
                onOpenWebsite = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(inviteUrl)))
                    } catch (_: Exception) {
                        Toast.makeText(context, inviteUrl, Toast.LENGTH_SHORT).show()
                    }
                },
                onInvite = {
                    val now = System.currentTimeMillis()
                    if (now - lastShareTapMs < 650L) return@InviteFriendsCard
                    lastShareTapMs = now
                    val shareText = "Join me on AIM's ZONE! Play fun games, challenge friends, and enjoy multiplayer gaming together.\n\n$inviteUrl"
                    try {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Join me on AIM's ZONE!")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(send, "Invite friends to AIM's ZONE"))
                    } catch (_: Exception) {
                        Toast.makeText(context, "Unable to open share menu", Toast.LENGTH_SHORT).show()
                    }
                },
                onCopyLink = {
                    val now = System.currentTimeMillis()
                    if (now - lastCopyTapMs < 650L) return@InviteFriendsCard
                    lastCopyTapMs = now
                    try {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("AIM's ZONE Official Link", inviteUrl))
                        Toast.makeText(context, "Link copied: $inviteUrl", Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(context, "Could not copy link", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Brand.Surface,
                border = BorderStroke(1.dp, Brand.BorderSubtle),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "APP & UPDATES",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brand.AccentSky
                    )

                    Button(
                        onClick = onCheckUpdates,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Brand.AccentBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Check for updates", fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brand.SurfaceHigh)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = Brand.AccentSky,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "AIM's Zone",
                            style = MaterialTheme.typography.titleMedium,
                            color = Brand.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = AboutConfig.appVersionOverride
                                ?: if (versionName.isBlank()) "Installed" else "v$versionName",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AimsMonoFont),
                            color = Brand.TextMuted
                        )
                    }
                }
            }
        }

        // About AIMS ZONE & Founder / Developer Card (driven by AboutConfig.kt)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Brand.Surface,
                border = BorderStroke(1.dp, Brand.BorderSubtle),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = AboutConfig.aboutTitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Brand.AccentSky
                    )
                    Text(
                        text = AboutConfig.aboutDescriptionPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Brand.TextPrimary,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = AboutConfig.aboutDescriptionSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Brand.TextMuted,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = AboutConfig.aboutTagline,
                        style = MaterialTheme.typography.titleMedium,
                        color = Brand.AccentVioletLight
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brand.SurfaceHigh)
                            .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(AboutConfig.developerAvatarRes),
                            contentDescription = AboutConfig.developerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Brand.AccentBlue, CircleShape)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = AboutConfig.developerName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Brand.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = AboutConfig.developerRole,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Brand.AccentSky,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AboutConfig.officialWebsiteUrl))
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, AboutConfig.officialWebsiteUrl, Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Brand.AccentBlue.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.AccentSky),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text(
                            text = "🌐  Official Website · ${AboutConfig.officialWebsiteDisplay}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = AboutConfig.creditsText,
                            fontSize = 11.5.sp,
                            color = Brand.TextMuted,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = AboutConfig.copyrightText,
                            fontSize = 11.sp,
                            color = Brand.TextSubtle,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InviteFriendsCard(
    websiteUrl: String,
    onOpenWebsite: () -> Unit,
    onInvite: () -> Unit,
    onCopyLink: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    Color(0x38FFFFFF),
                    Color(0x2838BDF8),
                    Color(0x1E8B5CF6)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF17223D),
                            Brand.Surface
                        )
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Brand.AccentBlue.copy(alpha = 0.22f),
                                    Brand.AccentViolet.copy(alpha = 0.24f)
                                )
                            )
                        )
                        .border(1.dp, Brand.AccentBlue.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AimsInviteArt(modifier = Modifier.size(34.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SHARE THE ARENA",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brand.AccentSky
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Invite Friends",
                        style = MaterialTheme.typography.titleLarge,
                        color = Brand.TextPrimary
                    )
                }
            }

            Text(
                text = "Great games are even better with friends. Invite your friends to join AIM's ZONE and play together.",
                style = MaterialTheme.typography.bodyMedium,
                color = Brand.TextMuted,
                lineHeight = 20.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brand.Bg.copy(alpha = 0.72f))
                    .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenWebsite)
                    .semantics { contentDescription = "Open official website $websiteUrl" }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = websiteUrl,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AimsMonoFont),
                    color = Brand.AccentSky,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = "OPEN ↗",
                    style = MaterialTheme.typography.labelSmall,
                    color = Brand.AccentVioletLight
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onInvite,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Brand.AccentBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(48.dp)
                        .semantics { contentDescription = "Invite Friends" }
                ) {
                    AimsShareIcon(modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Invite Friends",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onCopyLink,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Brand.Border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Brand.SurfaceHigh,
                        contentColor = Brand.TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(48.dp)
                        .semantics { contentDescription = "Copy Link" }
                ) {
                    AimsCopyIcon(modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Copy Link",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
