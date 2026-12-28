package com.meowplay.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.meowplay.app.core.CatSpeechTranslation
import com.meowplay.app.core.CatSoundToken
import com.meowplay.app.core.CatSpeechTranslator
import com.meowplay.app.core.CatVoiceAnalyzer
import com.meowplay.app.core.PhraseTranslation
import com.meowplay.app.core.PhraseTranslator
import com.meowplay.app.audio.CatVoiceRecorder
import com.meowplay.app.data.MeowAppState
import com.meowplay.app.model.SoundCard
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

private enum class Direction(val label: String) {
    HUMAN_TO_CAT("Human → Cat"),
    CAT_TO_HUMAN("Cat → Human"),
}

private val phraseTranslator = PhraseTranslator()
private val catSpeechTranslator = CatSpeechTranslator()
private val voiceAnalyzer = CatVoiceAnalyzer()

@Composable
fun TranslatorScreen(state: MeowAppState, modifier: Modifier = Modifier) {
    val palette = meowPalette()
    val context = LocalContext.current
    val recorder = state.recorder

    var direction by remember { mutableStateOf(Direction.HUMAN_TO_CAT) }
    var humanPhrase by remember { mutableStateOf("") }
    var humanResult by remember { mutableStateOf<PhraseTranslation?>(null) }
    var catSpeech by remember { mutableStateOf("") }
    var catResult by remember { mutableStateOf<CatSpeechTranslation?>(null) }
    var fallbackExpanded by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) recorder.start() else recorder.markDenied()
    }

    DisposableEffect(Unit) {
        onDispose { recorder.reset() }
    }

    fun startRecording() {
        catResult = null
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            recorder.start()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun togglePlay(card: SoundCard) {
        recorder.stopPlayback()
        state.requestPlay(card)
    }

    fun decodeCatSpeech() {
        if (recorder.phase != CatVoiceRecorder.Phase.IDLE) recorder.reset()
        catResult = catSpeechTranslator.translate(catSpeech)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = "Cat Translator (for fun)",
            color = palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
        )

        // Intro
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SugarMascot(
                    mood = if (direction == Direction.HUMAN_TO_CAT) MascotMood.CURIOUS else MascotMood.SMUG,
                    size = 84.dp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = palette.roseInk,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Just for fun",
                            color = palette.roseInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = if (direction == Direction.HUMAN_TO_CAT) "Turn human words into a cat-sound moment." else "Hear what your cat just said.",
                        color = palette.textPrimary,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 28.sp,
                    )
                }
            }
            Text(
                text = if (direction == Direction.HUMAN_TO_CAT) {
                    "Type a phrase and MeowPlay will choose a playful sound based on its mood."
                } else {
                    "Record your cat's meows and MeowPlay turns their rhythm and loudness into a playful human phrase. On-device, for fun only."
                },
                color = palette.textSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 21.sp,
            )
        }

        // Direction picker
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder),
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                Direction.entries.forEach { option ->
                    val selected = direction == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable {
                                if (option == Direction.HUMAN_TO_CAT) recorder.reset()
                                direction = option
                            }
                            .background(if (selected) palette.accentBrush else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.label,
                            color = if (selected) Color.White else palette.textSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        if (direction == Direction.HUMAN_TO_CAT) {
            Text("What do you want to say?", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            PhraseField(
                placeholder = "For example: Come here, little friend",
                value = humanPhrase,
                onValueChange = { humanPhrase = it },
            )
            MeowPrimaryButton(
                text = "Make It Meow",
                onClick = { humanResult = phraseTranslator.translate(humanPhrase, state.cards) },
                enabled = humanPhrase.isNotBlank() && state.cards.isNotEmpty(),
                leadingIcon = Icons.Filled.AutoAwesome,
            )
            HumanResultCard(state = state, result = humanResult, onPlay = { togglePlay(it) })
        } else {
            Text("Catch your cat's meow", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Tap the microphone, let your cat talk for up to ${CatVoiceRecorder.MAX_DURATION.toInt()} seconds, then tap stop. MeowPlay reads the rhythm and loudness of the sound — not the words — and turns it into a playful human phrase.",
                color = palette.textSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 21.sp,
            )

            when (recorder.phase) {
                CatVoiceRecorder.Phase.IDLE -> RecordButton(
                    title = "Start Recording",
                    subtitle = "Tap to record your cat",
                ) { startRecording() }

                CatVoiceRecorder.Phase.RECORDING -> RecordingStage(recorder)
                CatVoiceRecorder.Phase.ANALYZING -> MeowCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    ) {
                        CircularProgressIndicator(color = palette.roseInk, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Text("Reading the meows…", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                CatVoiceRecorder.Phase.FINISHED -> Unit
                CatVoiceRecorder.Phase.DENIED -> MicrophoneDeniedCard(
                    onOpenSettings = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    },
                    onTryAgain = { startRecording() },
                )

                CatVoiceRecorder.Phase.FAILED -> RecordingFailedCard(
                    message = recorder.failureMessage ?: "Please try again.",
                    onTryAgain = { startRecording() },
                )
            }

            val voiceFeatures = recorder.features
            if (recorder.phase == CatVoiceRecorder.Phase.FINISHED && voiceFeatures != null) {
                val result = voiceAnalyzer.translate(voiceFeatures)
                CatResultCard(
                    state = state,
                    result = result,
                    showsRecording = true,
                    recorder = recorder,
                    onPlay = { togglePlay(it) },
                )
                MeowSoftButton(
                    text = "Record Another",
                    onClick = {
                        recorder.reset()
                        catResult = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Refresh,
                )
            } else if (catResult != null) {
                CatResultCard(
                    state = state,
                    result = catResult!!,
                    showsRecording = false,
                    recorder = recorder,
                    onPlay = { togglePlay(it) },
                )
            } else if (recorder.phase == CatVoiceRecorder.Phase.IDLE || recorder.phase == CatVoiceRecorder.Phase.FINISHED) {
                MeowCard(modifier = Modifier.fillMaxWidth()) {
                    MeowEmptyState(
                        mood = MascotMood.SMUG,
                        title = "Waiting for the meows",
                        message = "Tap the microphone and let your cat speak. No microphone? Type “meow” or tap the sounds they made below.",
                    )
                }
            }

            TypedFallback(
                catSpeech = catSpeech,
                onCatSpeechChange = { catSpeech = it },
                expanded = fallbackExpanded,
                onToggle = { fallbackExpanded = !fallbackExpanded },
                onClear = {
                    catSpeech = ""
                    catResult = null
                },
                onToken = { token ->
                    val trimmed = catSpeech.trim()
                    catSpeech = if (trimmed.isEmpty()) token.word else "$trimmed ${token.word}"
                    decodeCatSpeech()
                },
                onDecode = { decodeCatSpeech() },
                decodeEnabled = catSpeech.isNotBlank() && state.cards.isNotEmpty(),
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.mint.copy(alpha = 0.20f),
        ) {
            Text(
                text = "Entertainment only. Cats may respond differently. Start quietly and stop if your cat seems uncomfortable.",
                color = palette.mintInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}

@Composable
private fun PhraseField(placeholder: String, value: String, onValueChange: (String) -> Unit) {
    val palette = meowPalette()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder),
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            if (value.isEmpty()) {
                Text(placeholder, color = palette.textSecondary, fontSize = 15.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(color = palette.textPrimary, fontSize = 15.sp),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
            )
        }
    }
}

@Composable
private fun HumanResultCard(state: MeowAppState, result: PhraseTranslation?, onPlay: (SoundCard) -> Unit) {
    val palette = meowPalette()
    if (result != null) {
        MeowCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PLAYFUL INTERPRETATION", color = palette.roseInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("“${result.phrase}”", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("becomes ${result.mood}:", color = palette.textSecondary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(result.card.title, color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            result.card.category.raw,
                            color = palette.categoryColor(result.card.category),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    RoundPlayButton(state = state, card = result.card, onClick = { onPlay(result.card) })
                }
                Text("Keyword match only. Entertainment, not real translation.", color = palette.textSecondary, fontSize = 11.sp)
            }
        }
    } else {
        MeowCard(modifier = Modifier.fillMaxWidth()) {
            MeowEmptyState(
                mood = MascotMood.CURIOUS,
                title = "Your result will appear here",
                message = "Try “过来陪我玩” or “I love you, cat.”",
            )
        }
    }
}

@Composable
private fun RoundPlayButton(state: MeowAppState, card: SoundCard, onClick: () -> Unit) {
    val palette = meowPalette()
    val isPlaying = state.audioPlayer.playingId == card.id
    val onCooldown = state.audioPlayer.cooldownId == card.id && !isPlaying
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(palette.accentBrush)
            .clickable(enabled = !onCooldown) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
            contentDescription = if (isPlaying) "Stop sound" else "Play cat sound",
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun RecordButton(title: String, subtitle: String, onClick: () -> Unit) {
    val palette = meowPalette()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(palette.accentBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            }
            Text(title, color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RecordingStage(recorder: CatVoiceRecorder) {
    val palette = meowPalette()
    MeowCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).background(palette.strawberry, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Recording…", color = palette.strawberry, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = String.format(java.util.Locale.US, "%.1f / %.0fs", recorder.elapsed, CatVoiceRecorder.MAX_DURATION),
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            val level = recorder.meterLevel.coerceIn(0f, 1f)
            Row(
                modifier = Modifier.height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (index in 0 until 20) {
                    val wave = abs(sin(index * 0.8 + recorder.elapsed * 5.0)).toFloat()
                    val barHeight = max(8f, 10f + 54f * level * (0.3f + 0.7f * wave))
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(barHeight.dp)
                            .background(palette.accentBrush, CircleShape)
                            .then(if (level > 0.02f) Modifier else Modifier.alpha(0.35f))
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(palette.strawberry)
                    .clickable { recorder.stop() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Stop, contentDescription = "Stop recording and translate", tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Text("Stop & Translate", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("Tap to finish recording", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MicrophoneDeniedCard(onOpenSettings: () -> Unit, onTryAgain: () -> Unit) {
    val palette = meowPalette()
    MeowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Microphone access is off", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                "Turn on microphone access for MeowPlay in Settings to record your cat. Recordings are processed on this device and never uploaded. You can still type or tap their sounds below.",
                color = palette.textSecondary,
                fontSize = 15.sp,
                lineHeight = 21.sp,
            )
            MeowPrimaryButton(text = "Open Settings", onClick = onOpenSettings)
            MeowSoftButton(text = "Try Again", onClick = onTryAgain, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun RecordingFailedCard(message: String, onTryAgain: () -> Unit) {
    val palette = meowPalette()
    MeowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = palette.butterInk, modifier = Modifier.size(18.dp))
                Text("That didn’t record", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Text(message, color = palette.textSecondary, fontSize = 15.sp, lineHeight = 21.sp)
            MeowPrimaryButton(text = "Try Again", onClick = onTryAgain, leadingIcon = Icons.Filled.Mic)
        }
    }
}

@Composable
private fun CatResultCard(
    state: MeowAppState,
    result: CatSpeechTranslation,
    showsRecording: Boolean,
    recorder: CatVoiceRecorder,
    onPlay: (SoundCard) -> Unit,
) {
    val palette = meowPalette()
    MeowCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("WHAT YOUR CAT MEANT", color = palette.roseInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showsRecording) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = palette.roseInk, modifier = Modifier.size(18.dp))
                }
                Text(result.speech, color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Text(result.tone, color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(result.meaning, color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)

            // Chatter meter: five little speech bubbles
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (index in 1..5) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(if (index <= result.chatterLevel) palette.roseInk else palette.cardBorder, CircleShape)
                        )
                    }
                }
                Text(result.chatterLabel, color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            if (showsRecording) {
                androidx.compose.material3.HorizontalDivider(color = palette.cardBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("YOUR RECORDING", color = palette.roseInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Tap to replay your cat", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Kept only on this device", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.accentBrush)
                            .clickable { recorder.togglePlayback() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (recorder.isPlayingBack) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (recorder.isPlayingBack) "Stop your recording" else "Play your recording",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            val replyCategory = result.replyCategory
            val reply = if (replyCategory != null) state.cardsIn(replyCategory).firstOrNull() else null
            if (reply != null) {
                androidx.compose.material3.HorizontalDivider(color = palette.cardBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("SUGGESTED REPLY", color = palette.roseInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(reply.title, color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(
                            reply.category.raw,
                            color = palette.categoryColor(reply.category),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    RoundPlayButton(state = state, card = reply, onClick = { onPlay(reply) })
                }
            }

            Text(
                text = if (showsRecording) {
                    "Rhythm and loudness only — not speech recognition. Recordings stay on this device and are never uploaded. Entertainment, not real translation."
                } else {
                    "Keyword matching only. Entertainment, not real translation. Cats remain a mystery."
                },
                color = palette.textSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }
    }
}

@Composable
private fun TypedFallback(
    catSpeech: String,
    onCatSpeechChange: (String) -> Unit,
    expanded: Boolean,
    onToggle: () -> Unit,
    onClear: () -> Unit,
    onToken: (CatSoundToken) -> Unit,
    onDecode: () -> Unit,
    decodeEnabled: Boolean,
) {
    val palette = meowPalette()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            onClick = onToggle,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "No microphone? Type or tap instead",
                    color = palette.roseInk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = palette.roseInk,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (expanded) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.cardBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Or describe the sounds they made",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        if (catSpeech.isNotEmpty()) {
                            Text(
                                "Clear",
                                color = palette.roseInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { onClear() },
                            )
                        }
                    }
                    PhraseField(
                        placeholder = "Type it out: meow, meow meow, mrrp…",
                        value = catSpeech,
                        onValueChange = onCatSpeechChange,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CatSoundToken.entries.forEach { token ->
                            Surface(
                                onClick = { onToken(token) },
                                shape = CircleShape,
                                color = palette.card,
                                border = BorderStroke(1.dp, palette.cardBorder),
                            ) {
                                Text(
                                    text = token.raw,
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    MeowPrimaryButton(
                        text = "Decode This Meow",
                        onClick = onDecode,
                        enabled = decodeEnabled,
                        leadingIcon = Icons.Filled.GraphicEq,
                    )
                }
            }
        }
    }
}
