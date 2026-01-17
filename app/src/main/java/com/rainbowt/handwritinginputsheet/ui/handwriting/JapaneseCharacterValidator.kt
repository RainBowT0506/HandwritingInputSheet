package com.rainbowt.handwritinginputsheet.ui.handwriting

object JapaneseCharacterValidator {
    /**
     * Filters the input string to retain only valid Japanese characters.
     * Valid characters include:
     * - Hiragana (U+3040 - U+309F)
     * - Katakana (U+30A0 - U+30FF)
     * - CJK Unified Ideographs (Kanji) (U+4E00 - U+9FFF)
     *
     * @param input The raw recognition result.
     * @return A string containing only the valid Japanese characters from the input.
     */
    fun validate(input: String): String {
        return input.filter { c ->
            isHiragana(c) || isKatakana(c) || isKanji(c)
        }
    }

    private fun isHiragana(c: Char): Boolean {
        return c in '\u3040'..'\u309F'
    }

    private fun isKatakana(c: Char): Boolean {
        return c in '\u30A0'..'\u30FF'
    }

    private fun isKanji(c: Char): Boolean {
        return c in '\u4E00'..'\u9FFF'
    }
}
