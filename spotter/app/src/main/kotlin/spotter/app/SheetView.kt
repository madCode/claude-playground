package spotter.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.Stable
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import spotter.app.today.Today
import spotter.coach.LogDraft
import spotter.coach.JournalEntry
import spotter.coach.RowLog
import spotter.coach.Reading
import spotter.coach.Sheet
import spotter.coach.SheetRow
import spotter.coach.Change
import spotter.coach.Suggestion


/**
 * The middle of the home screen: today's sheet, or why there isn't one. Rows run in the board's
 * order under their blocks, warnings first; a tap on a row shows why its number is what it is.
 */
@Composable
fun TodayView(
    today: Today,
    onAllowCalendar: () -> Unit,
    session: LogSession,
    /** A class already started that can still be logged, after the sheet has moved on. */
    earlier: Today.Showing? = null,
    /** The log is about to take the sheet's place: it starts at its top. */
    onStartLog: () -> Unit = {},
    /** Opens the past sessions a row's number is read from; [hasPast] says whether there are any. */
    onPast: (Reading.Known) -> Unit = {},
    hasPast: (Reading.Known) -> Boolean = { false },
    /** The class as text ([ShareText]), handed to whatever the person shares it with. */
    onShare: ((Today.Showing) -> Unit)? = null,
) {
    val logging = session.showing(earlier, today)
    if (logging != null) {
        // The lines added on the screen are rows of the sheet it shows, and of the one it saves against.
        LogView(logging.with(session.draft.added), session.draft, onChange = { session.draft = it })
        return
    }
    fun start(s: Today.Showing) {
        session.start(s)
        onStartLog()
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Only a class with something to log is worth the top of the screen.
        earlier?.takeIf { it.sheet.rows.any(LogDraft::loggable) || it.strays.isNotEmpty() || it.logged.isNotEmpty() }?.let { EarlierClass(it, session.waiting(it), { session.discard(it) }, onShare?.let { share -> { share(it) } }) { start(it) } }
        TodayBody(today, onAllowCalendar, onPast, hasPast, session, onShare) { start(it) }
    }
}

// First on the screen: the class just done matters more than the next one's sheet until it is logged.
@Composable
private fun EarlierClass(earlier: Today.Showing, waiting: Boolean, onDiscard: () -> Unit, onShare: (() -> Unit)?, onLog: () -> Unit) {
    val logged = earlier.sheet.rows.count { it.id in earlier.logged } + earlier.strays.size
    if (waiting) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onLog,
                colors = ButtonDefaults.buttonColors(containerColor = palette.blue),
                modifier = Modifier.weight(1f, fill = false).heightIn(min = 48.dp),
            ) { Text("Continue logging ${earlier.title}") }
            Quiet("Discard", "Discard what was entered for ${earlier.title}", onDiscard)
        }
    } else if (logged == 0) {
        Column(
            Modifier.fillMaxWidth().background(palette.warnBg, RoundedCornerShape(8.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("${earlier.title} isn't logged yet.", fontSize = 15.sp, color = palette.warn)
            Button(
                onClick = onLog,
                colors = ButtonDefaults.buttonColors(containerColor = palette.blue),
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Log ${earlier.title}" },
            ) { Text("Log it") }
        }
    } else {
        // Logged, and its own sheet gone: this is where it can still be shared from.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onLog, modifier = Modifier.weight(1f, fill = false).heightIn(min = 48.dp)) {
                Text("Change the log for ${earlier.title}")
            }
            if (onShare != null) Quiet("Share", "Share ${earlier.title} as text, with its numbers and what was logged", onShare)
        }
    }
}

@Composable
private fun TodayBody(today: Today, onAllowCalendar: () -> Unit, onPast: (Reading.Known) -> Unit, hasPast: (Reading.Known) -> Boolean, session: LogSession, onShare: ((Today.Showing) -> Unit)?, onLog: (Today.Showing) -> Unit) {
    when (today) {
        // Each a heading: with no sheet it is the one landmark on the tab.
        Today.Loading -> Text("Reading today's board…", fontSize = 17.sp, color = palette.muted, modifier = Modifier.semantics { heading() })
        Today.NeedsCalendar -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Spotter reads your calendar to know which class is next. It reads only the titles and times of entries from two days ago to tomorrow, and keeps nothing.",
                fontSize = 17.sp,
                color = palette.ink,
            )
            Button(
                onClick = onAllowCalendar,
                colors = ButtonDefaults.buttonColors(containerColor = palette.blue),
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Allow the calendar") }
        }
        is Today.Nothing -> Text(today.reason, fontSize = 17.sp, color = palette.ink, modifier = Modifier.semantics { heading() })
        is Today.Showing -> SheetView(today, onPast, hasPast, session.waiting(today), { session.discard(today) }, onShare?.let { share -> { share(today) } }) { onLog(today) }
    }
}

/**
 * Which class's log is on screen, and what has been entered for each class. Saved with the
 * screen, so a half-logged class survives rotation and the app being killed; and kept when the
 * log is closed without saving, so Back or a look at the sheet doesn't lose it. Kept by class
 * (its date and name): one class's rows are never saved under another's date, and opening one
 * class's log leaves what was entered for the other.
 */
@Stable
class LogSession(open: String? = null, kept: Map<String, Kept> = emptyMap()) {
    /** What is entered for a class, and what its log held when it was opened. */
    @Serializable
    data class Kept(val draft: LogDraft, val from: LogDraft)

    private var open by mutableStateOf(open)
    private var kept by mutableStateOf(kept)

    private fun name(s: Today.Showing) = "${s.date} ${s.className}"

    /** What is entered for the class whose log is on screen. */
    var draft: LogDraft
        get() = kept[open]?.draft ?: LogDraft()
        set(value) { open?.let { name -> kept[name]?.let { kept = kept + (name to it.copy(draft = value)) } } }

    /** Opens the log for a class: where it was left, or from what is saved. */
    fun start(s: Today.Showing) {
        if (!waiting(s)) LogDraft.from(s.sheet, s.logged).let { kept = kept + (name(s) to Kept(it, it)) }
        open = name(s)
    }

    /**
     * Whether something was entered for this class and neither saved nor discarded. Against
     * what the log held when it was opened, not what it holds now: a board that changes under
     * a closed log mustn't make it look begun.
     */
    fun waiting(s: Today.Showing) = kept[name(s)]?.let { it.draft != it.from } == true

    /**
     * The class whose log is on screen, if any. The earlier one first: just after a save both
     * can briefly be the same class, and it is the one that carries the fresh log.
     */
    fun showing(earlier: Today.Showing?, today: Today): Today.Showing? =
        listOfNotNull(earlier, today as? Today.Showing).firstOrNull { name(it) == open }

    /** Leaves the log, keeping what was entered. One left untouched has nothing to keep. */
    fun close() {
        open?.let { name -> if (kept[name]?.let { it.draft == it.from } == true) kept = kept - name }
        open = null
    }

    /** Saved or thrown away: nothing is entered for this class. */
    fun discard(s: Today.Showing) {
        if (open == name(s)) open = null
        kept = kept - name(s)
    }

    companion object {
        val saver = listSaver<LogSession, String?>(
            save = { listOf(it.open, Json.encodeToString(it.kept)) },
            restore = { LogSession(it[0], Json.decodeFromString(it[1]!!)) },
        )
    }
}

@Composable
private fun SheetView(today: Today.Showing, onPast: (Reading.Known) -> Unit, hasPast: (Reading.Known) -> Boolean, waiting: Boolean, onDiscard: () -> Unit, onShare: (() -> Unit)?, onLog: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            today.title,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        // What is true of the whole board. A row's own warning is said in its row.
        today.notes.forEach { Note(it) }
        var block: String? = null
        today.sheet.rows.forEachIndexed { i, row ->
            if (row.block != block) {
                block = row.block
                row.block?.let {
                    Text(
                        it.replaceFirstChar { c -> c.uppercase() },
                        fontSize = 14.sp,
                        color = palette.muted,
                        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
                    )
                }
            }
            SheetRowView(i, row, today.sheet, onPast, hasPast, today.logged[row.id])
        }
        // Logged from a line the board no longer has: still part of what was done.
        today.strays.forEach {
            Text("Logged: ${it.line} · " + summary(RowLog.of(it)), fontSize = 14.sp, color = palette.ink, fontWeight = FontWeight.SemiBold)
        }
        // After the rows: at the door the numbers come first, and logging is for after class.
        // Also with nothing to log on this board, when there is something logged to see or clear.
        if (today.sheet.rows.any(LogDraft::loggable) || today.strays.isNotEmpty() || today.logged.isNotEmpty()) {
            val logged = today.sheet.rows.count { it.id in today.logged } + today.strays.size
            val label = if (waiting) "Continue logging" else if (logged == 0) "Log this class" else "Change the log ($logged logged)"
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onLog,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.blue),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(label) }
                // What was entered and not saved is kept until it is saved or thrown away here.
                if (waiting) Quiet("Discard", "Discard what was entered", onDiscard)
            }
        }
        // Last, and quiet: the class as text, for whoever looks after the app. It carries the
        // sheet's numbers and the log, which are the owner's, so the button says so.
        if (onShare != null) Quiet("Share this class", "Share this class as text, with its numbers and what was logged", onShare)
    }
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        fontSize = 15.sp,
        color = palette.warn,
        modifier = Modifier.fillMaxWidth().background(palette.warnBg, RoundedCornerShape(8.dp)).padding(10.dp),
    )
}

@Composable
private fun SheetRowView(index: Int, row: SheetRow, sheet: Sheet, onPast: (Reading.Known) -> Unit, hasPast: (Reading.Known) -> Boolean, logged: JournalEntry? = null) {
    // Survives rotation, so an open "why" stays open.
    var open by rememberSaveable(index, row.shown) { mutableStateOf(false) }
    val weighted = row.suggestion is Suggestion.Weight
    Surface(
        color = palette.card,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = if (open) "hide why" else "show why") { open = !open }
            .semantics { stateDescription = if (open) "why shown" else "why hidden" },
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // The number leads, in a column the eye can run down. As wide as it needs at any
                // font size, and no narrower than the usual "2×30", so the exercises line up.
                // Spoken as one thing, in words, as part of the row: the weight is heard with its
                // exercise, not at a stop of its own.
                Column(Modifier.widthIn(min = 84.dp).clearAndSetSemantics { contentDescription = spoken(row, sheet.glance(row)) }) {
                    Text(
                        row.headline,
                        fontSize = if (weighted) 26.sp else 16.sp,
                        fontWeight = if (weighted) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (weighted) palette.ink else palette.muted,
                    )
                    row.caption?.let {
                        val up = (row.suggestion as? Suggestion.Weight)?.change == Change.UP
                        Text(it, fontSize = 13.sp, color = if (up) palette.up else palette.muted, fontWeight = if (up) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(row.shown, fontSize = 17.sp, color = palette.ink)
                    row.aside?.let { Text(it, fontSize = 13.sp, color = palette.muted) }
                    // After class the sheet stays a while: each row says what was done with it.
                    logged?.let { Text("Logged: " + summary(RowLog.of(it)), fontSize = 14.sp, color = palette.ink, fontWeight = FontWeight.SemiBold) }
                }
                // Says the row opens; the state itself is spoken above.
                Text(if (open) "⌄" else "›", fontSize = 20.sp, color = palette.muted, modifier = Modifier.clearAndSetSemantics { })
            }
            // A row that wasn't read has said so under its headline already.
            if (row.reading is Reading.Known) row.warnings.forEach { Text(it, fontSize = 14.sp, color = palette.warn) }
            if (open) {
                // Not what the row has said already.
                row.why.filter { it != row.aside }.forEach { Text("· $it", fontSize = 15.sp, color = palette.ink) }
                // In plain words, so a misreading of the line can be seen.
                row.readAs?.let { Text("Read as: $it", fontSize = 14.sp, color = palette.muted) }
                // The sessions the number rests on, where there are any.
                (row.reading as? Reading.Known)?.takeIf(hasPast)?.let { known ->
                    OutlinedButton(onClick = { onPast(known) }, modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "${row.shown}: past sessions" }) { Text("Past sessions ›") }
                }
            }
        }
    }
}

// What TalkBack says for the number: words, not "black up-pointing triangle".
internal fun spoken(row: SheetRow, glance: String): String {
    // "Not sure", "go light", "no weight": the row's own two words, not the glance's "?".
    val s = row.suggestion as? Suggestion.Weight ?: return listOfNotNull(row.headline, row.caption).joinToString(", ")
    // An offer, and a count nobody knows, are said by the sentence beside the words.
    val held = when (s.load.count) {
        2 -> "two ${s.load.lb} pound dumbbells"
        1 -> "one ${s.load.lb} pound dumbbell"
        else -> "${s.load.lb} pounds each"
    }
    val change = when (s.change) {
        Change.UP -> "up from last time"
        Change.DOWN -> "down from last time"
        Change.SAME -> "same as last time"
        Change.NEW -> "new"
        Change.EST -> "an estimate"
    }
    return "$held, $change"
}
