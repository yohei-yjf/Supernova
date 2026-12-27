package com.supernova.launcher.search

// Japanese names, found in either kana, by the reading of their kanji
// ("しゃしん" is 写真) and by romaji ("shashin").
object JapaneseSearch : SearchLanguage {

    override fun fold(text: String): FoldedText = KanaFold.fold(text)

    override fun canRead(label: String): Boolean = label.any { it in HIRAGANA || it in KanjiReadings }

    // A list asks about the same query for every label, so the last one is kept.
    @Volatile
    private var lastSpoken: Pair<String, List<String>> = "" to emptyList()

    override fun spoken(query: String): List<String> {
        val last = lastSpoken
        return if (last.first == query) last.second else readingsOf(query).also { lastSpoken = query to it }
    }

    private fun readingsOf(query: String): List<String> = when {
        query.any { it in 'a'..'z' } -> Romaji.toKana(query)
        query.any { it in HIRAGANA } -> listOf(query)
        else -> emptyList()
    }

    override fun endOfSpoken(label: String, at: Int, spoken: String): Int? = Reader(label, spoken).read(at, 0)

    private class Reader(private val label: String, private val spoken: String) {

        fun read(at: Int, from: Int): Int? = when {
            from == spoken.length -> at
            at == label.length -> null
            else -> asWritten(at, from) ?: KanjiReadings.at(label, at).firstNotNullOfOrNull { (written, reading) ->
                if (says(reading, at, from)) {
                    read(at + written.length, minOf(from + reading.length, spoken.length))
                } else {
                    null
                }
            }
        }

        private fun asWritten(at: Int, from: Int): Int? =
            if (label[at] == spoken[from]) read(at + 1, from + 1) else null

        private fun says(reading: String, at: Int, from: Int): Boolean =
            (0 until minOf(reading.length, spoken.length - from)).all { i ->
                val said = spoken[from + i]
                said == reading[i] || when (i) {
                    // 紙 is かみ, but がみ in 壁紙.
                    0 -> at > 0 && label[at - 1] in KanjiReadings && UNVOICED[said] == reading[i]
                    // 学 is がく, but がっ in 学校.
                    reading.lastIndex -> said == 'っ' && reading[i] in CLIPPED
                    else -> false
                }
            }
    }

    // With the long vowel mark, which stands outside the kana proper.
    private val HIRAGANA = ('ぁ'..'ゖ') + 'ー'
    private const val CLIPPED = "つくちき"
    private const val VOICED = "がぎぐげござじずぜぞだぢづでどばびぶべぼぱぴぷぺぽ"
    private const val PLAIN = "かきくけこさしすせそたちつてとはひふへほはひふへほ"
    private val UNVOICED: Map<Char, Char> = VOICED.zip(PLAIN).toMap()
}
