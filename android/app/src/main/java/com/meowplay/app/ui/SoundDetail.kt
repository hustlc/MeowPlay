package com.meowplay.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meowplay.app.AppConfig
import com.meowplay.app.data.MeowAppState
import com.meowplay.app.model.CatReaction
import com.meowplay.app.model.SoundCard

@Composable
fun SoundDetailContent(state: MeowAppState, card: SoundCard, onClose: () -> Unit) {
    val palette = meowPalette()
    val tint = palette.categoryColor(card.category)
    var canRecordReaction by remember(card.id) { mutableStateOf(false) }
    var showPlaylistPicker by remember(card.id) { mutableStateOf(false) }

    val latestPlayback = state.playbacks.firstOrNull()
    LaunchedEffect(latestPlayback?.id) {
        if (latestPlayback?.soundId == card.id) canRecordReaction = true
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Sound", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onClose) {
                Text("Done", color = palette.roseInk, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .size(112.dp)
                .background(tint.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = categoryIcon(card.category),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(46.dp),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = card.title,
                color = palette.textPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "A playful ${card.category.raw.lowercase()} intent",
                color = palette.textSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        val isPlaying = state.audioPlayer.playingId == card.id
        val onCooldown = state.audioPlayer.cooldownId == card.id && !isPlaying
        val playTitle = when {
            isPlaying -> "Stop"
            onCooldown -> "Wait a moment"
            else -> "Play"
        }
        MeowPrimaryButton(
            text = playTitle,
            onClick = { state.requestPlay(card) },
            enabled = !onCooldown,
            leadingIcon = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val isFavorite = state.isFavorite(card.id)
            MeowSoftButton(
                text = if (isFavorite) "Remove Favorite" else "Add to Favorites",
                onClick = { state.toggleFavorite(card.id) },
                modifier = Modifier.weight(1f),
                leadingIcon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            )
            MeowSoftButton(
                text = "Add to Playlist",
                onClick = { showPlaylistPicker = true },
                modifier = Modifier.weight(1f),
                leadingIcon = Icons.Filled.PlaylistAdd,
            )
        }

        if (canRecordReaction) {
            MeowCard(modifier = Modifier.fillMaxWidth(), corner = 18.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "How did your cat respond?",
                        color = palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    CatReaction.entries.forEach { reaction ->
                        SoftReactionButton(text = reaction.raw) {
                            state.recordReaction(card.id, reaction)
                            canRecordReaction = false
                        }
                    }
                }
            }
        }

        Text(
            text = AppConfig.DISCLAIMER,
            color = palette.textSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp,
        )
    }

    if (showPlaylistPicker) {
        PlaylistPickerDialog(state = state, soundId = card.id, onDismiss = { showPlaylistPicker = false })
    }
}

@Composable
private fun SoftReactionButton(text: String, onClick: () -> Unit) {
    val palette = meowPalette()
    MeowSoftButton(
        text = text,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PlaylistPickerDialog(state: MeowAppState, soundId: String, onDismiss: () -> Unit) {
    val palette = meowPalette()
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text("Add to Playlist", color = palette.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.playlists.isEmpty()) {
                    Text(
                        text = "No playlists yet. Create one below.",
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                    )
                }
                state.playlists.forEach { playlist ->
                    val contains = playlist.soundIds.contains(soundId)
                    androidx.compose.material3.Surface(
                        onClick = { state.toggleInPlaylist(playlist.id, soundId) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (contains) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = null,
                                tint = palette.roseInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = playlist.name,
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = if (contains) "Added" else "Tap to add",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                MeowCard(modifier = Modifier.fillMaxWidth(), corner = 14.dp) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("New playlist", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        BasicTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            singleLine = true,
                            textStyle = TextStyle(color = palette.textPrimary, fontSize = 15.sp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        MeowSoftButton(
                            text = "Create & Add",
                            onClick = {
                                val playlist = state.createPlaylist(newName)
                                if (playlist != null) {
                                    state.toggleInPlaylist(playlist.id, soundId)
                                    newName = ""
                                }
                            },
                            enabled = newName.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = palette.roseInk, fontWeight = FontWeight.Bold) }
        },
    )
}
