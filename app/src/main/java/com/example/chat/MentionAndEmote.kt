package com.example.chat

import java.util.regex.Pattern

object MentionMatcher {
    data class MatchResult(val isMention: Boolean, val matchedTerms: List<String>)

    fun evaluate(
        content: String,
        nickname: String,
        keywords: List<String>,
        caseSensitive: Boolean,
        wholeWordOnly: Boolean
    ): MatchResult {
        if (content.isBlank()) return MatchResult(false, emptyList())
        val targets = buildList {
            if (nickname.isNotBlank()) add(nickname.trim())
            keywords.forEach { if (it.isNotBlank()) add(it.trim()) }
        }.distinct()

        if (targets.isEmpty()) return MatchResult(false, emptyList())

        val matched = mutableListOf<String>()
        val flags = if (caseSensitive) 0 else Pattern.CASE_INSENSITIVE or Pattern.UNICODE_CASE

        for (term in targets) {
            val escaped = Pattern.quote(term)
            val patternStr = if (wholeWordOnly) {
                "(?<![\\p{L}\\p{N}_])$escaped(?![\\p{L}\\p{N}_])"
            } else {
                escaped
            }
            if (Pattern.compile(patternStr, flags).matcher(content).find()) {
                matched.add(term)
            }
        }
        return MatchResult(matched.isNotEmpty(), matched)
    }

    fun containsBlockedWord(content: String, blockedWords: Set<String>): Boolean {
        if (blockedWords.isEmpty() || content.isBlank()) return false
        val lower = content.lowercase()
        return blockedWords.any { word ->
            val clean = word.trim().lowercase()
            clean.isNotBlank() && lower.contains(clean)
        }
    }
}

object EmoteParser {
    private val EMOTE_REGEX = Regex("\\[emote:(\\d+):([^\\]]+)\\]")

    fun formatMessageText(raw: String, showEmotes: Boolean): String {
        if (!raw.contains("[emote:")) return raw
        return if (showEmotes) {
            EMOTE_REGEX.replace(raw) { match -> "[${match.groupValues[2]}]" }
        } else {
            EMOTE_REGEX.replace(raw) { match -> match.groupValues[2] }
        }
    }

    fun extractEmoteCount(raw: String): Int = EMOTE_REGEX.findAll(raw).count()
}
