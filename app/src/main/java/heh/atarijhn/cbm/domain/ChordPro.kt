package heh.atarijhn.cbm.domain

/** A run of lyrics, optionally with a chord drawn above its first letter. */
data class ChordSegment(val chord: String?, val lyric: String)

/**
 * Chords are written inline in brackets, right before the word they sit over:
 *   [C]Afa nwng [F]angkhou [G]manw
 */
object ChordPro {
    private val ChordRegex = Regex("\\[([^\\[\\]]{1,12})]")

    fun hasChords(text: String): Boolean = ChordRegex.containsMatchIn(text)

    fun strip(text: String): String = text.replace(ChordRegex, "")

    fun parseLine(line: String): List<ChordSegment> {
        val segments = ArrayList<ChordSegment>()
        var cursor = 0
        var pendingChord: String? = null

        for (match in ChordRegex.findAll(line)) {
            val lyric = line.substring(cursor, match.range.first)
            if (lyric.isNotEmpty() || pendingChord != null) segments += ChordSegment(pendingChord, lyric)
            pendingChord = match.groupValues[1]
            cursor = match.range.last + 1
        }
        val tail = line.substring(cursor)
        if (tail.isNotEmpty() || pendingChord != null) segments += ChordSegment(pendingChord, tail)
        return segments
    }
}