package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumCatalog
import com.example.firebase.AiTutorRepository
import com.example.firebase.LearningRepository
import com.example.i18n.AppLanguage
import com.example.i18n.biLang
import com.example.model.AiVideoScript
import com.example.model.Certificate
import com.example.model.CurriculumSection
import com.example.model.CustomLesson
import com.example.model.LessonItem
import com.example.model.LessonProgress
import com.example.model.LevelId
import com.example.model.SectionId
import com.example.model.UserBadge
import com.example.model.UserProfile
import com.example.sandbox.XssSanitizer
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val VM_TAG = "AppViewModel"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Streaming(val partialText: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class AppViewModel(
    private val repository: LearningRepository,
    private val aiRepository: AiTutorRepository,
    val currentUserId: String
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
        }
    }

    private fun unwrapFirestoreError(error: Throwable, contextMsg: String): String {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        val root = fsErr ?: error
        Log.w(VM_TAG, contextMsg, root)
        return root.message ?: contextMsg
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { err -> emit(UiState.Error(unwrapFirestoreError(err, "Failed to load profile"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val progressList: StateFlow<List<LessonProgress>> = repository.observeProgress(currentUserId)
        .catch { err ->
            unwrapFirestoreError(err, "Failed to observe progress")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val progressMap: StateFlow<Map<String, LessonProgress>> = progressList
        .map { list -> list.associateBy { it.lessonId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    val badges: StateFlow<List<UserBadge>> = repository.observeBadges(currentUserId)
        .catch { err ->
            unwrapFirestoreError(err, "Failed to observe badges")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val certificates: StateFlow<List<Certificate>> = repository.observeCertificates(currentUserId)
        .catch { err ->
            unwrapFirestoreError(err, "Failed to observe certificates")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val sections: StateFlow<List<CurriculumSection>> = repository.observePublishedCustomLessons()
        .map { custom -> CurriculumCatalog.mergeWithCustomLessons(custom) }
        .catch { err ->
            unwrapFirestoreError(err, "Failed to observe custom lessons")
            emit(CurriculumCatalog.baseSections)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CurriculumCatalog.baseSections)

    val adminUsers: StateFlow<List<UserProfile>> = repository.observeAllUsersAdmin()
        .catch { err ->
            unwrapFirestoreError(err, "Admin users list unavailable")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val adminCustomLessons: StateFlow<List<CustomLesson>> = repository.observeAllCustomLessonsAdmin()
        .catch { err ->
            unwrapFirestoreError(err, "Admin custom lessons unavailable")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _aiVideoState = MutableStateFlow<UiState<AiVideoScript>>(UiState.Idle)
    val aiVideoState: StateFlow<UiState<AiVideoScript>> = _aiVideoState.asStateFlow()

    private val _tutorState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val tutorState: StateFlow<UiState<String>> = _tutorState.asStateFlow()

    fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    fun todayUtcDate(): String = repository.todayUtcDate()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun resetLessonAiState() {
        _aiVideoState.value = UiState.Idle
        _tutorState.value = UiState.Idle
    }

    fun toggleLanguage(current: AppLanguage) {
        val next = if (current == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        viewModelScope.launch {
            repository.updateLanguage(next).onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun toggleDarkTheme(currentDark: Boolean) {
        viewModelScope.launch {
            repository.updateDarkTheme(!currentDark).onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun updateDisplayName(name: String, lang: AppLanguage) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
                .onSuccess {
                    _toastMessage.value = biLang(lang, "تم تحديث الاسم بنجاح", "Display name updated")
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage
                }
        }
    }

    fun toggleBookmark(lesson: LessonItem, lang: AppLanguage) {
        val current = progressMap.value[lesson.id]?.bookmarked ?: false
        viewModelScope.launch {
            repository.saveLessonProgress(lesson = lesson, bookmarked = !current)
                .onSuccess {
                    _toastMessage.value = if (!current) {
                        biLang(lang, "تم حفظ الدرس في المحفوظات", "Lesson bookmarked")
                    } else {
                        biLang(lang, "تمت إزالة الدرس من المحفوظات", "Bookmark removed")
                    }
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage
                }
        }
    }

    fun saveSandboxCode(lesson: LessonItem, code: String, lang: AppLanguage) {
        viewModelScope.launch {
            repository.saveLessonProgress(lesson = lesson, savedCode = code)
                .onSuccess {
                    _toastMessage.value = biLang(lang, "تم حفظ الكود في حسابك", "Code saved to your account")
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage
                }
        }
    }

    fun submitQuizAndComplete(
        section: CurriculumSection,
        lesson: LessonItem,
        correctCount: Int,
        totalCount: Int,
        lang: AppLanguage
    ) {
        val percent = if (totalCount > 0) ((correctCount * 100L) / totalCount) else 100L
        viewModelScope.launch {
            val res = repository.saveLessonProgress(
                lesson = lesson,
                completed = true,
                quizScore = percent,
                quizTotal = totalCount.toLong(),
                awardXp = 50L
            )
            if (res.isSuccess) {
                val updatedList = progressList.value.toMutableList()
                val idx = updatedList.indexOfFirst { it.lessonId == lesson.id }
                val updatedItem = LessonProgress(
                    lessonId = lesson.id,
                    sectionId = lesson.sectionId.id,
                    levelId = lesson.levelId.id,
                    completed = true,
                    quizScore = percent,
                    quizTotal = totalCount.toLong()
                )
                if (idx >= 0) updatedList[idx] = updatedItem else updatedList.add(updatedItem)

                val name = currentProfileOrNull()?.displayName ?: "CodeForge Learner"
                repository.checkAndUnlockMilestones(section, lesson.levelId, name, updatedList)
                _toastMessage.value = biLang(
                    lang,
                    "أحسنت! تم إكمال الدرس (+50 XP) وحفظ نتيجتك $percent%",
                    "Well done! Lesson completed (+50 XP), score $percent%"
                )
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun loadOrGenerateAiVideo(lesson: LessonItem, lang: AppLanguage, forceRegenerate: Boolean = false) {
        viewModelScope.launch {
            _aiVideoState.value = UiState.Loading
            try {
                if (!forceRegenerate) {
                    val cached = repository.getCachedAiVideo(lesson.id)
                    if (cached != null && cached.steps.isNotEmpty()) {
                        _aiVideoState.value = UiState.Success(cached)
                        return@launch
                    }
                }
                val profile = currentProfileOrNull()
                val quotaRes = repository.consumeAiQuota(profile)
                if (quotaRes.isFailure) {
                    val err = quotaRes.exceptionOrNull()
                    val msg = if (err?.message == "DAILY_AI_LIMIT_REACHED") {
                        biLang(
                            lang,
                            "وصلت إلى الحد اليومي لاستخدام الذكاء الاصطناعي (${profile?.dailyAiLimit ?: 25} طلب/يوم).",
                            "You reached your daily AI limit (${profile?.dailyAiLimit ?: 25} requests/day)."
                        )
                    } else {
                        err?.localizedMessage ?: biLang(lang, "تعذر التحقق من الحصة اليومية.", "Could not verify daily AI quota.")
                    }
                    _aiVideoState.value = UiState.Error(msg)
                    return@launch
                }

                val generated = aiRepository.generateVideoWalkthrough(lesson)
                repository.saveCachedAiVideo(lesson.id, generated.titleAr, generated.titleEn, generated.steps)
                val script = AiVideoScript(
                    lessonId = lesson.id,
                    titleAr = generated.titleAr,
                    titleEn = generated.titleEn,
                    steps = generated.steps.map { it.toMap() }
                )
                _aiVideoState.value = UiState.Success(script)
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "AI video generation timed out", e)
                _aiVideoState.value = UiState.Error(
                    biLang(lang, "انتهت مهلة التوليد. يرجى المحاولة مرة أخرى.", "Generation timed out. Please try again.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI video generation failed", e)
                _aiVideoState.value = UiState.Error(
                    e.localizedMessage ?: biLang(lang, "فشل توليد شرح الفيديو الذكي.", "Failed to generate AI video walkthrough.")
                )
            }
        }
    }

    fun askAiTutor(lesson: LessonItem, rawQuestion: String, currentCode: String, lang: AppLanguage) {
        val question = XssSanitizer.sanitizePlainText(rawQuestion, 1000)
        if (question.isBlank()) return

        viewModelScope.launch {
            _tutorState.value = UiState.Loading
            try {
                val profile = currentProfileOrNull()
                val quotaRes = repository.consumeAiQuota(profile)
                if (quotaRes.isFailure) {
                    val err = quotaRes.exceptionOrNull()
                    val msg = if (err?.message == "DAILY_AI_LIMIT_REACHED") {
                        biLang(
                            lang,
                            "وصلت إلى الحد اليومي لاستخدام المساعد الذكي (${profile?.dailyAiLimit ?: 25} طلب/يوم).",
                            "Daily AI assistant limit reached (${profile?.dailyAiLimit ?: 25} requests/day)."
                        )
                    } else {
                        err?.localizedMessage ?: biLang(lang, "تعذر التحقق من الحصة اليومية.", "Failed checking AI quota.")
                    }
                    _tutorState.value = UiState.Error(msg)
                    return@launch
                }

                var latest = ""
                aiRepository.streamTutorReply(lesson, question, currentCode, lang).collect { partial ->
                    latest = partial
                    _tutorState.value = UiState.Streaming(partial)
                }
                if (latest.isNotBlank()) {
                    _tutorState.value = UiState.Success(latest)
                } else {
                    _tutorState.value = UiState.Error(
                        biLang(lang, "لم يرجع المساعد استجابة.", "AI tutor returned an empty response.")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "AI tutor timed out", e)
                _tutorState.value = UiState.Error(
                    biLang(lang, "انتهت مهلة الاتصال بالمساعد الذكي.", "AI tutor timed out. Please try again.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI tutor failed", e)
                _tutorState.value = UiState.Error(
                    e.localizedMessage ?: biLang(lang, "حدث خطأ أثناء الاتصال بالمساعد الذكي.", "AI tutor request failed.")
                )
            }
        }
    }

    // --- Admin Actions ---
    fun createCustomLesson(
        sectionId: SectionId,
        levelId: LevelId,
        titleAr: String,
        titleEn: String,
        summaryAr: String,
        summaryEn: String,
        contentAr: String,
        contentEn: String,
        starterCode: String,
        terminalCmd: String,
        terminalOut: String,
        lang: AppLanguage
    ) {
        viewModelScope.launch {
            repository.createCustomLesson(
                sectionId, levelId, titleAr, titleEn, summaryAr, summaryEn,
                contentAr, contentEn, starterCode, terminalCmd, terminalOut
            ).onSuccess {
                _toastMessage.value = biLang(lang, "تم نشر الدرس بنجاح", "Custom lesson published")
            }.onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun toggleCustomLessonPublished(lessonId: String, published: Boolean) {
        viewModelScope.launch {
            repository.toggleCustomLessonPublished(lessonId, published).onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun deleteCustomLesson(lessonId: String, lang: AppLanguage) {
        viewModelScope.launch {
            repository.deleteCustomLesson(lessonId).onSuccess {
                _toastMessage.value = biLang(lang, "تم حذف الدرس", "Lesson deleted")
            }.onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun updateUserQuotaAndRole(targetUserId: String, newLimit: Long, newRole: String, lang: AppLanguage) {
        viewModelScope.launch {
            repository.updateUserQuotaAndRoleAdmin(targetUserId, newLimit, newRole).onSuccess {
                _toastMessage.value = biLang(lang, "تم تحديث صلاحيات المستخدم", "User quota & role updated")
            }.onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }
}
