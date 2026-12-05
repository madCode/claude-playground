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
        appendLine("Spotter $version · ${today.title}")
        today.notes.forEach { appendLine("! $it") }
        appendLine()
        appendLine("THE BOARD, AS POSTED")
        today.board.forEach { appendLine(plain(it)) }
        appendLine()
        appendLine("THE SHEET")
        var block: String? = null
        val onSheet = today.sheet.rows.mapNotNull { it.reading as? Reading.Known }
        // The class's own log is what was logged, not a session its number rests on; another
        // class of the same day may be one.
        val earlier = past.filterNot { it.date == today.date && it.className == today.className }.filter { it.date <= today.date }
        for (row in today.sheet.rows) {
            if (row.block != block) {
                block = row.block
                block?.let { appendLine("== $it") }
            }
            appendLine(plain(row.shown))
            // Also the board's words where the line wasn't read: "not sure: … (its words)".
            appendLine("  read as: " + plain(row.readAs?.let { "$it [${row.understood}]" } ?: row.understood))
            appendLine("  sheet: " + today.sheet.glance(row))
            row.why.forEach { appendLine("  why: " + plain(it)) }
            row.warnings.forEach { appendLine("  ! " + plain(it)) }
            (row.reading as? Reading.Known)?.let { known ->
                Past.lift(known.key, earlier, onSheet).take(SESSIONS).forEach { session ->
                    session.row.logged?.let { appendLine("  before: ${session.date} · ${plain(session.row.name)} · " + said(it)) }
                }
            }
            appendLine("  logged: " + (today.logged[row.id]?.let { summary(RowLog.of(it)) } ?: "nothing"))
        }
        today.strays.forEach { appendLine("logged, not on this board: ${plain(it.line)} · " + summary(RowLog.of(it))) }
    }.trimEnd().let { if (it.length > MAX_CHARS) it.take(MAX_CHARS).trimEnd() + "\n(cut: this class ran too long to share whole)" else it }

    // A board is anyone's typing: one line of plain text, so a line can't pass for a row of
    // its own ("logged: …" on a new line), turn the text around, or run on without end.
    private fun plain(text: String): String {
        val clean = text.map { if (it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt()) ' ' else it }.joinToString("").trim()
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
