package com.ticwatch.w6launcher.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.ticwatch.w6launcher.R
import com.ticwatch.w6launcher.gemini.ChatMessage
import com.ticwatch.w6launcher.gemini.GeminiClient
import com.ticwatch.w6launcher.gemini.GeminiConfigStore
import com.ticwatch.w6launcher.gemini.GeminiResult
import com.ticwatch.w6launcher.gemini.VoiceAssistantController
import com.ticwatch.w6launcher.theme.W6Palette
import kotlinx.coroutines.launch

@Composable
fun GeminiScreen(
    configStore: GeminiConfigStore,
    geminiClient: GeminiClient,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberScalingLazyListState()

    var isListening by remember { mutableStateOf(false) }
    var isThinking by remember { mutableStateOf(false) }
    var lastPrompt by remember { mutableStateOf("") }
    val readyPrompt = stringResource(R.string.gemini_ready_prompt)
    val missingKeyHint = stringResource(R.string.gemini_missing_key_hint)
    val micDeniedMsg = stringResource(R.string.mic_permission_denied)
    val thinkingMsg = stringResource(R.string.gemini_thinking)

    var responseText by remember {
        mutableStateOf(if (configStore.hasApiKey()) readyPrompt else missingKeyHint)
    }
    var isError by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<ChatMessage>() }

    val voiceController = remember {
        VoiceAssistantController(
            context = context,
            onPartialText = { partial -> lastPrompt = partial },
            onFinalText = { spokenText ->
                lastPrompt = spokenText
                isError = false
                isThinking = true
                scope.launch {
                    when (val result = geminiClient.ask(spokenText, history.toList())) {
                        is GeminiResult.Success -> {
                            responseText = result.text
                            history.add(ChatMessage("user", spokenText))
                            history.add(ChatMessage("model", result.text))
                            if (configStore.ttsEnabled) {
                                voiceControllerRef?.speak(result.text)
                            }
                        }
                        is GeminiResult.Error -> {
                            isError = true
                            responseText = result.message
                        }
                    }
                    isThinking = false
                }
            },
            onError = { err ->
                isError = true
                responseText = err
            },
            onListeningChanged = { listening ->
                isListening = listening
            },
        )
    }
    voiceControllerRef = voiceController

    DisposableEffect(Unit) {
        onDispose {
            voiceControllerRef = null
            voiceController.release()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceController.startListening()
        } else {
            isError = true
            responseText = micDeniedMsg
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "gemini_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    val geminiBrush = Brush.sweepGradient(
        colors = listOf(
            W6Palette.GeminiBlue,
            W6Palette.GeminiViolet,
            W6Palette.GeminiRose,
            W6Palette.GeminiBlue,
        )
    )

    Scaffold(
        timeText = { TimeText() },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
        modifier = Modifier
            .fillMaxSize()
            .background(W6Palette.Background),
    ) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 28.dp,
                bottom = 34.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = W6Palette.GeminiBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Gemini",
                        color = W6Palette.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            item(key = "mic_button") {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .scale(if (isListening) pulseScale else 1f)
                        .clip(CircleShape)
                        .border(width = 3.dp, brush = geminiBrush, shape = CircleShape)
                        .background(
                            if (isListening) W6Palette.GeminiBlue.copy(alpha = 0.25f)
                            else W6Palette.SurfaceContainer
                        )
                        .clickable {
                            if (isListening) {
                                voiceController.stopListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    voiceController.startListening()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isThinking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(34.dp),
                            indicatorColor = W6Palette.GeminiViolet,
                            trackColor = W6Palette.SurfaceContainerHigh,
                            strokeWidth = 3.dp,
                        )
                    } else {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Detener" else "Hablar",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            if (lastPrompt.isNotBlank()) {
                item(key = "prompt") {
                    Text(
                        text = "“$lastPrompt”",
                        color = W6Palette.TextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item(key = "response_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isError) Color(0xFF3A1E22) else W6Palette.SurfaceContainer
                        )
                        .padding(12.dp),
                ) {
                    Text(
                        text = if (isThinking) thinkingMsg else responseText,
                        color = if (isError) W6Palette.Error else W6Palette.TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (!configStore.hasApiKey()) {
                item(key = "go_settings") {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(W6Palette.PrimaryContainer)
                            .clickable(onClick = onOpenSettings)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.open_settings),
                            color = W6Palette.Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            } else if (!isThinking && responseText.isNotBlank() && !isError) {
                item(key = "replay_tts") {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(W6Palette.SurfaceContainerHigh)
                            .clickable { voiceController.speak(responseText) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Leer respuesta",
                            tint = W6Palette.Primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.gemini_read),
                            color = W6Palette.TextPrimary,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }
    }
}

private var voiceControllerRef: VoiceAssistantController? = null
