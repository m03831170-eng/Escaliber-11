package com.example.sandbox

object XssSanitizer {
    private val scriptTagRegex = Regex("<\\s*script[^>]*>.*?<\\s*/\\s*script\\s*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val eventAttrRegex = Regex("\\son\\w+\\s*=\\s*(['\"]).*?\\1", RegexOption.IGNORE_CASE)
    private val jsUriRegex = Regex("javascript\\s*:", RegexOption.IGNORE_CASE)

    fun sanitizePlainText(input: String, maxLength: Int = 500): String {
        return input
            .replace(scriptTagRegex, "")
            .replace(eventAttrRegex, "")
            .replace(jsUriRegex, "")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .trim()
            .take(maxLength)
    }

    fun sanitizeDisplayName(input: String): String {
        val cleaned = input.replace(Regex("[<>\"'`;]"), "").trim()
        return if (cleaned.isBlank()) "CodeForge Learner" else cleaned.take(60)
    }

    fun escapeHtml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
}
