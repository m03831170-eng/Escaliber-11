package com.example.i18n

import com.example.model.LevelId

object L10n {
    fun levelName(levelId: LevelId, lang: AppLanguage): String = when (levelId) {
        LevelId.BEGINNER -> biLang(lang, "مبتدئ", "Beginner")
        LevelId.INTERMEDIATE -> biLang(lang, "متوسط", "Intermediate")
        LevelId.ADVANCED -> biLang(lang, "متقدم", "Advanced")
    }

    fun navLearn(lang: AppLanguage) = biLang(lang, "تعلّم", "Learn")
    fun navTerminal(lang: AppLanguage) = biLang(lang, "الطرفية", "Terminal")
    fun navSearch(lang: AppLanguage) = biLang(lang, "البحث والمحفوظات", "Search & Saved")
    fun navProfile(lang: AppLanguage) = biLang(lang, "حسابي", "Profile")
    fun navAdmin(lang: AppLanguage) = biLang(lang, "الأدمن", "Admin")

    fun freeBadge(lang: AppLanguage) = biLang(lang, "مجاني 100%", "100% Free")
    fun appTagline(lang: AppLanguage) = biLang(
        lang,
        "منصتك التفاعلية لتعلّم البرمجة والتصميم وسطر الأوامر",
        "Your interactive bilingual studio for code, design & CLI"
    )
    fun signInWithGoogle(lang: AppLanguage) = biLang(
        lang,
        "تسجيل الدخول بحساب Google",
        "Sign in with Google"
    )
    fun authSubtitle(lang: AppLanguage) = biLang(
        lang,
        "احفظ تقدمك، شاراتك، وشهاداتك المجانية باللغتين تلقائياً عبر السحابة.",
        "Sync your progress, badges, and free bilingual PDF certificates across devices."
    )
    fun offlineBanner(lang: AppLanguage) = biLang(
        lang,
        "لا يوجد اتصال بالإنترنت حالياً. يمكنك متابعة الدروس والمحاكي محلياً، أما المساعد الذكي والمزامنة فيتطلبان اتصالاً.",
        "You are currently offline. Local lessons & Terminal work offline; AI tutor & cloud sync need internet."
    )
    fun loading(lang: AppLanguage) = biLang(lang, "جارٍ التحميل...", "Loading...")
    fun retry(lang: AppLanguage) = biLang(lang, "إعادة المحاولة", "Retry")
    fun emptySearch(lang: AppLanguage) = biLang(
        lang,
        "لم يتم العثور على دروس مطابقة لبحثك.",
        "No matching lessons found."
    )
    fun emptyBookmarks(lang: AppLanguage) = biLang(
        lang,
        "لا توجد دروس محفوظة بعد. اضغط على أيقونة الحفظ داخل أي درس.",
        "No bookmarked lessons yet. Tap the bookmark icon in any lesson."
    )
}
