package com.meowplay.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private data class OnboardingItem(val mood: MascotMood, val title: String, val message: String)

private val onboardingItems = listOf(
    OnboardingItem(
        mood = MascotMood.HAPPY,
        title = "Play. Watch. Connect.",
        message = "Explore gentle cat sounds and see how your cat chooses to respond.",
    ),
    OnboardingItem(
        mood = MascotMood.CURIOUS,
        title = "Start Quietly",
        message = "Lower your media volume before every session. Stop if your cat seems uncomfortable.",
    ),
    OnboardingItem(
        mood = MascotMood.WINK,
        title = "Playful, Not Literal",
        message = "Turn a phrase into a playful cat-sound choice, or record your cat and get a playful reading. It is entertainment, not a real animal-language translation.",
    ),
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val palette = meowPalette()
    val pagerState = rememberPagerState(pageCount = { onboardingItems.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        MeowBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                ) { page ->
                    val item = onboardingItems[page]
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(216.dp)
                                .background(palette.card.copy(alpha = 0.75f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            SugarMascot(mood = item.mood, size = 172.dp)
                        }
                        Spacer(modifier = Modifier.size(20.dp))
                        Text(
                            text = item.title,
                            color = palette.textPrimary,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(
                            text = item.message,
                            color = palette.textSecondary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    onboardingItems.indices.forEach { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (active) 9.dp else 7.dp)
                                .background(if (active) palette.strawberry else palette.cardBorder, CircleShape)
                        )
                    }
                }
                MeowPrimaryButton(
                    text = if (pagerState.currentPage == onboardingItems.size - 1) "Start Playing" else "Continue",
                    onClick = {
                        if (pagerState.currentPage == onboardingItems.size - 1) {
                            onComplete()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 28.dp),
                )
            }
        }
    }
}
