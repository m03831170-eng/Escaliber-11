package com.example.data.curriculum

import com.example.model.CurriculumSection
import com.example.model.CustomLesson
import com.example.model.LessonItem
import com.example.model.LevelId
import com.example.model.QuizQuestion
import com.example.model.SandboxMode
import com.example.model.SectionId
import com.example.model.TerminalLessonExample

object CurriculumCatalog {
    val baseSections: List<CurriculumSection> = listOf(
        HtmlCurriculum.section,
        CssJsCurriculum.cssSection,
        CssJsCurriculum.jsSection,
        PhpFigmaCurriculum.phpSection,
        PhpFigmaCurriculum.figmaSection,
        TerminalTermuxCurriculum.terminalSection,
        TerminalTermuxCurriculum.termuxSection
    )

    fun mergeWithCustomLessons(customLessons: List<CustomLesson>): List<CurriculumSection> {
        if (customLessons.isEmpty()) return baseSections
        val customBySection = customLessons.filter { it.published }.groupBy { SectionId.fromId(it.sectionId) }
        return baseSections.map { section ->
            val extras = customBySection[section.id].orEmpty().mapIndexed { index, custom ->
                val sandboxMode = when (section.id) {
                    SectionId.PHP -> SandboxMode.PHP_SIMULATION
                    SectionId.FIGMA -> SandboxMode.FIGMA_LAB
                    SectionId.TERMINAL, SectionId.TERMUX -> SandboxMode.TERMINAL_SANDBOX
                    else -> SandboxMode.WEB_PREVIEW
                }
                LessonItem(
                    id = custom.lessonId,
                    sectionId = section.id,
                    levelId = LevelId.fromId(custom.levelId),
                    order = 100 + index,
                    titleAr = custom.titleAr,
                    titleEn = custom.titleEn,
                    summaryAr = custom.summaryAr,
                    summaryEn = custom.summaryEn,
                    explanationAr = custom.contentAr,
                    explanationEn = custom.contentEn,
                    practicalExampleTitleAr = "مثال عملي",
                    practicalExampleTitleEn = "Practical Example",
                    practicalCode = custom.starterCode,
                    exercisePromptAr = "جرّب تعديل الكود في المحرر التفاعلي أدناه.",
                    exercisePromptEn = "Modify and run the code in the interactive sandbox below.",
                    exerciseSolutionHintAr = "استعن بالمثال العملي أو اسأل المساعد الذكي.",
                    exerciseSolutionHintEn = "Refer to the practical example or ask the AI Tutor.",
                    starterCode = custom.starterCode,
                    sandboxMode = sandboxMode,
                    terminalExample = TerminalLessonExample(
                        commands = listOf(custom.terminalCommand.ifBlank { "ls -la" }),
                        explanationAr = "أمر الطرفية المرفق مع الدرس.",
                        explanationEn = "Terminal command attached to this lesson.",
                        expectedOutput = custom.terminalOutput.ifBlank { "OK" }
                    ),
                    quiz = listOf(
                        QuizQuestion(
                            id = "${custom.lessonId}_q1",
                            questionAr = "هل استوعبت التطبيق العملي لدرس: ${custom.titleAr}؟",
                            questionEn = "Have you tested the hands-on example for: ${custom.titleEn}?",
                            optionsAr = listOf("نعم، جربته بنجاح", "أحتاج مراجعة أخرى"),
                            optionsEn = listOf("Yes, completed hands-on", "Need more review"),
                            correctIndex = 0,
                            explanationAr = "ممتاز! إتمام التطبيق العملي يثبت الفهم.",
                            explanationEn = "Great! Hands-on practice cements understanding."
                        )
                    ),
                    isCustomAdminLesson = true
                )
            }
            if (extras.isEmpty()) section else section.copy(lessons = section.lessons + extras)
        }
    }

    fun findLesson(sections: List<CurriculumSection>, sectionId: String, lessonId: String): Pair<CurriculumSection, LessonItem>? {
        val sec = sections.firstOrNull { it.id.id == sectionId } ?: return null
        val lesson = sec.lessons.firstOrNull { it.id == lessonId } ?: return null
        return sec to lesson
    }

    fun searchLessons(sections: List<CurriculumSection>, query: String): List<Pair<CurriculumSection, LessonItem>> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return sections.flatMap { section ->
            section.lessons.filter { lesson ->
                lesson.titleAr.lowercase().contains(q) ||
                    lesson.titleEn.lowercase().contains(q) ||
                    lesson.summaryAr.lowercase().contains(q) ||
                    lesson.summaryEn.lowercase().contains(q) ||
                    lesson.terminalExample.commands.any { it.lowercase().contains(q) } ||
                    section.titleAr.lowercase().contains(q) ||
                    section.titleEn.lowercase().contains(q)
            }.map { section to it }
        }
    }
}
