package com.meowplay.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meowplay.app.data.MeowAppState
import com.meowplay.app.model.SoundCard

@Composable
fun FavoritesScreen(
    state: MeowAppState,
    modifier: Modifier = Modifier,
    onOpenDetail: (SoundCard) -> Unit,
) {
    val palette = meowPalette()
    var section by remember { mutableStateOf(0) } // 0 = Favorites, 1 = Playlists
    var expandedPlaylistId by remember { mutableStateOf<String?>(null) }
    var newPlaylistName by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Favorites",
            color = palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp),
        )
        // Segmented picker
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder),
        ) {
            Row(modifier = Modifier.padding(3.dp)) {
                listOf("Favorites", "Playlists").forEachIndexed { index, title ->
                    val selected = section == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { section = index; expandedPlaylistId = null }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = title,
                            color = if (selected) palette.strawberry else palette.textSecondary,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(top = 26.dp)
                                    .width(44.dp)
                                    .padding(top = 0.dp)
                            )
                        }
                    }
                }
            }
        }

        if (section == 0) {
            val cards = state.favoriteCards()
            if (cards.isEmpty()) {
                Box(modifier = Modifier.padding(20.dp)) {
                    MeowCard(modifier = Modifier.fillMaxWidth()) {
                        MeowEmptyState(
                            mood = MascotMood.SLEEPY,
                            title = "No favorites yet",
                            message = "Tap the heart on any sound your cat responds to, and it will nap here.",
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(cards, key = { it.id }) { card ->
                        SoundCardTile(
                            state = state,
                            card = card,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { state.requestPlay(card) },
                            onLongClick = { onOpenDetail(card) },
                        )
                    }
                }
            }
        } else {
            val expanded = state.playlists.firstOrNull { it.id == expandedPlaylistId }
            if (expanded != null) {
                val cards = state.playlistCards(expanded)
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    MeowSoftButton(
                        text = "Back to playlists",
                        onClick = { expandedPlaylistId = null },
                        leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    Text(
                        text = "${expanded.name} · ${cards.size}",
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                    if (cards.isEmpty()) {
                        Text(
                            text = "No sounds in this playlist yet. Open a sound and tap Add to Playlist.",
                            color = palette.textSecondary,
                            fontSize = 14.sp,
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 150.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(cards, key = { it.id }) { card ->
                                SoundCardTile(
                                    state = state,
                                    card = card,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { state.requestPlay(card) },
                                    onLongClick = { onOpenDetail(card) },
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = palette.card,
                                border = BorderStroke(1.dp, palette.cardBorder),
                            ) {
                                Box(modifier = Modifier.padding(12.dp)) {
                                    if (newPlaylistName.isEmpty()) {
                                        Text("New playlist name", color = palette.textSecondary, fontSize = 14.sp)
                                    }
                                    BasicTextField(
                                        value = newPlaylistName,
                                        onValueChange = { newPlaylistName = it },
                                        singleLine = true,
                                        textStyle = TextStyle(color = palette.textPrimary, fontSize = 14.sp),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            MeowSoftButton(
                                text = "Create",
                                onClick = {
                                    if (state.createPlaylist(newPlaylistName) != null) newPlaylistName = ""
                                },
                                enabled = newPlaylistName.isNotBlank(),
                                leadingIcon = Icons.Filled.Add,
                            )
                        }
                    }
                    if (state.playlists.isEmpty()) {
                        item {
                            MeowCard(modifier = Modifier.fillMaxWidth()) {
                                MeowEmptyState(
                                    mood = MascotMood.SLEEPY,
                                    title = "No playlists yet",
                                    message = "Make a little mix for playtime, dinner, or quiet evenings.",
                                )
                            }
                        }
                    } else {
                        items(state.playlists, key = { it.id }) { playlist ->
                            Surface(
                                onClick = { expandedPlaylistId = playlist.id },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = palette.card,
                                border = BorderStroke(1.dp, palette.cardBorder),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(playlist.name, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${playlist.soundIds.size} sounds",
                                            color = palette.textSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clickable { state.deletePlaylist(playlist.id) }
                                            .padding(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete playlist",
                                            tint = palette.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
