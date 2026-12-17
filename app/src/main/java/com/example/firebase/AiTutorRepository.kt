package com.example.firebase

import android.util.Log
import com.example.i18n.AppLanguage
import com.example.model.AiVideoStep
import com.example.model.LessonItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "AiTutorRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class GeneratedVideoContent(
    val titleAr: String,
    val titleEn: String,
    val steps: List<AiVideoStep>
)

class AiTutorRepository {
    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val videoSchema = Schema.obj(
        properties = mapOf(
            "titleAr" to Schema.string(description = "Arabic title of the video walkthrough"),
            "titleEn" to Schema.string(description = "English title of the video walkthrough"),
            "steps" to Schema.array(
                description = "5 sequential animated teaching frames",
                items = Schema.obj(
                    properties = mapOf(
                        "narrationAr" to Schema.string(description = "Clear Arabic spoken narration for this step (1-2 sentences)"),
                        "narrationEn" to Schema.string(description = "Clear English spoken narration for this step (1-2 sentences)"),
                        "codeLine" to Schema.string(description = "Code snippet typed on screen during this step"),
                        "terminalLine" to Schema.string(description = "Terminal command typed during this step"),
                        "expectedOutput" to Schema.string(description = "Expected terminal or visual output")
                    )
                )
            )
        )
    )

    private fun videoConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = videoSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryVideoModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = videoConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackVideoModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = videoConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamTutorReply(
        lesson: LessonItem,
        question: String,
        currentCode: String,
        language: AppLanguage
    ): Flow<String> = flow {
        val langInstruction = if (language == AppLanguage.AR) {
            "Respond clearly in Arabic with concise technical terms in English when helpful."
        } else {
            "Respond clearly and concisely in English."
        }
        val prompt = """
            You are an expert, friendly coding mentor in the CodeForge learning platform.
            $langInstruction
            Lesson Track: ${lesson.sectionId.id} (${lesson.levelId.id})
            Lesson Title (AR): ${lesson.titleAr}
            Lesson Title (EN): ${lesson.titleEn}
            Lesson Summary: ${lesson.summaryEn}
            Student's current sandbox code:
            ```
            ${currentCode.take(2500)}
            ```
            Student's question or error to explain:
            $question
            
            Give a practical, encouraging explanation and a short corrected example if applicable.
        """.trimIndent()

        val result = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (result.isBlank()) {
            throw IllegalStateException("AI tutor returned an empty response.")
        }
    }

    suspend fun generateVideoWalkthrough(lesson: LessonItem): GeneratedVideoContent {
        val prompt = """
            Create a concise 5-step animated coding walkthrough script for this lesson:
            Track: ${lesson.sectionId.id} | Level: ${lesson.levelId.id}
            Title AR: ${lesson.titleAr}
            Title EN: ${lesson.titleEn}
            Explanation EN: ${lesson.explanationEn}
            Practical Code: ${lesson.practicalCode.take(1200)}
            Terminal Command: ${lesson.terminalExample.commands.joinToString(" && ")}
            Expected Output: ${lesson.terminalExample.expectedOutput}
            
            Provide 5 progressive steps. Each step must have short, natural Arabic narration (narrationAr),
            English narration (narrationEn), a concrete codeLine, a terminalLine, and expectedOutput.
        """.trimIndent()

        val jsonString = runWithFallback(primaryVideoModel, fallbackVideoModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI video generator returned empty JSON.")
        }
        val obj = JSONObject(jsonString)
        val titleAr = obj.optString("titleAr", lesson.titleAr).take(150).ifBlank { lesson.titleAr }
        val titleEn = obj.optString("titleEn", lesson.titleEn).take(150).ifBlank { lesson.titleEn }
        val stepsArray = obj.getJSONArray("steps")
        val steps = (0 until stepsArray.length()).take(10).map { idx ->
            val item = stepsArray.getJSONObject(idx)
            AiVideoStep(
                narrationAr = item.optString("narrationAr", ""),
                narrationEn = item.optString("narrationEn", ""),
                codeLine = item.optString("codeLine", ""),
                terminalLine = item.optString("terminalLine", ""),
                expectedOutput = item.optString("expectedOutput", "")
            )
        }
        if (steps.isEmpty()) {
            throw IllegalStateException("Generated video script contained no steps.")
        }
        return GeneratedVideoContent(titleAr = titleAr, titleEn = titleEn, steps = steps)
    }
}
