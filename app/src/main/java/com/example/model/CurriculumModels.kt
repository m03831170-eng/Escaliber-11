package com.example.model

import androidx.compose.ui.graphics.Color

enum class SectionId(val id: String) {
    HTML("html"),
    CSS("css"),
    JAVASCRIPT("javascript"),
    PHP("php"),
    FIGMA("figma"),
    TERMINAL("terminal"),
    TERMUX("termux");

    companion object {
        fun fromId(id: String): SectionId =
            entries.firstOrNull { it.id == id } ?: HTML
    }
}

enum class LevelId(val id: String) {
    BEGINNER("beginner"),
    INTERMEDIATE("intermediate"),
    ADVANCED("advanced");

    companion object {
        fun fromId(id: String): LevelId =
            entries.firstOrNull { it.id == id } ?: BEGINNER
    }
}

enum class SandboxMode {
    WEB_PREVIEW,
    PHP_SIMULATION,
    TERMINAL_SANDBOX,
    FIGMA_LAB
}

data class QuizQuestion(
    val id: String,
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationAr: String,
    val explanationEn: String
)

data class TerminalLessonExample(
    val commands: List<String>,
    val explanationAr: String,
    val explanationEn: String,
    val expectedOutput: String
)

data class LessonItem(
    val id: String,
    val sectionId: SectionId,
    val levelId: LevelId,
    val order: Int,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val explanationAr: String,
    val explanationEn: String,
    val practicalExampleTitleAr: String,
    val practicalExampleTitleEn: String,
    val practicalCode: String,
    val exercisePromptAr: String,
    val exercisePromptEn: String,
    val exerciseSolutionHintAr: String,
    val exerciseSolutionHintEn: String,
    val starterCode: String,
    val sandboxMode: SandboxMode,
    val terminalExample: TerminalLessonExample,
    val quiz: List<QuizQuestion>,
    val isCustomAdminLesson: Boolean = false
)

data class LevelProject(
    val id: String,
    val sectionId: SectionId,
    val levelId: LevelId,
    val titleAr: String,
    val titleEn: String,
    val briefAr: String,
    val briefEn: String,
    val requirementsAr: List<String>,
    val requirementsEn: List<String>,
    val starterCode: String,
    val sandboxMode: SandboxMode
)

data class CurriculumSection(
    val id: SectionId,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val accentColor: Color,
    val iconTag: String,
    val lessons: List<LessonItem>,
    val projects: List<LevelProject>
)
