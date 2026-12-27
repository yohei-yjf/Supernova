package com.supernova.launcher.search

// What one language adds to AppMatcher: spellings to treat as the same, and
// names found by how they are said. AppMatcher knows no language itself; a
// new one implements this and joins SearchLanguages.all.
interface SearchLanguage {

    // Text with this language's equivalent spellings made one. Already lower
    // case; text in other languages must come back unchanged.
    fun fold(text: String): FoldedText

    // Whether the label is worth trying spoken queries on. Cheap: it runs on
    // every label for every keystroke.
    fun canRead(label: String): Boolean

    // What a folded query may be saying, for endOfSpoken; empty when it can't
    // be this language.
    fun spoken(query: String): List<String>

    // Where in the label `spoken`, read from `at`, ends (exclusive); null when
    // the label doesn't read that way. It may stop partway through a
    // character's reading, as it does while being typed.
    fun endOfSpoken(label: String, at: Int, spoken: String): Int?
}

object SearchLanguages {

    val all: List<SearchLanguage> = listOf(JapaneseSearch)

    fun fold(text: String): FoldedText =
        all.fold(FoldedText(text, (0..text.length).toList())) { folded, language ->
            val next = language.fold(folded.text)
            FoldedText(next.text, next.offsets.map { folded.offsets[it] })
        }
}

// offsets: where each folded character starts in the original, plus the
// original's end, as folding may join characters.
class FoldedText(val text: String, val offsets: List<Int>) {
    fun original(range: IntRange): IntRange = offsets[range.first] until offsets[range.last + 1]
}
