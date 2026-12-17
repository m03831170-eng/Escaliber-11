package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.i18n.AppLanguage
import com.example.i18n.biLang
import com.example.sandbox.PhpSimulator
import com.example.sandbox.TerminalEngine
import com.example.sandbox.TerminalEntry
import com.example.ui.theme.CodeFontFamily

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebPreviewSandbox(
    code: String,
    onCodeChange: (String) -> Unit,
    onSaveCode: () -> Unit,
    language: AppLanguage
) {
    var renderedHtml by remember { mutableStateOf(code) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CodeEditorField(
            value = code,
            onValueChange = onCodeChange,
            label = biLang(language, "محرر الكود المباشر (HTML/CSS/JS)", "Live Code Editor (HTML/CSS/JS)")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { renderedHtml = code },
                modifier = Modifier.testTag("run_web_preview_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(biLang(language, "تشغيل ومعاينة", "Run & Preview"))
            }
            FilledTonalButton(
                onClick = onSaveCode,
                modifier = Modifier.testTag("save_sandbox_code_button")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(biLang(language, "حفظ الكود", "Save"))
            }
        }

        Text(
            text = biLang(language, "المعاينة المباشرة:", "Live Preview:"),
            style = MaterialTheme.typography.labelLarge
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .background(Color.White)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.domStorageEnabled = false
                    }
                },
                update = { webView ->
                    val wrapped = """
                        <!DOCTYPE html><html><head><meta charset="utf-8">
                        <meta name="viewport" content="width=device-width,initial-scale=1">
                        <style>body{margin:8px;font-family:sans-serif;}</style></head>
                        <body>$renderedHtml</body></html>
                    """.trimIndent()
                    webView.loadDataWithBaseURL(null, wrapped, "text/html", "UTF-8", null)
                },
                modifier = Modifier.fillMaxWidth().height(210.dp)
            )
        }
    }
}

@Composable
fun PhpSimulationSandbox(
    code: String,
    onCodeChange: (String) -> Unit,
    onSaveCode: () -> Unit,
    language: AppLanguage
) {
    var result by remember { mutableStateOf(PhpSimulator.evaluate(code)) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = biLang(
                        language,
                        "تنبيه: هذه محاكاة آمنة لتشغيل PHP داخل التطبيق (ليست خادم PHP حقيقي).",
                        "Notice: Simulated in-app PHP runtime for safe learning (not a live PHP server)."
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        CodeEditorField(
            value = code,
            onValueChange = onCodeChange,
            label = biLang(language, "محرر PHP (محاكاة)", "PHP Editor (Simulated)")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { result = PhpSimulator.evaluate(code) },
                modifier = Modifier.testTag("run_php_sim_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(biLang(language, "تشغيل المحاكاة", "Run Simulation"))
            }
            FilledTonalButton(onClick = onSaveCode) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(biLang(language, "حفظ", "Save"))
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A0F1A))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = biLang(language, "ناتج المحاكاة (Simulated Output):", "Simulated PHP Output:"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = result.output,
                        fontFamily = CodeFontFamily,
                        fontSize = 13.sp,
                        color = if (result.hasError) Color(0xFFFB7185) else Color(0xFF34D399)
                    )
                }
            }
        }
    }
}

@Composable
fun FigmaLabSandbox(
    code: String,
    onCodeChange: (String) -> Unit,
    onSaveCode: () -> Unit,
    language: AppLanguage
) {
    val tokens = remember(code) {
        code.lines().mapNotNull { line ->
            val idx = line.indexOf(':')
            if (idx > 0) line.substring(0, idx).trim().lowercase() to line.substring(idx + 1).trim() else null
        }.toMap()
    }
    val isRow = tokens["direction"]?.equals("row", ignoreCase = true) ?: true
    val gapDp = (tokens["gap"]?.toIntOrNull() ?: 12).coerceIn(4, 32).dp
    val padDp = (tokens["padding"]?.toIntOrNull() ?: 16).coerceIn(8, 36).dp
    val radiusDp = (tokens["radius"]?.toIntOrNull() ?: 14).coerceIn(0, 32).dp
    val bgColor = parseHexColorOr(tokens["bg"], Color(0xFF1E293B))
    val accentColor = parseHexColorOr(tokens["accent"], Color(0xFFA259FF))
    val title = tokens["title"] ?: "Figma Frame"
    val subtitle = tokens["subtitle"] ?: "Auto Layout Preview"

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CodeEditorField(
            value = code,
            onValueChange = onCodeChange,
            label = biLang(language, "خصائص Figma Auto Layout & Tokens", "Figma Auto Layout & Token Spec")
        )
        FilledTonalButton(onClick = onSaveCode) {
            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(biLang(language, "حفظ المواصفات", "Save Tokens"))
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = bgColor),
            shape = RoundedCornerShape(radiusDp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, accentColor, RoundedCornerShape(radiusDp))
        ) {
            if (isRow) {
                Row(
                    modifier = Modifier.padding(padDp),
                    horizontalArrangement = Arrangement.spacedBy(gapDp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(radiusDp / 2))
                            .background(accentColor)
                    )
                    Column {
                        Text(title, color = contrastText(bgColor), fontWeight = FontWeight.Bold)
                        Text(subtitle, color = contrastText(bgColor).copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(padDp),
                    verticalArrangement = Arrangement.spacedBy(gapDp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(radiusDp / 2))
                            .background(accentColor)
                    )
                    Text(title, color = contrastText(bgColor), fontWeight = FontWeight.Bold)
                    Text(subtitle, color = contrastText(bgColor).copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun TerminalBoxView(
    engine: TerminalEngine,
    quickCommands: List<String>,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var inputCmd by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<TerminalEntry>() }
    var nextId by remember { mutableStateOf(1L) }

    fun runCommand(cmd: String) {
        val clean = cmd.trim()
        if (clean.isEmpty()) return
        val prompt = engine.currentPrompt()
        val (out, err) = engine.execute(clean)
        if (out == "__CLEAR__") {
            history.clear()
        } else {
            history.add(TerminalEntry(nextId++, prompt, clean, out, err))
        }
        inputCmd = ""
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (quickCommands.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickCommands.forEach { cmd ->
                    AssistChip(
                        onClick = { runCommand(cmd) },
                        label = { Text(cmd, fontFamily = CodeFontFamily, fontSize = 12.sp) }
                    )
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF060B14))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "bash — ${engine.currentPrompt()}",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                    FilledTonalButton(
                        onClick = { history.clear() },
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("clear", fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))

                if (history.isEmpty()) {
                    Text(
                        text = "Type 'help' or tap a quick command chip above.",
                        fontFamily = CodeFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                } else {
                    history.takeLast(12).forEach { entry ->
                        Text(
                            text = "${entry.prompt} ${entry.command}",
                            fontFamily = CodeFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.Bold
                        )
                        if (entry.output.isNotBlank()) {
                            Text(
                                text = entry.output,
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp,
                                color = if (entry.isError) Color(0xFFFB7185) else Color(0xFFA7F3D0)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputCmd,
                onValueChange = { inputCmd = it },
                placeholder = {
                    Text(
                        biLang(language, "أدخل أمر Terminal (مثل ls أو pwd)...", "Enter command (e.g. ls, pwd)..."),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                textStyle = TextStyle(fontFamily = CodeFontFamily, fontSize = 13.sp),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_command_input")
            )
            Button(
                onClick = { runCommand(inputCmd) },
                modifier = Modifier
                    .height(52.dp)
                    .testTag("terminal_run_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Run command")
            }
        }
    }
}

@Composable
fun CodeEditorField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            textStyle = TextStyle(
                fontFamily = CodeFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp
            ),
            minLines = 5,
            maxLines = 10,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun parseHexColorOr(raw: String?, fallback: Color): Color {
    if (raw.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(raw.trim()))
    } catch (_: Exception) {
        fallback
    }
}

private fun contrastText(bg: Color): Color {
    val lum = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (lum > 0.6f) Color(0xFF0F172A) else Color.White
}
