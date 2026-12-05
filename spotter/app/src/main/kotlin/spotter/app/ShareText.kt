package spotter.app

import spotter.app.today.Today
import spotter.coach.Reading
import spotter.coach.RowLog
import spotter.coach.Suggestion

/**
 * A class's sheet as plain text, to send to whoever looks after the app: each board line, what
 * Spotter read it as, and what the sheet said. Two kinds, because the sheet's numbers come from
 * the owner's history and are theirs: [readings] has no figure but the board's own, and can go
 * anywhere; [numbers] adds the sheet's numbers, their reasons and what was logged.
 */
object ShareText {
    fun readings(version: String, today: Today.Showing): String = text(version, today, numbers = false)

    fun numbers(version: String, today: Today.Showing): String = text(version, today, numbers = true)

    private fun text(version: String, today: Today.Showing, numbers: Boolean): String = buildString {
        appendLine("Spotter $version · ${today.title} · " + if (numbers) "with my numbers" else "readings only, no numbers")
        today.sheet.borrowedFrom?.let { appendLine("Borrowed from the $it board.") }
        var block: String? = null
        for (row in today.sheet.rows) {
            if (row.block != block) {
                block = row.block
                block?.let { appendLine(); appendLine("== $it") }
            }
            appendLine(row.shown)
            appendLine("  read as: " + (row.readAs ?: row.understood))
            if (numbers) {
                appendLine("  sheet: " + today.sheet.glance(row))
                row.why.forEach { appendLine("  why: $it") }
                row.warnings.forEach { appendLine("  ! $it") }
                today.logged[row.id]?.let { appendLine("  logged: " + summary(RowLog.of(it))) }
            } else {
                // The kind of answer, never the figure: "a number (same)", "go light".
                val said = when (row.suggestion) {
                    is Suggestion.Weight -> "a number" + row.caption?.let { " ($it)" }.orEmpty()
                    else -> row.headline
                }
                appendLine("  sheet: $said")
                // A warning that quotes a weight ("it twinged last time at …") stays out.
                row.warnings.filter { w -> w.none(Char::isDigit) }.forEach { appendLine("  ! $it") }
                if (row.suggestion is Suggestion.NoNumber && row.reading is Reading.Known) {
                    (row.suggestion as Suggestion.NoNumber).reason.takeIf { r -> r.none(Char::isDigit) }?.let { appendLine("  why: $it") }
                }
            }
        }
        if (numbers) today.strays.forEach { appendLine("logged, not on this board: ${it.line} · " + summary(RowLog.of(it))) }
    }.trimEnd()
}
