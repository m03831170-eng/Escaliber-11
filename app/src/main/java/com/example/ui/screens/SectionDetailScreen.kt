package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.i18n.biLang
import com.example.model.CurriculumSection
import com.example.model.LessonProgress
import com.example.model.LevelId
import com.example.model.LevelProject
import com.example.model.SandboxMode
import com.example.sandbox.TerminalEngine
import com.example.ui.components.FigmaLabSandbox
import com.example.ui.components.PhpSimulationSandbox
import com.example.ui.components.TerminalBoxView
import com.example.ui.components.WebPreviewSandbox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionDetailScreen(
    section: CurriculumSection,
    progressMap: Map<String, LessonProgress>,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    var selectedLevel by remember { mutableStateOf(LevelId.BEGINNER) }
    var activeProject by remember { mutableStateOf<LevelProject?>(null) }

    val levelLessons = remember(section, selectedLevel) {
        section.lessons.filter { it.levelId == selectedLevel }.sortedBy { it.order }
    }
    val levelProject = remember(section, selectedLevel) {
        section.projects.firstOrNull { it.levelId == selectedLevel }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (language == AppLanguage.AR) section.titleAr else section.titleEn,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("section_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = biLang(language, "رجوع", "Back")
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (language == AppLanguage.AR) section.subtitleAr else section.subtitleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LevelId.entries.forEach { level ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = { selectedLevel = level },
                            label = { Text(L10n.levelName(level, language)) },
                            modifier = Modifier.testTag("level_chip_${level.id}")
                        )
                    }
                }
            }

            if (levelLessons.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = biLang(language, "لا توجد دروس في هذا المستوى بعد.", "No lessons in this level yet."),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(levelLessons, key = { it.id }) { lesson ->
                    val prog = progressMap[lesson.id]
                    val completed = prog?.completed == true
                    val bookmarked = prog?.bookmarked == true

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenLesson(lesson.id) }
                            .testTag("lesson_card_${lesson.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.PlayCircleOutline,
                                contentDescription = null,
                                tint = if (completed) MaterialTheme.colorScheme.secondary else section.accentColor,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.AR) lesson.titleAr else lesson.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.AR) lesson.summaryAr else lesson.summaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                                if (completed && prog.quizTotal > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = biLang(language, "الاختبار: ${prog.quizScore}%", "Quiz: ${prog.quizScore}%"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = if (bookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (levelProject != null) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth().testTag("capstone_project_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.AR) levelProject.titleAr else levelProject.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.AR) levelProject.briefAr else levelProject.briefEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            val reqs = if (language == AppLanguage.AR) levelProject.requirementsAr else levelProject.requirementsEn
                            reqs.forEach { req ->
                                Text(
                                    text = "• $req",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Button(
                                onClick = { activeProject = levelProject },
                                modifier = Modifier.fillMaxWidth().testTag("open_capstone_sandbox")
                            ) {
                                Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(biLang(language, "فتح بيئة المشروع التطبيقي", "Launch Capstone Sandbox"))
                            }
                        }
                    }
                }
            }
        }
    }

    activeProject?.let { proj ->
        var projCode by remember(proj.id) { mutableStateOf(proj.starterCode) }
        val projEngine = remember(proj.id) { TerminalEngine() }
        ModalBottomSheet(onDismissRequest = { activeProject = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.AR) proj.titleAr else proj.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                when (proj.sandboxMode) {
                    SandboxMode.WEB_PREVIEW -> WebPreviewSandbox(
                        code = projCode,
                        onCodeChange = { projCode = it },
                        onSaveCode = { activeProject = null },
                        language = language
                    )
                    SandboxMode.PHP_SIMULATION -> PhpSimulationSandbox(
                        code = projCode,
                        onCodeChange = { projCode = it },
                        onSaveCode = { activeProject = null },
                        language = language
                    )
                    SandboxMode.FIGMA_LAB -> FigmaLabSandbox(
                        code = projCode,
                        onCodeChange = { projCode = it },
                        onSaveCode = { activeProject = null },
                        language = language
                    )
                    SandboxMode.TERMINAL_SANDBOX -> TerminalBoxView(
                        engine = projEngine,
                        quickCommands = proj.starterCode.lines().filter { it.isNotBlank() },
                        language = language
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}
