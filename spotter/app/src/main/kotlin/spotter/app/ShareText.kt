package spotter.app

import spotter.app.today.Today
import spotter.coach.Logged
import spotter.coach.Past
import spotter.coach.PastClass
import spotter.coach.Reading
import spotter.coach.RowLog

/**
 * A class as plain text, for whoever looks after the app to read cold (madCode, 2026-12-05): the
 * board as posted, what Spotter read each line as, what the sheet said and why, the sessions
 * that number rests on, and what was logged. The numbers are the owner's own, so it goes where
 * they send it and nowhere else: Spotter only hands it to Android's share sheet.
 *
 * A board is anyone's typing, and so is the feed's name for a class. Every line written here
 * goes through [line]: one plain line of bounded length, so nothing from outside can pass for
 * a row of its own ("logged: …" after a line break), turn the text around, or run on.
 */
object ShareText {
    /** How many past sessions of a lift are listed under its row: enough to see a trend. */
    private const val SESSIONS = 5

    /** A board line is no longer than this ([spotter.coach.BoardLine.MAX_LENGTH]); a longer one is cut. */
    private const val MAX_LINE = 300

    /**
     * The most the text runs to. A real class is a few thousand characters; a feed gone wrong
     * could make one too big for Android to hand to another app at all.
     */
    internal const val MAX_CHARS = 60_000

    fun of(version: String, today: Today.Showing, past: List<PastClass>): String = buildString {
        line("", "Spotter $version · ${today.title}")
        today.notes.forEach { line("! ", it) }
        appendLine()
        line("", "THE BOARD, AS POSTED")
        today.board.forEach { line("", it) }
        appendLine()
        line("", "THE SHEET")
        var block: String? = null
        val onSheet = today.sheet.rows.mapNotNull { it.reading as? Reading.Known }
        // Not this class's own log, which is "logged" below, nor anything after its day. What
        // the phone logged for another class the same day is listed apart: the sheet counts
        // it only if it was logged before this class began, which the log alone can't say here.
        val earlier = past.filter { it.date < today.date || (it.date == today.date && it.className != today.className && !it.imported) }
        for (row in today.sheet.rows) {
            if (row.block != block) {
                block = row.block
                block?.let { line("== ", it) }
            }
            line("", row.shown)
            // Also the board's words where the line wasn't read: "not sure: … (its words)".
            line("  read as: ", row.readAs?.let { "$it [${row.understood}]" } ?: row.understood)
            line("  sheet: ", today.sheet.glance(row))
            row.why.forEach { line("  why: ", it) }
            row.warnings.forEach { line("  ! ", it) }
            (row.reading as? Reading.Known)?.let { known ->
                Past.lift(known.key, earlier, onSheet).take(SESSIONS).forEach { session ->
                    session.row.logged?.let {
                        line(if (session.date == today.date) "  same day, another class: " else "  before: ", "${session.date} · ${session.row.name} · " + said(it))
                    }
                }
            }
            line("  logged: ", today.logged[row.id]?.let { summary(RowLog.of(it)) } ?: "nothing")
        }
        today.strays.forEach { line("logged, not on this board: ", "${it.line} · " + summary(RowLog.of(it))) }
    }.trimEnd().let { text ->
        if (text.length <= MAX_CHARS) text
        else text.take(MAX_CHARS).let { if (it.last().isHighSurrogate()) it.dropLast(1) else it }.trimEnd() + "\n(cut: this class ran too long to share whole)"
    }

    private fun StringBuilder.line(lead: String, text: String) {
        append(lead)
        appendLine(plain(text))
    }

    // One line: no control or format character (a line break, a right-to-left override), and
    // none of Unicode's own line and paragraph separators, which aren't either of those.
    private fun plain(text: String): String {
        val clean = text.map {
            val type = Character.getType(it).toByte()
            if (it.isISOControl() || type == Character.FORMAT || type == Character.LINE_SEPARATOR || type == Character.PARAGRAPH_SEPARATOR) ' ' else it
        }.joinToString("").trim()
        val cut = clean.take(MAX_LINE)
        return (if (cut.lastOrNull()?.isHighSurrogate() == true) cut.dropLast(1) else cut) + if (clean.length > MAX_LINE) "…" else ""
    }

    private fun said(logged: Logged): String = listOfNotNull(
        logged.load.label,
        (logged.ladder?.let { "ladder ${it.joinToString("/")}" } ?: logged.target?.let { if (it.first == it.last) "${it.first} asked" else "${it.first}-${it.last} asked" } ?: "timed"),
        logged.reps.takeIf { it.isNotEmpty() }?.let { "did " + it.joinToString(",") },
        "felt easy".takeIf { logged.easy },
        "felt hard".takeIf { logged.hard },
        "twinge".takeIf { logged.hurt },
        "had to stop".takeIf { logged.stopped },
        "form broke down".takeIf { logged.formBroke },
    ).joinToString(" · ")
}
