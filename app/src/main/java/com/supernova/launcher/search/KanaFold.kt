package com.supernova.launcher.search

import java.text.Normalizer

// Japanese text as one spelling for search: katakana reads as hiragana, and
// half-width kana and full-width letters as their usual width, so "かめら"
// and "ｶﾒﾗ" both find カメラ.
internal object KanaFold {

    fun fold(text: String): FoldedText {
        val folded = StringBuilder(text.length)
        // Half-width "ｶﾞ" is two characters but folds to one.
        val offsets = ArrayList<Int>(text.length + 1)
        var i = 0
        while (i < text.length) {
            offsets.add(i)
            val voiced = voicedPair(text, i)
            folded.append(hiragana(voiced ?: usualWidth(text.substring(i, i + 1))[0]))
            i += if (voiced != null) 2 else 1
        }
        offsets.add(text.length)
        return FoldedText(folded.toString(), offsets)
    }

    // The one kana a half-width kana and the voice mark after it make.
    private fun voicedPair(text: String, at: Int): Char? {
        val mark = text.getOrNull(at + 1)
        return if (mark != null && mark in VOICE_MARKS) usualWidth(text.substring(at, at + 2)).singleOrNull() else null
    }

    private fun usualWidth(text: String): String =
        if (text[0] in OTHER_WIDTH || text[0] == WIDE_SPACE) Normalizer.normalize(text, Normalizer.Form.NFKC) else text

    private fun hiragana(c: Char): Char = if (c in KATAKANA) c - KANA_GAP else c

    // Full-width ASCII, then half-width kana and its voice marks.
    private val OTHER_WIDTH = '\uFF01'..'\uFF9F'
    private val VOICE_MARKS = '\uFF9E'..'\uFF9F'
    private const val WIDE_SPACE = '\u3000'
    private val KATAKANA = 'ァ'..'ヶ'
    private const val KANA_GAP = 'ァ' - 'ぁ'
}
