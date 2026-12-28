package com.meowplay.app.ui

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.meowplay.app.AppConfig
import com.meowplay.app.audio.CatVoiceRecorder
import com.meowplay.app.data.MeowAppState
import com.meowplay.app.model.SoundCard

private data class TabItem(val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("Sounds", Icons.Filled.GraphicEq),
    TabItem("Translate", Icons.Filled.Translate),
    TabItem("Favorites", Icons.Filled.Favorite),
    TabItem("Journal", Icons.AutoMirrored.Filled.MenuBook),
    TabItem("Settings", Icons.Filled.Settings),
)

@Composable
fun MeowPlayApp(state: MeowAppState) {
    MeowPlayTheme {
        val context = LocalContext.current
        var showOnboarding by remember { mutableStateOf(!state.hasCompletedOnboarding) }
        when {
            !state.privacyAccepted -> PrivacyConsentScreen(
                onAgree = { state.acceptPrivacy() },
                onOpenPolicy = { openUrl(context, AppConfig.PRIVACY_URL_ZH) },
                onExit = { (context as? Activity)?.finish() },
            )
            showOnboarding -> {
                OnboardingScreen(
                    onComplete = {
                        state.completeOnboarding()
                        showOnboarding = false
                    }
                )
            }
            else -> MainTabs(state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainTabs(state: MeowAppState) {
    val palette = meowPalette()
    var tab by remember { mutableStateOf(0) }
    var detailCard by remember { mutableStateOf<SoundCard?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                state.audioPlayer.stop()
                state.recorder.stopPlayback()
                if (state.recorder.phase == CatVoiceRecorder.Phase.RECORDING) state.recorder.stop()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    MeowBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(containerColor = palette.card.copy(alpha = 0.94f)) {
                    tabs.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.roseInk,
                                selectedTextColor = palette.roseInk,
                                indicatorColor = palette.strawberry.copy(alpha = 0.14f),
                                unselectedIconColor = palette.textSecondary,
                                unselectedTextColor = palette.textSecondary,
                            ),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (tab) {
                    0 -> CatalogScreen(state = state, onOpenDetail = { detailCard = it })
                    1 -> TranslatorScreen(state = state)
                    2 -> FavoritesScreen(state = state, onOpenDetail = { detailCard = it })
                    3 -> JournalScreen(state = state)
                    else -> SettingsScreen(state = state)
                }
            }
        }

        val card = detailCard
        if (card != null) {
            ModalBottomSheet(
                onDismissRequest = { detailCard = null },
                sheetState = sheetState,
                containerColor = palette.card,
            ) {
                SoundDetailContent(state = state, card = card, onClose = { detailCard = null })
            }
        }
    }

    state.pendingSafetyCard?.let { _ ->
        AlertDialog(
            onDismissRequest = { state.cancelPendingSafetyPlay() },
            containerColor = palette.card,
            title = { Text("Start at low volume", color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Your cat may react differently. Stop playback if they move away, flatten their ears, or seem uncomfortable.",
                    color = palette.textSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { state.confirmPendingSafetyPlay() }) {
                    Text("Play", color = palette.roseInk, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { state.cancelPendingSafetyPlay() }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            },
        )
    }

    val error = state.audioPlayer.errorMessage
    if (error != null) {
        AlertDialog(
            onDismissRequest = { state.audioPlayer.errorMessage = null },
            containerColor = palette.card,
            title = { Text("Couldn’t play that sound", color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(error, color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = { state.audioPlayer.errorMessage = null }) {
                    Text("OK", color = palette.roseInk, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}
