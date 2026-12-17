package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val preferredLanguage: String = "ar",
    val darkTheme: Boolean = true,
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val aiUsageDate: String = "",
    val aiUsageCount: Long = 0L,
    val dailyAiLimit: Long = 25L,
    val role: String = "student",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val sectionId: String = "",
    val levelId: String = "beginner",
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    val quizScore: Long = 0L,
    val quizTotal: Long = 0L,
    val savedCode: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserBadge(
    @DocumentId val id: String = "",
    val badgeId: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val descriptionAr: String = "",
    val descriptionEn: String = "",
    val sectionId: String = "",
    @ServerTimestamp val earnedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Certificate(
    @DocumentId val id: String = "",
    val certId: String = "",
    val userId: String = "",
    val recipientName: String = "",
    val sectionId: String = "",
    val levelId: String = "beginner",
    val titleAr: String = "",
    val titleEn: String = "",
    val verificationCode: String = "",
    @ServerTimestamp val issuedAt: Timestamp? = null
)

data class AiVideoStep(
    val narrationAr: String = "",
    val narrationEn: String = "",
    val codeLine: String = "",
    val terminalLine: String = "",
    val expectedOutput: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "narrationAr" to narrationAr,
        "narrationEn" to narrationEn,
        "codeLine" to codeLine,
        "terminalLine" to terminalLine,
        "expectedOutput" to expectedOutput
    )

    companion object {
        fun fromMap(map: Map<*, *>): AiVideoStep = AiVideoStep(
            narrationAr = map["narrationAr"] as? String ?: "",
            narrationEn = map["narrationEn"] as? String ?: "",
            codeLine = map["codeLine"] as? String ?: "",
            terminalLine = map["terminalLine"] as? String ?: "",
            expectedOutput = map["expectedOutput"] as? String ?: ""
        )
    }
}

@Keep
@IgnoreExtraProperties
data class AiVideoScript(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val steps: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedSteps(): List<AiVideoStep> = steps.map { AiVideoStep.fromMap(it) }
}

@Keep
@IgnoreExtraProperties
data class CustomLesson(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val sectionId: String = "html",
    val levelId: String = "beginner",
    val titleAr: String = "",
    val titleEn: String = "",
    val summaryAr: String = "",
    val summaryEn: String = "",
    val contentAr: String = "",
    val contentEn: String = "",
    val starterCode: String = "",
    val terminalCommand: String = "",
    val terminalOutput: String = "",
    val published: Boolean = true,
    val authorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(authorUid: String): Map<String, Any> = mapOf(
        "lessonId" to lessonId,
        "sectionId" to sectionId,
        "levelId" to levelId,
        "titleAr" to titleAr,
        "titleEn" to titleEn,
        "summaryAr" to summaryAr,
        "summaryEn" to summaryEn,
        "contentAr" to contentAr,
        "contentEn" to contentEn,
        "starterCode" to starterCode,
        "terminalCommand" to terminalCommand,
        "terminalOutput" to terminalOutput,
        "published" to published,
        "authorUid" to authorUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
