@file:OptIn(ExperimentalMaterial3Api::class)

package com.aim.games.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.aim.games.R
import com.aim.games.data.Game

// ------------------------------------------------------------------ HOME

@Composable
fun HomeScreen(
    games: List<Game>,
    recentIds: List<String>,
    playerName: String,
    online: Boolean,
    onPlay: (Game) -> Unit
) {
    val featured = games.filter { it.featured }.ifEmpty { games.take(3) }
    val recents = recentIds.mapNotNull { id -> games.firstOrNull { it.id == id } }
    val multiplayer = games.filter { it.multiplayer }
    val newest = games.sortedByDescending { it.added }.take(6)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(
                Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painterResource(R.drawable.ic_launcher),
                    contentDescription = "AIM's Zone",
                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
                )
                Column {
                    Text(
                        if (playerName.isBlank()) "Welcome to AIM's Zone" else "Hi, $playerName",
                        fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Brand.TextPrimary
                    )
                    Text("Play. Compete. Repeat.", fontSize = 13.sp, color = Brand.TextMuted)
                }
            }
        }
        if (!online) item { OfflineBanner(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) }

        if (featured.isNotEmpty()) {
            item { SectionTitle("Featured") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featured, key = { it.id }) { g ->
                        FeaturedCard(g, Modifier.width(300.dp).height(180.dp)) { onPlay(g) }
                    }
                }
            }
        }
        if (recents.isNotEmpty()) {
            item { SectionTitle("Recently played") }
            item { TileRow(recents, onPlay) }
        }
        if (multiplayer.isNotEmpty()) {
            item { SectionTitle("Play with friends") }
            item { TileRow(multiplayer, onPlay) }
        }
        item { SectionTitle("Recently added") }
        items(newest, key = { "new_" + it.id }) { g ->
            Box(Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) { GameRow(g) { onPlay(g) } }
        }
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Brand.Surface,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("More games coming soon", fontWeight = FontWeight.Bold, color = Brand.Gold)
                    Text(
                        "New games are added here automatically - no update needed.",
                        fontSize = 13.sp, color = Brand.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun TileRow(games: List<Game>, onPlay: (Game) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(games, key = { it.id }) { g -> GameTile(g) { onPlay(g) } }
    }
}

// --------------------------------------------------------------- LIBRARY

@Composable
fun LibraryScreen(games: List<Game>, online: Boolean, onPlay: (Game) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    val categories = listOf("All", "Multiplayer") + games.map { it.category }.distinct().sorted()
    val shown = games.filter { g ->
        val matchesCat = when (category) {
            "All" -> true
            "Multiplayer" -> g.multiplayer
            else -> g.category == category
        }
        val matchesQuery = query.isBlank() ||
            g.title.contains(query, ignoreCase = true) ||
            g.category.contains(query, ignoreCase = true)
        matchesCat && matchesQuery
    }

    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Game Library", "${games.size} games")
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Search games") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { c ->
                FilterChip(
                    selected = category == c,
                    onClick = { category = c },
                    label = { Text(c) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Brand.Gold,
                        selectedLabelColor = Brand.Bg
                    )
                )
            }
        }
        if (!online) OfflineBanner(Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
        if (shown.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No games found", color = Brand.TextMuted)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shown, key = { it.id }) { g -> GameRow(g) { onPlay(g) } }
            }
        }
    }
}

// ----------------------------------------------------------- MULTIPLAYER

@Composable
fun MultiplayerScreen(games: List<Game>, online: Boolean, onPlay: (Game) -> Unit) {
    val list = games.filter { it.multiplayer }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenTitle("Multiplayer", "Play with friends on separate devices") }
        if (!online) item { OfflineBanner(Modifier.padding(horizontal = 20.dp)) }
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Brand.Surface,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("How it works", fontWeight = FontWeight.Bold, color = Brand.Gold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "1. Open a game and create a private room.\n" +
                            "2. Share the room code with your friends.\n" +
                            "3. They join with the code - and you play!",
                        fontSize = 13.sp, color = Brand.TextPrimary, lineHeight = 20.sp
                    )
                }
            }
        }
        items(list, key = { it.id }) { g ->
            FeaturedCard(
                g,
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(170.dp)
            ) { onPlay(g) }
        }
    }
}

// --------------------------------------------------------------- PROFILE

@Composable
fun ProfileScreen(
    playerName: String,
    versionName: String,
    onNameChange: (String) -> Unit,
    onClearRecents: () -> Unit,
    onCheckUpdates: () -> Unit
) {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { ScreenTitle("Profile & Settings") }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(84.dp).clip(CircleShape).background(Brand.Gold),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        playerName.trim().firstOrNull()?.uppercase() ?: "?",
                        fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Brand.Bg
                    )
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { onNameChange(it.take(20)) },
                    singleLine = true,
                    label = { Text("Your player name") },
                    supportingText = { Text("Used automatically in game lobbies") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onClearRecents, modifier = Modifier.fillMaxWidth()) {
                    Text("Clear recently played")
                }
                Button(
                    onClick = onCheckUpdates,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.Gold, contentColor = Brand.Bg)
                ) { Text("Check for updates", fontWeight = FontWeight.Bold) }
            }
        }
        item {
            Text(
                "AIM's Zone \u00B7 version $versionName",
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                fontSize = 12.sp, color = Brand.TextMuted,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
