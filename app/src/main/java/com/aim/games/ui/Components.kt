@file:OptIn(ExperimentalMaterial3Api::class)

package com.aim.games.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aim.games.data.Game

private fun gradient(game: Game) =
    Brush.linearGradient(listOf(Color(game.colorStart), Color(game.colorEnd)))

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Brand.TextPrimary
    )
}

@Composable
fun Pill(text: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x59000000))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

/** Big banner card used for featured / multiplayer games. Caller sets the size. */
@Composable
fun FeaturedCard(game: Game, modifier: Modifier = Modifier, onPlay: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(gradient(game))
            .clickable(onClick = onPlay)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x73000000))))
        )
        Box(Modifier.fillMaxSize().padding(20.dp)) {
            Text(game.emoji, fontSize = 72.sp, modifier = Modifier.align(Alignment.TopEnd))
            Column(Modifier.align(Alignment.BottomStart)) {
                if (game.multiplayer) {
                    Pill("ONLINE \u00B7 ${game.playersLabel}")
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    game.title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
                    color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    game.tagline, fontSize = 13.sp, color = Color(0xE6FFFFFF),
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Small tile for horizontal lists. */
@Composable
fun GameTile(game: Game, onClick: () -> Unit) {
    Column(Modifier.width(150.dp).clickable(onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(gradient(game)),
            contentAlignment = Alignment.Center
        ) {
            Text(game.emoji, fontSize = 44.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            game.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Brand.TextPrimary,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(game.category, fontSize = 12.sp, color = Brand.TextMuted)
    }
}

/** Full-width list row for the library. */
@Composable
fun GameRow(game: Game, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Brand.Surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(gradient(game)),
                contentAlignment = Alignment.Center
            ) { Text(game.emoji, fontSize = 30.sp) }
            Column(Modifier.weight(1f)) {
                Text(
                    game.title, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = Brand.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    game.tagline, fontSize = 13.sp, color = Brand.TextMuted,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    buildString {
                        append(game.category)
                        if (game.multiplayer) append(" \u00B7 Multiplayer \u00B7 ").append(game.playersLabel)
                    },
                    fontSize = 11.sp, color = Brand.Gold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Brand.Gold)
        }
    }
}

@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brand.Danger)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = Color.White)
        Text(
            "You're offline. Games need an internet connection.",
            fontSize = 13.sp, color = Color.White
        )
    }
}

@Composable
fun ScreenTitle(text: String, subtitle: String? = null) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
        Text(text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Brand.TextPrimary)
        if (subtitle != null) {
            Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
