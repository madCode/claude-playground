package spotter.app.today

import spotter.coach.Identity
import spotter.coach.Journal
import spotter.coach.JournalEntry
import spotter.coach.Logged
import spotter.coach.Logging
import spotter.coach.Rules
import spotter.coach.Sheet
import spotter.coach.SheetRow
import spotter.coach.TodaysBoard
import spotter.coach.Vocabulary
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What the home screen shows in its middle. */
sealed interface Today {
    data object Loading : Today

    /** Spotter may not read the calendar, so it doesn't know which class is next. */
    data object NeedsCalendar : Today

    /** Nothing to show, and why, in a sentence. */
    data class Nothing(val reason: String, /** No class today or tomorrow: nothing is coming to get ready for. */ val noClass: Boolean = false) : Today

    /**
     * The sheet for the next class. [title] names the class and when ("2G · Sat 22 Nov · 9:50");
     * [notes] say what the person must know about the board before trusting it: borrowed from
     * the other format, or an earlier day's because today's couldn't be fetched.
     */
    data class Showing(
        val title: String,
        val notes: List<String>,
        val sheet: Sheet,
        /** The class, as its log is kept. */
        val date: LocalDate,
        val className: String,
        /** What is logged for this class already, by sheet row. */
        val logged: Map<String, JournalEntry> = emptyMap(),
        /** Logged for this class from rows no longer on the board. */
        val strays: List<JournalEntry> = emptyList(),
        /**
         * A row for a line typed on the Log screen ([Sheet.added]), from the history the sheet
         * was made from. Null when the line isn't an exercise line.
         */
        val read: (id: String, typed: String) -> SheetRow? = { _, _ -> null },
        /** The board's lines as posted, headings and all, for sharing the class as text. */
        val board: List<String> = emptyList(),
    ) : Today {
        /** With the draft's added lines as rows after the sheet's own, for the Log screen and its save. */
        fun with(added: Map<String, String>): Showing {
            val have = sheet.rows.map { it.id }.toSet()
            val rows = added.filterKeys { it !in have }.mapNotNull { (id, typed) -> read(id, typed) }
            return if (rows.isEmpty()) this else copy(sheet = sheet.copy(rows = sheet.rows + rows))
        }
    }

    companion object {
        private val day = DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK)
        private val time = DateTimeFormatter.ofPattern("H:mm", Locale.UK)

        /**
         * The screen's state from the whole event log. The sheet's numbers come from before this
         * class, so logging it shows what was done, not next time's number in its place.
         */
        fun of(
            chosen: TodaysBoard, entries: List<JournalEntry>, identity: Identity, vocabulary: Vocabulary,
            /** History from elsewhere ([spotter.app.history.HistoryPick.beside]), read with the log's. */
            imported: List<Logged> = emptyList(),
            zone: ZoneId = ZoneId.systemDefault(),
        ): Today {
            val lines = chosen as? TodaysBoard.Lines ?: return from(chosen, emptyList(), identity)
            val date = lines.booked.date
            val name = className(lines)
            // A row of another class the same day counts only when it was first logged before
            // this class started: a morning class's sheet mustn't read the evening's log as its
            // history, nor a row of the morning's logged after the evening class began, which
            // this sheet never showed. The log doesn't keep a class's start, but nothing is
            // logged before its class. A later correction of a row belongs with the row.
            val start = lines.booked.start?.atZone(zone)?.toInstant()?.toEpochMilli()
            val firstLogged = mutableMapOf<Long, Long>()
            entries.filter { it.id > 0 }.sortedBy { it.id }.forEach { e ->
                (if (e.kind == JournalEntry.Kind.LOGGED) e.at else firstLogged[e.target])?.let { firstLogged[e.id] = it }
            }
            val before = entries.filter {
                it.date < date || (it.date == date && it.className != name && (start == null || (firstLogged[it.id] ?: Long.MAX_VALUE) < start))
            }
            // By date, the imported rows first within a day: what was logged here is the later word.
            val history = (imported.filter { it.date < date } + Journal.history(before, vocabulary)).sortedBy { it.date }
            return from(chosen, history, identity, entries)
        }

        private fun className(lines: TodaysBoard.Lines) = lines.booked.logName

        /**
         * What to show once the [kept] board has been looked for and before the fetch returns:
         * the kept one when there is one. Without one, what is [showing] stays, unless it is a
         * class since logged: what is on screen was made before the save, so it would sit
         * there with its log missing for as long as the fetch takes, looking as though the
         * save was lost.
         */
        fun afterKept(showing: Today, kept: Today?, logged: Set<Pair<LocalDate, String>>): Today = when {
            kept != null -> kept
            showing is Showing && (showing.date to showing.className) in logged -> Loading
            else -> showing
        }

        /** The classes with anything logged, as [spotter.coach.Booking.next] takes them. */
        fun loggedClasses(entries: List<JournalEntry>): Set<Pair<LocalDate, String>> =
            Journal.live(entries).map { it.date to it.className }.toSet()

        /**
         * The screen's state for the board [chosen], with the sheet made from [log]; the class's
         * own events are picked from [entries] and set against the sheet's rows.
         */
        fun from(chosen: TodaysBoard, log: List<Logged>, identity: Identity, entries: List<JournalEntry> = emptyList()): Today = when (chosen) {
            is TodaysBoard.Nothing -> Nothing(chosen.reason.replaceFirstChar { it.uppercase() } + ".", chosen.noClass)
            is TodaysBoard.Lines -> {
                val booked = chosen.booked
                val title = listOfNotNull(booked.tag, booked.date.format(day), booked.start?.format(time)).joinToString(" · ")
                val notes = listOfNotNull(
                    chosen.staleFrom?.let { "This is the board from ${it.format(day)}: the one for ${booked.date.format(day)} couldn't be fetched." },
                    chosen.borrowedFrom?.let { "No ${booked.tag} board yet, so this is the $it board. Leave rows that aren't in your class." },
                )
                // One day for every row, typed or from the board, so they agree on what is stale.
                val rules = Rules(today = booked.date)
                val board = Sheet.make(chosen.lines, log, identity, chosen.borrowedFrom, rules)
                val name = className(chosen)
                // What the person added and logged is a row again, built from its own entry.
                val added = Journal.live(entries)
                    .filter { it.date == booked.date && it.className == name && Sheet.isAdded(it.row) }
                    .mapNotNull { Sheet.added(it.row, it.line, log, identity, rules) }
                    .distinctBy { it.id }
                val sheet = board.copy(rows = board.rows + added)
                val logged = Logging.logged(sheet, entries, booked.date, name)
                Showing(title, notes, sheet, booked.date, name, logged.byRow, logged.strays, { id, typed -> Sheet.added(id, typed, log, identity, rules) }, chosen.lines)
            }
        }
    }
}
