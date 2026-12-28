package com.meowplay.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.GraphicEq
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meowplay.app.AppConfig
import com.meowplay.app.data.MeowAppState
import com.meowplay.app.model.SoundCard
import com.meowplay.app.model.SoundCategory

@Composable
fun CatalogScreen(
    state: MeowAppState,
    modifier: Modifier = Modifier,
    onOpenDetail: (SoundCard) -> Unit,
) {
    val palette = meowPalette()
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SoundCategory?>(null) }

    if (state.loadError != null) {
        Box(modifier = modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            MeowCard {
                MeowEmptyState(mood = MascotMood.SHOCKED, title = "The cats are napping", message = state.loadError)
            }
        }
        return
    }

    val availableCategories = remember(state.cards) {
        SoundCategory.entries.filter { category -> state.cards.any { it.category == category } }
    }
    val filtered = state.cards.filter { card ->
        (selectedCategory == null || card.category == selectedCategory) &&
            (searchText.isBlank() || card.title.contains(searchText.trim(), ignoreCase = true))
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Cat Sounds",
                    color = palette.textPrimary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                WelcomeHeader()
                TipCard(onClick = { openUrl(context, AppConfig.SUPPORT_URL) })
                SafetyBanner()
                SearchField(value = searchText, onValueChange = { searchText = it })
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CategoryChip(
                    title = "All",
                    icon = Icons.Filled.Apps,
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                )
                availableCategories.forEach { category ->
                    CategoryChip(
                        title = category.raw,
                        icon = categoryIcon(category),
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { card ->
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

@Composable
private fun WelcomeHeader() {
    val palette = meowPalette()
    MeowCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SugarMascot(mood = MascotMood.HAPPY, size = 66.dp)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "HI, I'M SUGAR",
                    color = palette.roseInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Tap a card. One meow, no fuss.",
                    color = palette.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun TipCard(onClick: () -> Unit) {
    val palette = meowPalette()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = palette.butter.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, palette.butter.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SugarMascot(mood = MascotMood.EATING, size = 52.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Buy Sugar a salmon treat",
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "MeowPlay is free. Tips are optional, unlock nothing, and just keep Sugar in salmon.",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Opens the MeowPlay support page",
                tint = palette.roseInk,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun SafetyBanner() {
    val palette = meowPalette()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.mint.copy(alpha = 0.20f),
    ) {
        Text(
            text = "Start at low volume. Stop if your cat moves away or seems uncomfortable.",
            color = palette.mintInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    val palette = meowPalette()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder),
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)) {
            if (value.isEmpty()) {
                Text(
                    text = "Search playful intents",
                    color = palette.textSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = palette.textPrimary, fontSize = 15.sp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CategoryChip(title: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val palette = meowPalette()
    val shape = CircleShape
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .background(if (selected) palette.accentBrush else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else palette.textPrimary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = title,
                color = if (selected) Color.White else palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
    if (selected) {
        Box(modifier = Modifier.clip(shape).then(Modifier)) { content() }
    } else {
        Surface(
            onClick = onClick,
            shape = shape,
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder),
        ) { content() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SoundCardTile(
    state: MeowAppState,
    card: SoundCard,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val palette = meowPalette()
    val tint = palette.categoryColor(card.category)
    val isPlaying = state.audioPlayer.playingId == card.id
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .heightIn(min = 132.dp)
            .clip(shape)
            .background(palette.card)
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = if (isPlaying) 0.24f else 0.13f), tint.copy(alpha = 0.02f))
                )
            )
            .border(
                width = if (isPlaying) 2.dp else 1.dp,
                color = if (isPlaying) palette.roseInk.copy(alpha = 0.75f) else tint.copy(alpha = 0.25f),
                shape = shape,
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(tint.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = categoryIcon(card.category),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Playing" else "Play",
                    tint = if (isPlaying) palette.roseInk else tint,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = card.title,
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (isPlaying) "Playing…" else card.category.raw,
                color = if (isPlaying) palette.roseInk else palette.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
