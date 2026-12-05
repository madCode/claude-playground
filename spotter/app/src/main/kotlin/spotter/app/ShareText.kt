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

    fun of(version: String, today: Today.Showing, past: List<PastClass>): String = buildString {
        appendLine("Spotter $version · ${today.title}")
        today.notes.forEach { appendLine("! $it") }
        appendLine()
        appendLine("THE BOARD, AS POSTED")
        today.board.forEach { appendLine(it) }
        appendLine()
        appendLine("THE SHEET")
        var block: String? = null
        val onSheet = today.sheet.rows.mapNotNull { it.reading as? Reading.Known }
        for (row in today.sheet.rows) {
            if (row.block != block) {
                block = row.block
                block?.let { appendLine("== $it") }
            }
            appendLine(row.shown)
            appendLine("  read as: " + (row.readAs?.let { "$it [${row.understood}]" } ?: row.understood))
            appendLine("  sheet: " + today.sheet.glance(row))
            row.why.forEach { appendLine("  why: $it") }
            row.warnings.forEach { appendLine("  ! $it") }
            (row.reading as? Reading.Known)?.let { known ->
                Past.lift(known.key, past, onSheet).filter { it.date < today.date }.take(SESSIONS).forEach { session ->
                    session.row.logged?.let { appendLine("  before: ${session.date} · ${session.row.name} · " + said(it)) }
                }
            }
            appendLine("  logged: " + (today.logged[row.id]?.let { summary(RowLog.of(it)) } ?: "nothing"))
        }
        today.strays.forEach { appendLine("logged, not on this board: ${it.line} · " + summary(RowLog.of(it))) }
    }.trimEnd()

    private fun said(logged: Logged): String = listOfNotNull(
        logged.load.label,
        (logged.ladder?.let { "ladder ${it.joinToString("/")}" } ?: logged.target?.let { if (it.first == it.last) "${it.first} asked" else "${it.first}-${it.last} asked" }),
        logged.reps.takeIf { it.isNotEmpty() }?.let { "did " + it.joinToString(",") },
        "felt easy".takeIf { logged.easy },
        "felt hard".takeIf { logged.hard },
        "twinge".takeIf { logged.hurt },
        "had to stop".takeIf { logged.stopped },
        "form broke".takeIf { logged.formBroke },
    ).joinToString(" · ")
}
