@file:OptIn(ExperimentalMaterial3Api::class)

package com.aim.games.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

private fun gameGradient(game: Game) =
    Brush.linearGradient(
        listOf(
            Color(game.colorStart).copy(alpha = 0.85f),
            Color(game.colorEnd).copy(alpha = 0.92f)
        )
    )

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = Brand.TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 10.dp)
    )
}

@Composable
fun ScreenTitle(text: String, subtitle: String? = null) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineLarge,
            color = Brand.TextPrimary
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Brand.TextMuted
            )
        }
    }
}

@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xB3070B14),
    contentColor: Color = Brand.TextPrimary
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatusBadge(online: Boolean, modifier: Modifier = Modifier) {
    val dotColor = if (online) Brand.Success else Brand.Warning
    val label = if (online) "Online" else "Offline"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Brand.SurfaceHigh)
            .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Brand.TextPrimary
        )
    }
}

/** Spotlight banner card with bespoke vector motif + legible scrim. */
@Composable
fun FeaturedCard(game: Game, modifier: Modifier = Modifier, onPlay: () -> Unit) {
    Surface(
        onClick = onPlay,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = Brand.Surface,
        border = BorderStroke(1.dp, Brand.Border),
        shadowElevation = 6.dp
    ) {
        Box(Modifier.fillMaxSize().background(Brand.Surface)) {
            // Subtle color wash anchored to game palette, blended into Deep Navy
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(game.colorStart).copy(alpha = 0.42f),
                                Color(game.colorEnd).copy(alpha = 0.36f)
                            )
                        )
                    )
            )
            // Game-specific custom Canvas artwork
            GameArtworkMotif(
                game = game,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.42f
            )
            // Bottom scrim for crisp white typography
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x14070B14),
                            0.42f to Color(0x52070B14),
                            1f to Color(0xEB070B14)
                        )
                    )
            )
            Box(Modifier.fillMaxSize().padding(18.dp)) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Pill(
                        text = when {
                            game.displayModes.size > 1 -> "${game.displayModes.size} MODES · ${game.playersLabel.uppercase()}"
                            game.multiplayer -> "ONLINE · ${game.playersLabel.uppercase()}"
                            else -> "SOLO · ${game.category.uppercase()}"
                        },
                        containerColor = if (game.multiplayer || game.onlineSupported) Color(0xCC1E1B4B) else Color(0xB3070B14)
                    )
                }

                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x66070B14))
                        .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(game.emoji, fontSize = 24.sp)
                }

                Row(
                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = game.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (game.displayModes.size > 1) game.displayModes.joinToString(" · ") else game.tagline,
                            fontSize = 12.5.sp,
                            color = Color(0xE0CBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brand.AccentBlue)
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Play",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/** Compact card tile with game-specific motif for carousels or grids. */
@Composable
fun GameTile(
    game: Game,
    modifier: Modifier = Modifier.width(156.dp),
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Brand.Surface,
        border = BorderStroke(1.dp, Brand.BorderSubtle),
        modifier = modifier
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(102.dp)
                    .background(Brand.SurfaceHigh)
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(game.colorStart).copy(alpha = 0.36f),
                                    Color(game.colorEnd).copy(alpha = 0.44f)
                                )
                            )
                        )
                )
                GameArtworkMotif(
                    game = game,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.38f
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x73070B14))))
                )
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x80070B14))
                        .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(game.emoji, fontSize = 22.sp)
                }
                if (game.multiplayer) {
                    Pill(
                        text = game.playersLabel.uppercase(),
                        containerColor = Color(0xCC1E1B4B),
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    )
                }
            }
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Brand.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when {
                        game.displayModes.size > 1 -> "${game.displayModes.size} Modes · Online & AI"
                        game.multiplayer -> "${game.category} · Online"
                        else -> "${game.category} · Solo"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = if (game.multiplayer || game.onlineSupported) Brand.AccentSky else Brand.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Full-width list row for library and recent game lists. */
@Composable
fun GameRow(game: Game, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Brand.Surface,
        border = BorderStroke(1.dp, Brand.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brand.SurfaceHigh)
                    .border(1.dp, Brand.BorderSubtle, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(game.colorStart).copy(alpha = 0.4f),
                                    Color(game.colorEnd).copy(alpha = 0.48f)
                                )
                            )
                        )
                )
                GameArtworkMotif(game = game, modifier = Modifier.fillMaxSize(), alpha = 0.35f)
                Text(game.emoji, fontSize = 26.sp)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Brand.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (game.tagline.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = game.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Brand.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = game.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Brand.TextSubtle,
                        maxLines = 1
                    )
                    Text(
                        text = when {
                            game.displayModes.size > 1 -> "• " + game.displayModes.joinToString(" · ")
                            game.multiplayer -> "• Online (${game.playersLabel})"
                            else -> "• Solo"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (game.multiplayer || game.onlineSupported) Brand.AccentSky else Brand.AccentVioletLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Brand.SurfaceHigh)
                    .border(1.dp, Brand.BorderSubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play",
                    tint = Brand.AccentSky,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AimsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search games"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text(placeholder, color = Brand.TextSubtle) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = Brand.TextMuted
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = Brand.TextMuted
                    )
                }
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Brand.Surface,
            unfocusedContainerColor = Brand.Surface,
            focusedBorderColor = Brand.AccentBlue,
            unfocusedBorderColor = Brand.BorderSubtle,
            focusedTextColor = Brand.TextPrimary,
            unfocusedTextColor = Brand.TextPrimary,
            cursorColor = Brand.AccentSky
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) Brand.AccentBlue else Brand.Surface,
        label = "chipContainer"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) Color.White else Brand.TextMuted,
        label = "chipLabel"
    )
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        shape = RoundedCornerShape(50),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Brand.BorderSubtle,
            selectedBorderColor = Brand.AccentBlue
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = containerColor,
            labelColor = labelColor,
            selectedContainerColor = containerColor,
            selectedLabelColor = labelColor
        )
    )
}

@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brand.Danger)
            .border(1.dp, Brand.DangerBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = Brand.DangerText,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "You're offline. Games require an internet connection.",
            fontSize = 13.sp,
            color = Brand.DangerText
        )
    }
}
