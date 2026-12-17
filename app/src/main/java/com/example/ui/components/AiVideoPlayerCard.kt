package com.example.ui.components

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.biLang
import com.example.model.AiVideoScript
import com.example.ui.theme.CodeFontFamily
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun AiVideoPlayerCard(
    videoState: UiState<AiVideoScript>,
    language: AppLanguage,
    isOnline: Boolean,
    onGenerateClick: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = biLang(language, "فيديو الشرح بالذكاء الاصطناعي", "AI Animated Video Walkthrough"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledTonalIconButton(onClick = {
                    voiceEnabled = !voiceEnabled
                    if (!voiceEnabled) tts?.stop()
                }) {
                    Icon(
                        imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = biLang(language, "تبديل التعليق الصوتي", "Toggle TTS voiceover")
                    )
                }
            }

            when (videoState) {
                UiState.Idle -> {
                    Text(
                        text = biLang(
                            language,
                            "يولّد Gemini سيناريو خطوة بخطوة مع تعليق صوتي (TTS) ومحاكاة كتابة الأوامر وترجمة ثنائية اللغة.",
                            "Gemini generates a step-by-step script with TTS voiceover, animated command typing, and bilingual subtitles."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onGenerateClick(false) },
                        enabled = isOnline,
                        modifier = Modifier.fillMaxWidth().testTag("generate_ai_video_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(biLang(language, "توليد وتشغيل الفيديو الذكي", "Generate & Play AI Video"))
                    }
                }
                UiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(10.dp))
                        Text(biLang(language, "جارٍ إعداد السيناريو بالذكاء الاصطناعي...", "Generating interactive AI script..."))
                    }
                }
                is UiState.Error -> {
                    Text(videoState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    FilledTonalButton(onClick = { onGenerateClick(false) }) {
                        Text(biLang(language, "إعادة المحاولة", "Retry"))
                    }
                }
                is UiState.Success -> {
                    val script = videoState.data
                    val steps = remember(script) { script.parsedSteps() }
                    var stepIndex by remember(script) { mutableIntStateOf(0) }
                    var isPlaying by remember(script) { mutableStateOf(true) }
                    var typedChars by remember(script, stepIndex) { mutableIntStateOf(0) }

                    val currentStep = steps.getOrNull(stepIndex)
                    val targetLine = if (currentStep != null) {
                        buildString {
                            if (currentStep.terminalLine.isNotBlank()) append("$ ${currentStep.terminalLine}\n")
                            if (currentStep.codeLine.isNotBlank()) append(currentStep.codeLine)
                        }.trim()
                    } else ""

                    // Speak current step via Android TTS
                    LaunchedEffect(stepIndex, isPlaying, voiceEnabled, language) {
                        if (isPlaying && voiceEnabled && ttsReady && currentStep != null) {
                            val locale = if (language == AppLanguage.AR) Locale.forLanguageTag("ar") else Locale.US
                            tts?.language = locale
                            val speech = if (language == AppLanguage.AR) currentStep.narrationAr else currentStep.narrationEn
                            if (speech.isNotBlank()) {
                                tts?.speak(speech, TextToSpeech.QUEUE_FLUSH, null, "step_$stepIndex")
                            }
                        } else if (!isPlaying) {
                            tts?.stop()
                        }
                    }

                    // Step-by-step typing animation & auto-advance
                    LaunchedEffect(stepIndex, isPlaying, targetLine) {
                        if (!isPlaying || currentStep == null) return@LaunchedEffect
                        typedChars = 0
                        for (i in 1..targetLine.length) {
                            if (!isPlaying) break
                            typedChars = i
                            delay(24L)
                        }
                        delay(3400L)
                        if (isPlaying && stepIndex < steps.lastIndex) {
                            stepIndex++
                        } else if (isPlaying && stepIndex == steps.lastIndex) {
                            isPlaying = false
                        }
                    }

                    Text(
                        text = if (language == AppLanguage.AR) script.titleAr else script.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = { if (steps.isEmpty()) 0f else (stepIndex + 1f) / steps.size },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    )

                    // Animated Terminal / Code Canvas
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF060B14))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "STEP ${stepIndex + 1}/${steps.size}",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8)
                                )
                                Text(
                                    text = targetLine.take(typedChars) + if (isPlaying) "▌" else "",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 13.sp,
                                    color = Color(0xFF38BDF8)
                                )
                                if (currentStep != null && currentStep.expectedOutput.isNotBlank() && typedChars >= targetLine.length) {
                                    Text(
                                        text = "→ ${currentStep.expectedOutput}",
                                        fontFamily = CodeFontFamily,
                                        fontSize = 12.sp,
                                        color = Color(0xFF34D399)
                                    )
                                }
                            }
                        }
                    }

                    // Bilingual Subtitles Box
                    if (currentStep != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = currentStep.narrationAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = currentStep.narrationEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalIconButton(
                                onClick = { if (stepIndex > 0) stepIndex-- },
                                enabled = stepIndex > 0
                            ) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous step")
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    if (!isPlaying && stepIndex == steps.lastIndex) stepIndex = 0
                                    isPlaying = !isPlaying
                                }
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play"
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { if (stepIndex < steps.lastIndex) stepIndex++ },
                                enabled = stepIndex < steps.lastIndex
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Next step")
                            }
                        }

                        FilledTonalButton(onClick = { onGenerateClick(true) }, enabled = isOnline) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(biLang(language, "تحديث", "Regenerate"), fontSize = 12.sp)
                        }
                    }
                }
                is UiState.Streaming -> Unit
            }
        }
    }
}
