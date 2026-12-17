package com.example.firebase

import android.util.Log
import com.example.i18n.AppLanguage
import com.example.model.AiVideoScript
import com.example.model.AiVideoStep
import com.example.model.Certificate
import com.example.model.CustomLesson
import com.example.model.CurriculumSection
import com.example.model.LessonItem
import com.example.model.LessonProgress
import com.example.model.LevelId
import com.example.model.SectionId
import com.example.model.UserBadge
import com.example.model.UserProfile
import com.example.sandbox.XssSanitizer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val REPO_TAG = "LearningRepo"
private const val BOOTSTRAP_ADMIN_EMAIL = "cavadocavado598@gmail.com"

class LearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google.")

    fun todayUtcDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    suspend fun ensureUserProfile(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val isBootstrapAdmin = user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
                val displayName = XssSanitizer.sanitizeDisplayName(user.displayName ?: "CodeForge Learner")
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to (user.email ?: "").take(120),
                    "preferredLanguage" to "ar",
                    "darkTheme" to true,
                    "xp" to 0L,
                    "streakDays" to 1L,
                    "aiUsageDate" to todayUtcDate(),
                    "aiUsageCount" to 0L,
                    "dailyAiLimit" to 25L,
                    "role" to if (isBootstrapAdmin) "admin" else "student",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeProgress(userId: String): Flow<List<LessonProgress>> = flow {
        val path = "users/$userId/progress"
        emitAll(
            db.collection("users").document(userId).collection("progress")
                .snapshots()
                .map { it.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBadges(userId: String): Flow<List<UserBadge>> = flow {
        val path = "users/$userId/badges"
        emitAll(
            db.collection("users").document(userId).collection("badges")
                .snapshots()
                .map { it.toObjects(UserBadge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCertificates(userId: String): Flow<List<Certificate>> = flow {
        val path = "users/$userId/certificates"
        emitAll(
            db.collection("users").document(userId).collection("certificates")
                .snapshots()
                .map { it.toObjects(Certificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublishedCustomLessons(): Flow<List<CustomLesson>> = flow {
        val path = "custom_lessons"
        emitAll(
            db.collection("custom_lessons")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(CustomLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllCustomLessonsAdmin(): Flow<List<CustomLesson>> = flow {
        val path = "custom_lessons"
        emitAll(
            db.collection("custom_lessons")
                .snapshots()
                .map { it.toObjects(CustomLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateLanguage(language: AppLanguage): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredLanguage" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDarkTheme(darkTheme: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "darkTheme" to darkTheme,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(newName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val sanitized = XssSanitizer.sanitizeDisplayName(newName)
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to sanitized,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun consumeAiQuota(profile: UserProfile?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val today = todayUtcDate()
        val limit = profile?.dailyAiLimit ?: 25L
        val currentCount = if (profile?.aiUsageDate == today) profile.aiUsageCount else 0L
        if (currentCount >= limit) {
            return Result.failure(IllegalStateException("DAILY_AI_LIMIT_REACHED"))
        }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "aiUsageDate" to today,
                    "aiUsageCount" to (currentCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLessonProgress(
        lesson: LessonItem,
        completed: Boolean? = null,
        bookmarked: Boolean? = null,
        quizScore: Long? = null,
        quizTotal: Long? = null,
        savedCode: String? = null,
        awardXp: Long = 0L
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid).collection("progress").document(lesson.id)
        val path = docRef.path
        return try {
            val existing = docRef.get().await().toObject(LessonProgress::class.java)
            if (existing == null) {
                val payload = mutableMapOf<String, Any>(
                    "lessonId" to lesson.id,
                    "sectionId" to lesson.sectionId.id,
                    "levelId" to lesson.levelId.id,
                    "completed" to (completed ?: false),
                    "bookmarked" to (bookmarked ?: false),
                    "quizScore" to (quizScore ?: 0L).coerceIn(0L, 100L),
                    "quizTotal" to (quizTotal ?: lesson.quiz.size.toLong()).coerceIn(0L, 50L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (savedCode != null) {
                    payload["savedCode"] = savedCode.take(12000)
                }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "completed" to (completed ?: existing.completed),
                    "bookmarked" to (bookmarked ?: existing.bookmarked),
                    "quizScore" to maxOf(existing.quizScore, quizScore ?: 0L).coerceIn(0L, 100L),
                    "quizTotal" to (quizTotal ?: existing.quizTotal).coerceIn(0L, 50L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (savedCode != null) {
                    updates["savedCode"] = savedCode.take(12000)
                }
                docRef.update(updates).await()
            }

            if (awardXp > 0L && existing?.completed != true && completed == true) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "xp" to FieldValue.increment(awardXp),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun checkAndUnlockMilestones(
        section: CurriculumSection,
        levelId: LevelId,
        recipientName: String,
        allProgress: List<LessonProgress>
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val completedIds = allProgress.filter { it.completed }.map { it.lessonId }.toSet()

            // 1. First lesson badge for this track
            val anyTrackLesson = section.lessons.any { it.id in completedIds }
            if (anyTrackLesson) {
                val badgeId = "starter_${section.id.id}"
                val badgeRef = db.collection("users").document(uid).collection("badges").document(badgeId)
                if (!badgeRef.get().await().exists()) {
                    badgeRef.set(
                        mapOf(
                            "badgeId" to badgeId,
                            "titleAr" to "مستكشف ${section.titleAr.substringBefore(" —")}",
                            "titleEn" to "${section.titleEn.substringBefore(" —")} Explorer",
                            "descriptionAr" to "أكملت أول درس في مسار ${section.titleAr.substringBefore(" —")}",
                            "descriptionEn" to "Completed your first lesson in ${section.titleEn.substringBefore(" —")}",
                            "sectionId" to section.id.id,
                            "earnedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 2. Level completion certificate & badge
            val levelLessons = section.lessons.filter { it.levelId == levelId }
            if (levelLessons.isNotEmpty() && levelLessons.all { it.id in completedIds }) {
                val certId = "cert_${section.id.id}_${levelId.id}"
                val certRef = db.collection("users").document(uid).collection("certificates").document(certId)
                if (!certRef.get().await().exists()) {
                    val secName = section.id.id.uppercase()
                    val levelAr = when (levelId) {
                        LevelId.BEGINNER -> "المبتدئ"
                        LevelId.INTERMEDIATE -> "المتوسط"
                        LevelId.ADVANCED -> "المتقدم"
                    }
                    val levelEn = levelId.id.replaceFirstChar { it.uppercase() }
                    val code = "CF-$secName-${uid.take(4).uppercase()}-${(1000..9999).random()}"
                    certRef.set(
                        mapOf(
                            "certId" to certId,
                            "userId" to uid,
                            "recipientName" to XssSanitizer.sanitizeDisplayName(recipientName),
                            "sectionId" to section.id.id,
                            "levelId" to levelId.id,
                            "titleAr" to "شهادة إتمام مسار $secName — المستوى $levelAr",
                            "titleEn" to "$secName $levelEn Track Completion Certificate",
                            "verificationCode" to code,
                            "issuedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 3. Full track mastery certificate
            if (section.lessons.isNotEmpty() && section.lessons.all { it.id in completedIds }) {
                val masterCertId = "cert_${section.id.id}_track"
                val masterRef = db.collection("users").document(uid).collection("certificates").document(masterCertId)
                if (!masterRef.get().await().exists()) {
                    val secName = section.id.id.uppercase()
                    val code = "CF-PRO-$secName-${uid.take(4).uppercase()}"
                    masterRef.set(
                        mapOf(
                            "certId" to masterCertId,
                            "userId" to uid,
                            "recipientName" to XssSanitizer.sanitizeDisplayName(recipientName),
                            "sectionId" to section.id.id,
                            "levelId" to "track",
                            "titleAr" to "شهادة احتراف مسار $secName الكامل",
                            "titleEn" to "Master Certificate in $secName Track",
                            "verificationCode" to code,
                            "issuedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(REPO_TAG, "Failed unlocking milestone", e)
            Result.failure(e)
        }
    }

    suspend fun getCachedAiVideo(lessonId: String): AiVideoScript? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            db.collection("users").document(uid).collection("ai_videos").document(lessonId)
                .get().await()
                .toObject(AiVideoScript::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid/ai_videos/$lessonId")
            null
        }
    }

    suspend fun saveCachedAiVideo(
        lessonId: String,
        titleAr: String,
        titleEn: String,
        steps: List<AiVideoStep>
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid).collection("ai_videos").document(lessonId)
        return try {
            val payload = mapOf(
                "lessonId" to lessonId,
                "titleAr" to titleAr.take(160),
                "titleEn" to titleEn.take(160),
                "steps" to steps.take(15).map { it.toMap() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Admin Operations ---
    suspend fun createCustomLesson(
        sectionId: SectionId,
        levelId: LevelId,
        titleAr: String,
        titleEn: String,
        summaryAr: String,
        summaryEn: String,
        contentAr: String,
        contentEn: String,
        starterCode: String,
        terminalCommand: String,
        terminalOutput: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val lessonId = "custom_${sectionId.id}_${System.currentTimeMillis()}"
        val docRef = db.collection("custom_lessons").document(lessonId)
        return try {
            val model = CustomLesson(
                lessonId = lessonId,
                sectionId = sectionId.id,
                levelId = levelId.id,
                titleAr = XssSanitizer.sanitizePlainText(titleAr, 140),
                titleEn = XssSanitizer.sanitizePlainText(titleEn, 140),
                summaryAr = XssSanitizer.sanitizePlainText(summaryAr, 300),
                summaryEn = XssSanitizer.sanitizePlainText(summaryEn, 300),
                contentAr = XssSanitizer.sanitizePlainText(contentAr, 8000),
                contentEn = XssSanitizer.sanitizePlainText(contentEn, 8000),
                starterCode = starterCode.take(8000),
                terminalCommand = terminalCommand.take(300),
                terminalOutput = terminalOutput.take(1000),
                published = true,
                authorUid = uid
            )
            docRef.set(model.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleCustomLessonPublished(lessonId: String, published: Boolean): Result<Unit> {
        val docRef = db.collection("custom_lessons").document(lessonId)
        return try {
            docRef.update(
                mapOf(
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomLesson(lessonId: String): Result<Unit> {
        val docRef = db.collection("custom_lessons").document(lessonId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateUserQuotaAndRoleAdmin(targetUserId: String, newLimit: Long, newRole: String): Result<Unit> {
        val docRef = db.collection("users").document(targetUserId)
        return try {
            val safeLimit = newLimit.coerceIn(1L, 500L)
            val safeRole = if (newRole == "admin") "admin" else "student"
            docRef.update(
                mapOf(
                    "dailyAiLimit" to safeLimit,
                    "role" to safeRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }
}
