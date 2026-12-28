package com.meowplay.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meowplay.app.model.CatReaction
import com.meowplay.app.model.SoundCategory

fun categoryIcon(category: SoundCategory): ImageVector = when (category) {
    SoundCategory.GREETING -> Icons.Filled.WavingHand
    SoundCategory.AFFECTION -> Icons.Filled.Favorite
    SoundCategory.ATTENTION -> Icons.Filled.AutoAwesome
    SoundCategory.COME_HERE -> Icons.AutoMirrored.Filled.DirectionsWalk
    SoundCategory.FOOD_TIME -> Icons.Filled.Restaurant
    SoundCategory.PLAY_TIME -> Icons.Filled.SportsBaseball
    SoundCategory.CALM_AND_COZY -> Icons.Filled.NightsStay
    SoundCategory.CURIOUS_AND_SOCIAL -> Icons.Filled.Visibility
}

fun reactionIcon(reaction: CatReaction): ImageVector = when (reaction) {
    CatReaction.CAME_CLOSER -> Icons.Filled.CallReceived
    CatReaction.MEOWED -> Icons.Filled.GraphicEq
    CatReaction.LOOKED -> Icons.Filled.Visibility
    CatReaction.IGNORED -> Icons.Filled.RemoveCircleOutline
    CatReaction.MOVED_AWAY -> Icons.AutoMirrored.Filled.ArrowForward
}

@Composable
fun MeowCard(
    modifier: Modifier = Modifier,
    corner: Dp = 22.dp,
    padding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit,
) {
    val palette = meowPalette()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.7f)),
        shadowElevation = 3.dp,
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(padding)) { content() }
    }
}

@Composable
fun MeowPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val palette = meowPalette()
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.strawberry,
            contentColor = Color.White,
            disabledContainerColor = palette.strawberry.copy(alpha = 0.45f),
            disabledContentColor = Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
    ) {
        if (leadingIcon != null) {
            androidx.compose.material3.Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        Text(text = text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MeowSoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val palette = meowPalette()
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 46.dp),
        shape = CircleShape,
        color = palette.strawberry.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, palette.strawberry.copy(alpha = 0.25f)),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                androidx.compose.material3.Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.roseInk,
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
            Text(
                text = text,
                color = palette.roseInk.copy(alpha = if (enabled) 1f else 0.45f),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun MeowEmptyState(
    mood: MascotMood,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    val palette = meowPalette()
    Column(
        modifier = modifier.padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SugarMascot(mood = mood, size = 112.dp)
        Text(
            text = title,
            color = palette.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            color = palette.textSecondary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 21.sp,
        )
    }
}

fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // No browser available: silently ignore, links are optional.
    }
}
