package com.ticwatch.w6launcher.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.ticwatch.w6launcher.R
import com.ticwatch.w6launcher.gemini.GeminiConfigStore
import com.ticwatch.w6launcher.theme.W6Palette

@Composable
fun SettingsScreen(
    configStore: GeminiConfigStore,
) {
    val listState = rememberScalingLazyListState()
    var ttsEnabled by remember { mutableStateOf(configStore.ttsEnabled) }
    var selectedModel by remember { mutableStateOf(configStore.model) }
    val models = remember { listOf("gemini-3.5-flash-lite", "gemini-2.5-flash", "gemini-2.0-flash") }
    val hasKey = configStore.hasApiKey()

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
                top = 30.dp,
                bottom = 36.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "title") {
                Text(
                    text = stringResource(R.string.settings_label),
                    color = W6Palette.Primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            item(key = "key_status") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(W6Palette.SurfaceContainer)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (hasKey) Icons.Rounded.CheckCircle else Icons.Rounded.Key,
                        contentDescription = null,
                        tint = if (hasKey) W6Palette.Primary else W6Palette.Error,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (hasKey) stringResource(R.string.api_key_ready) else stringResource(R.string.api_key_missing),
                            color = W6Palette.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = if (hasKey) stringResource(R.string.api_key_saved_hint) else stringResource(R.string.api_key_setup_hint),
                            color = W6Palette.TextSecondary,
                            fontSize = 10.sp,
                        )
                    }
                }
            }

            item(key = "tts_toggle") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (ttsEnabled) W6Palette.PrimaryContainer else W6Palette.SurfaceContainer
                        )
                        .clickable {
                            ttsEnabled = !ttsEnabled
                            configStore.ttsEnabled = ttsEnabled
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (ttsEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = null,
                        tint = if (ttsEnabled) W6Palette.Primary else W6Palette.TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (ttsEnabled) stringResource(R.string.tts_on) else stringResource(R.string.tts_off),
                        color = W6Palette.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            models.forEach { model ->
                item(key = "model_$model") {
                    val isSelected = selectedModel == model
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (isSelected) W6Palette.PrimaryContainer else W6Palette.SurfaceContainer
                            )
                            .clickable {
                                selectedModel = model
                                configStore.model = model
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = if (isSelected) "● $model" else model,
                            color = if (isSelected) W6Palette.Primary else W6Palette.TextSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
