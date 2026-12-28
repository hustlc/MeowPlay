package com.meowplay.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meowplay.app.data.MeowAppState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(state: MeowAppState, modifier: Modifier = Modifier) {
    val palette = meowPalette()
    val dateFormat = rememberDateFormat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Journal", color = palette.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)

        val topReactions = state.topReactionCounts()
        if (topReactions.isNotEmpty()) {
            MeowCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Top responses", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    topReactions.forEach { (reaction, count) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(palette.strawberry.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = reactionIcon(reaction),
                                    contentDescription = null,
                                    tint = palette.roseInk,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Text(reaction.raw, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            Text("$count", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        MeowCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Recent plays", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                if (state.playbacks.isEmpty()) {
                    MeowEmptyState(
                        mood = MascotMood.SLEEPY,
                        title = "All quiet for now",
                        message = "Play a sound to begin your private, on-device journal.",
                    )
                } else {
                    state.playbacks.take(50).forEach { entry ->
                        val card = state.cardById(entry.soundId)
                        val tint = if (card != null) palette.categoryColor(card.category) else palette.lavenderInk
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(tint.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (card != null) categoryIcon(card.category) else reactionIcon(com.meowplay.app.model.CatReaction.MEOWED),
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(card?.title ?: "Removed sound", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = dateFormat.format(Date(entry.playedAt)),
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Spacer(modifier = Modifier.weight(0.001f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberDateFormat(): SimpleDateFormat =
    androidx.compose.runtime.remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }
