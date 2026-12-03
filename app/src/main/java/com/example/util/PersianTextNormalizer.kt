package com.example.util

/**
 * Normalizes Persian/Arabic text so search matches reliably regardless of:
 * - Zero-Width Non-Joiner (نیم‌فاصله \u200C) vs space vs joined
 * - Arabic Yeh/Kaf (ي/ك) vs Persian Yeh/Kaf (ی/ک)
 * - Alef variants (آ/أ/إ/ا) and Waw/Heh with hamza
 * - Arabic diacritics (تشدید و اعراب: َ ِ ُ ً ٍ ٌ ْ ّ ٰ)
 */
object PersianTextNormalizer {

    private val DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u0640]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    fun normalize(input: String): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '\u200C', '\u200D', '\uFEFF' -> sb.append(' ')
                'ي', 'ى', 'ئ' -> sb.append('ی')
                'ك' -> sb.append('ک')
                'آ', 'أ', 'إ', 'ٱ' -> sb.append('ا')
                'ؤ' -> sb.append('و')
                'ة' -> sb.append('ه')
                'ۀ' -> sb.append('ه')
                else -> sb.append(ch)
            }
        }
        return DIACRITICS_REGEX
            .replace(sb.toString(), "")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
            .lowercase()
    }

    fun compact(input: String): String = normalize(input).replace(" ", "")

    fun matches(candidate: String, query: String): Boolean {
        val normQuery = normalize(query)
        if (normQuery.isEmpty()) return true
        val normCandidate = normalize(candidate)
        if (normCandidate.contains(normQuery)) return true
        val compactQuery = normQuery.replace(" ", "")
        return compactQuery.isNotEmpty() && normCandidate.replace(" ", "").contains(compactQuery)
    }

    fun toPersianDigits(input: String): String {
        val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        val sb = StringBuilder(input.length)
        for (c in input) {
            if (c in '0'..'9') {
                sb.append(persianDigits[c - '0'])
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    fun Int.fa(): String = toPersianDigits(this.toString())

    fun Double.faScore(): String {
        val formatted = if (this % 1.0 == 0.0) {
            this.toInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", this).trimEnd('0').trimEnd('.')
        }
        return toPersianDigits(formatted).replace('.', '٫')
    }
}
