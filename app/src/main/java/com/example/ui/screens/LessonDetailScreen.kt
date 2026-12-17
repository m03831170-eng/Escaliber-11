package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.i18n.biLang
import com.example.model.AiVideoScript
import com.example.model.CurriculumSection
import com.example.model.LessonItem
import com.example.model.LessonProgress
import com.example.model.SandboxMode
import com.example.sandbox.TerminalEngine
import com.example.ui.components.AiVideoPlayerCard
import com.example.ui.components.FigmaLabSandbox
import com.example.ui.components.PhpSimulationSandbox
import com.example.ui.components.TerminalBoxView
import com.example.ui.components.WebPreviewSandbox
import com.example.ui.theme.CodeFontFamily
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    section: CurriculumSection,
    lesson: LessonItem,
    progress: LessonProgress?,
    language: AppLanguage,
    isOnline: Boolean,
    aiVideoState: UiState<AiVideoScript>,
    tutorState: UiState<String>,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveCode: (String) -> Unit,
    onSubmitQuiz: (Int, Int) -> Unit,
    onGenerateVideo: (Boolean) -> Unit,
    onAskTutor: (String, String) -> Unit,
    onResetAiState: () -> Unit
) {
    LaunchedEffect(lesson.id) {
        onResetAiState()
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var sandboxCode by remember(lesson.id, progress?.savedCode) {
        mutableStateOf(progress?.savedCode?.takeIf { it.isNotBlank() } ?: lesson.starterCode)
    }
    var showHint by remember { mutableStateOf(false) }
    var showTutorSheet by remember { mutableStateOf(false) }
    val terminalEngine = remember(lesson.id) { TerminalEngine() }

    val tabs = listOf(
        biLang(language, "الشرح والمثال", "Lesson & CLI"),
        biLang(language, "فيديو AI", "AI Video"),
        biLang(language, "جرّب الكود", "Try Code"),
        biLang(language, "الاختبار", "Quiz")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (language == AppLanguage.AR) lesson.titleAr else lesson.titleEn,
                            maxLines = 1,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (language == AppLanguage.AR) section.titleAr.substringBefore(" —") else section.titleEn.substringBefore(" —")} • ${L10n.levelName(lesson.levelId, language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = biLang(language, "رجوع", "Back"))
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("lesson_bookmark_button")) {
                        Icon(
                            imageVector = if (progress?.bookmarked == true) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = biLang(language, "حفظ الدرس", "Bookmark lesson"),
                            tint = if (progress?.bookmarked == true) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showTutorSheet = true },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                text = { Text(biLang(language, "اسأل المساعد AI", "Ask AI Tutor")) },
                modifier = Modifier.testTag("open_ai_tutor_fab")
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, label ->
                    val icon = when (idx) {
                        0 -> Icons.Default.Terminal
                        1 -> Icons.Default.SmartDisplay
                        2 -> Icons.Default.Code
                        else -> Icons.Default.Quiz
                    }
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) },
                        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("lesson_tab_$idx")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = biLang(language, "الشرح النظري", "Concept Explanation"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (language == AppLanguage.AR) lesson.explanationAr else lesson.explanationEn,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }

                        item {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = if (language == AppLanguage.AR) lesson.practicalExampleTitleAr else lesson.practicalExampleTitleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    CodePreviewBox(lesson.practicalCode)
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Terminal, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = biLang(language, "مثال Terminal داخل الدرس", "Lesson Terminal Example"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    CodePreviewBox(
                                        text = lesson.terminalExample.commands.joinToString("\n") { "$ $it" } +
                                            "\n\n# Output:\n" + lesson.terminalExample.expectedOutput
                                    )
                                    Text(
                                        text = if (language == AppLanguage.AR) lesson.terminalExample.explanationAr else lesson.terminalExample.explanationEn,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = biLang(language, "تمرين تطبيقي", "Hands-on Exercise"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = if (language == AppLanguage.AR) lesson.exercisePromptAr else lesson.exercisePromptEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        FilledTonalButton(onClick = { showHint = !showHint }) {
                                            Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(biLang(language, "تلميح الحل", "Solution Hint"))
                                        }
                                        Button(onClick = { selectedTab = 2 }) {
                                            Text(biLang(language, "جرّب الآن", "Try in Sandbox"))
                                        }
                                    }
                                    if (showHint) {
                                        Text(
                                            text = if (language == AppLanguage.AR) lesson.exerciseSolutionHintAr else lesson.exerciseSolutionHintEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            AiVideoPlayerCard(
                                videoState = aiVideoState,
                                language = language,
                                isOnline = isOnline,
                                onGenerateClick = onGenerateVideo
                            )
                        }
                    }

                    2 -> {
                        item {
                            when (lesson.sandboxMode) {
                                SandboxMode.WEB_PREVIEW -> WebPreviewSandbox(
                                    code = sandboxCode,
                                    onCodeChange = { sandboxCode = it },
                                    onSaveCode = { onSaveCode(sandboxCode) },
                                    language = language
                                )
                                SandboxMode.PHP_SIMULATION -> PhpSimulationSandbox(
                                    code = sandboxCode,
                                    onCodeChange = { sandboxCode = it },
                                    onSaveCode = { onSaveCode(sandboxCode) },
                                    language = language
                                )
                                SandboxMode.FIGMA_LAB -> FigmaLabSandbox(
                                    code = sandboxCode,
                                    onCodeChange = { sandboxCode = it },
                                    onSaveCode = { onSaveCode(sandboxCode) },
                                    language = language
                                )
                                SandboxMode.TERMINAL_SANDBOX -> TerminalBoxView(
                                    engine = terminalEngine,
                                    quickCommands = lesson.terminalExample.commands + listOf("ls -la", "pwd"),
                                    language = language
                                )
                            }
                        }
                    }

                    3 -> {
                        item {
                            LessonQuizCard(
                                lesson = lesson,
                                alreadyCompleted = progress?.completed == true,
                                language = language,
                                onSubmitQuiz = onSubmitQuiz
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTutorSheet) {
        var question by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showTutorSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = biLang(language, "مساعد الدرس الذكي (Gemini)", "AI Lesson Tutor (Gemini)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = {
                        question = biLang(language, "اشرح لي هذا الدرس بمثال مبسط", "Explain this lesson with a simple example")
                    }) {
                        Text(biLang(language, "تبسيط الشرح", "Simplify"), fontSize = 12.sp)
                    }
                    FilledTonalButton(onClick = {
                        question = biLang(language, "افحص الكود الحالي في المحرر واشرح أي خطأ", "Review my current sandbox code and explain any issues")
                    }) {
                        Text(biLang(language, "فحص الكود", "Debug Code"), fontSize = 12.sp)
                    }
                }

                when (tutorState) {
                    UiState.Idle -> Unit
                    UiState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(biLang(language, "يفكر المساعد...", "Tutor is thinking..."))
                        }
                    }
                    is UiState.Streaming -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tutorState.partialText, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    is UiState.Success -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tutorState.data, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    is UiState.Error -> {
                        Text(tutorState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        placeholder = {
                            Text(biLang(language, "اكتب سؤالك أو الصق رسالة خطأ...", "Ask a question or paste an error..."))
                        },
                        modifier = Modifier.weight(1f).testTag("ai_tutor_input"),
                        maxLines = 3
                    )
                    Button(
                        onClick = {
                            if (question.isNotBlank()) {
                                onAskTutor(question, sandboxCode)
                            }
                        },
                        enabled = isOnline && question.isNotBlank() && tutorState !is UiState.Loading,
                        modifier = Modifier.height(54.dp).testTag("ai_tutor_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = biLang(language, "إرسال", "Send"))
                    }
                }

                if (!isOnline) {
                    Text(
                        text = biLang(language, "المساعد الذكي يتطلب اتصالاً بالإنترنت.", "AI Tutor requires an internet connection."),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun CodePreviewBox(text: String) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF060B14))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = text,
                fontFamily = CodeFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Color(0xFFE2E8F0)
            )
        }
    }
}

@Composable
private fun LessonQuizCard(
    lesson: LessonItem,
    alreadyCompleted: Boolean,
    language: AppLanguage,
    onSubmitQuiz: (Int, Int) -> Unit
) {
    val selected = remember(lesson.id) { mutableStateMapOf<String, Int>() }
    var submitted by remember(lesson.id) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (alreadyCompleted) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = biLang(language, "لقد أتممت هذا الدرس مسبقاً ✓", "You already completed this lesson ✓"),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        lesson.quiz.forEachIndexed { qIdx, q ->
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${qIdx + 1}. ${if (language == AppLanguage.AR) q.questionAr else q.questionEn}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val options = if (language == AppLanguage.AR) q.optionsAr else q.optionsEn
                    options.forEachIndexed { oIdx, opt ->
                        val isPicked = selected[q.id] == oIdx
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (!submitted) selected[q.id] = oIdx
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isPicked,
                                onClick = { if (!submitted) selected[q.id] = oIdx }
                            )
                            Text(opt, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    if (submitted) {
                        val isCorrect = selected[q.id] == q.correctIndex
                        Surface(
                            color = if (isCorrect) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (if (isCorrect) "✓ " else "✗ ") +
                                    if (language == AppLanguage.AR) q.explanationAr else q.explanationEn,
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCorrect) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                submitted = true
                val correct = lesson.quiz.count { q -> selected[q.id] == q.correctIndex }
                onSubmitQuiz(correct, lesson.quiz.size)
            },
            enabled = selected.size == lesson.quiz.size,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_quiz_button")
        ) {
            Text(biLang(language, "تصحيح الاختبار وإكمال الدرس", "Submit Quiz & Complete Lesson"))
        }
    }
}
