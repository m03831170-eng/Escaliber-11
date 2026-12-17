package com.example.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val label: String) {
    AR("ar", "العربية"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code.equals("en", ignoreCase = true)) EN else AR
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.AR }

@Composable
fun bi(ar: String, en: String): String {
    return if (LocalAppLanguage.current == AppLanguage.AR) ar else en
}

fun biLang(lang: AppLanguage, ar: String, en: String): String {
    return if (lang == AppLanguage.AR) ar else en
}
