package spotter.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import spotter.app.today.Today
import spotter.coach.BoardLine
import spotter.coach.Count
import spotter.coach.JournalEntry
import spotter.coach.LogDraft
import spotter.coach.Rack
import spotter.coach.Reading
import spotter.coach.RowLog
import spotter.coach.Scheme
import spotter.coach.SheetRow


/**
 * Logging a class: the sheet's rows in board order, each "✓ as listed" or "changed" (the heaviest
 * dumbbell and the reps), with how it felt one tap away. Rows left alone stay unlogged.
 */
@Composable
fun LogView(today: Today.Showing, draft: LogDraft, onChange: (LogDraft) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Log · ${today.title}",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        Text("Leave a row alone if it wasn't done.", fontSize = 15.sp, color = palette.muted)
        // One rack at a time: it closes itself when another row is ticked or opened (madCode,
        // 2026-12-02), and the row then says what was picked beside its name.
        var openRow by rememberSaveable { mutableStateOf<String?>(null) }
        // A rack closing above the row just tapped would pull that row, and the thumb's next
        // tap, up the screen by its height: the page is scrolled back by as much, so the row
        // stays where it was tapped.
        val page = LocalPageScroll.current
        val heights = remember { mutableMapOf<String, Int>() }
        var closing by remember { mutableStateOf<Pair<String, Int>?>(null) }
        val order = today.sheet.rows.map { it.id }
        fun leaveFor(row: String) {
            val was = openRow?.takeIf { it != row } ?: return
            closing = if (order.indexOf(was) < order.indexOf(row)) heights[was]?.let { was to it } else null
            openRow = null
        }
        var block: String? = null
        today.sheet.rows.forEach { row ->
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
            // Keyed, so that removing a row doesn't hand its open rack to the row below.
            key(row.id) {
                LogRowView(
                    row, today.sheet.glance(row), draft.rows[row.id],
                    open = openRow == row.id,
                    // A row closes only its own rack here; another's goes through leaveFor.
                    onOpen = { if (it) { leaveFor(row.id); openRow = row.id } else if (openRow == row.id) openRow = null },
                    onHeight = { now ->
                        closing?.let { (id, was) ->
                            if (id == row.id) {
                                closing = null
                                if (now < was) page?.dispatchRawDelta((now - was).toFloat())
                            }
                        }
                        heights[row.id] = now
                    },
                    // Only a line added on this screen and not yet saved: a saved one is cleared.
                    onRemove = if (row.id in draft.added) ({ onChange(draft.removing(row.id)) }) else null,
                ) {
                    leaveFor(row.id)
                    onChange(draft.with(row.id, it))
                }
            }
        }
        AddExercise(today, draft, onChange)
        if (today.strays.isNotEmpty()) {
            Text(
                "Logged, but not on this board",
                fontSize = 14.sp,
                color = palette.muted,
                modifier = Modifier.padding(top = 8.dp).semantics { heading() },
            )
            Text("The board changed after you logged these. They still count unless you clear them.", fontSize = 15.sp, color = palette.muted)
            today.strays.forEachIndexed { i, stray ->
                val cleared = stray.id in draft.cleared
                // Said apart from a board row with the same words, and from a twin beside it.
                val twins = today.strays.count { it.line == stray.line }
                val nth = if (twins > 1) " ${today.strays.take(i + 1).count { it.line == stray.line }} of $twins" else ""
                StrayView(stray, cleared, "${stray.line}, not on this board$nth: clear") { onChange(draft.copy(cleared = if (cleared) draft.cleared - stray.id else draft.cleared + stray.id)) }
            }
        }
    }
}

/**
 * Save, in reach however long the class is, with how far along the log is; and a way out that
 * keeps what was entered.
 */
@Composable
fun LogBar(today: Today.Showing, draft: LogDraft, onSave: () -> Unit, onClose: () -> Unit) {
    val of = today.sheet.rows.count { LogDraft.loggable(it) || it.id in draft.rows }
    val done = today.sheet.rows.count { it.id in draft.rows }
    Surface(color = palette.card, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(containerColor = palette.blue),
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Save") }
            // Short, and on one line: at the largest text on a narrow phone it has little room.
            Text(
                "$done of $of", fontSize = 15.sp, color = palette.muted, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).semantics { contentDescription = "$done of $of rows logged" },
            )
            Quiet("Close", "Close the log, keeping what was entered", onClose)
        }
    }
}

/**
 * An exercise the board missed, typed as the board would have written it and read the same way:
 * a line Spotter can't name in full, or one with no weight, isn't added, and says why.
 */
@Composable
private fun AddExercise(today: Today.Showing, draft: LogDraft, onChange: (LogDraft) -> Unit) {
    var typed by rememberSaveable { mutableStateOf("") }
    var refused by rememberSaveable { mutableStateOf<String?>(null) }
    val keyboard = LocalSoftwareKeyboardController.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
        Text("Did one the board missed?", fontSize = 15.sp, color = palette.muted)
        fun add() {
            if (typed.isBlank()) return
            val next = draft.adding(typed.trim(), today.sheet, System.currentTimeMillis())
            val row = next.added.entries.last().let { (id, line) -> today.read(id, line) }
            refused = when {
                // A line with no reps or time is refused too: logged, it would read as a timed
                // set and say nothing to a counted row.
                row == null || row.line.scheme == null -> "That doesn't read as an exercise. Start with the reps, as the board does: 8 x chest press."
                row.reading is Reading.NotSure -> "Spotter isn't sure what that is (${row.understood.removePrefix("not sure: ")}), so it can't be logged yet."
                // A slip of the thumb ("800 x"): logged, it would leave the next sheet with no number.
                (listOfNotNull(row.target?.first, row.target?.last) + (row.line.scheme as? Scheme.Ladder)?.perSide().orEmpty()).any { it !in 1..MAX_REPS } -> "That many reps doesn't look right. Check the number and add it again."
                else -> null
            }
            if (refused == null) {
                typed = ""
                onChange(next)
                // Out of the way of the new row, which is above the field.
                keyboard?.hide()
            }
        }
        OutlinedTextField(
            value = typed,
            // A board line is never longer; nothing is read until "Add".
            onValueChange = { typed = it.take(BoardLine.MAX_LENGTH).replace("\n", " "); refused = null },
            label = { Text("Exercise, as the board says it") },
            placeholder = { Text("8 x chest press") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { add() }),
            modifier = Modifier.fillMaxWidth(),
        )
        refused?.let {
            Text(it, fontSize = 15.sp, color = palette.ink, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
        OutlinedButton(onClick = ::add, enabled = typed.isNotBlank(), modifier = Modifier.heightIn(min = 48.dp)) { Text("Add an exercise") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogRowView(row: SheetRow, glance: String, log: RowLog?, open: Boolean, onOpen: (Boolean) -> Unit, onHeight: (Int) -> Unit, onRemove: (() -> Unit)?, onChange: (RowLog?) -> Unit) {
    val counts = LogDraft.counts(row)
    // On a range, as listed at whichever of its counts was tapped.
    val asListed = LogDraft.asListed(row)?.let { listed -> log?.reps?.takeIf { counts?.contains(it) == true }?.let { listed.copy(reps = it) } ?: listed }
    // As listed still, when all that was added is how many dumbbells the sheet didn't know, or
    // that it felt easy: the weight and the reps are the sheet's.
    // On a row with no weight the word beside the tick is "felt hard": there is nothing to raise.
    val bare = LogDraft.bare(row)
    // Not the other word: "felt easy" said of a push-up in its rack isn't the tick's to show.
    val plain = log?.copy(easy = if (bare) log.easy else false, hard = if (bare) false else log.hard)
    // Where the count is the person's to say, theirs stands over the lift's usual number: a
    // row ticked again, or told "one" after the tick, is still as listed.
    val free = LogDraft.asks(row)
    fun said(listed: RowLog) = if (free) log?.count ?: listed.count else listed.count
    val listed = plain != null && asListed != null &&
        (plain == asListed || (free && plain.copy(count = asListed.count) == asListed))
    // The rack opens under the button, which on a row low on the screen is off its bottom:
    // the tap that opens it brings the row into view. The whole row, so that where it is
    // taller than the screen its name and the button stay on show and the rack runs off the
    // bottom. Not a rack that is open when the log is.
    var opened by remember { mutableStateOf(false) }
    val rack = remember { BringIntoViewRequester() }
    // Two frames on: a rack closing above on the same tap has by then moved this row, and the
    // page has been scrolled to hold it.
    LaunchedEffect(opened) { if (opened) { withFrameNanos {}; withFrameNanos {}; rack.bringIntoView(); opened = false } }
    Surface(color = palette.card, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().bringIntoViewRequester(rack).onSizeChanged { onHeight(it.height) }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(row.shown, fontSize = 17.sp, color = palette.ink, modifier = Modifier.weight(1f))
                // Logged, the sheet's number gives way to what was held, in bold: the record of
                // a row ticked as listed, which adds no line of its own and so keeps its height.
                // Over the sheet's own words, which keep their room: a hint that wraps to three
                // lines mustn't give two of them back when the row is ticked.
                Box(contentAlignment = Alignment.CenterEnd) {
                    Text(
                        glance, fontSize = 15.sp, color = palette.muted, textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(max = 150.dp).then(if (log == null) Modifier else Modifier.alpha(0f).clearAndSetSemantics {}),
                    )
                    if (log != null) Text(
                        held(log), fontSize = 15.sp, color = palette.ink, fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(max = 150.dp).semantics { contentDescription = "${row.shown}, logged: ${held(log)}" },
                    )
                }
            }
            if (!LogDraft.loggable(row)) {
                Text(if (row.reading is Reading.NotSure) "Not read, so not logged here" else "No weight to log", fontSize = 14.sp, color = palette.muted)
                // Logged when the line still read: it counts until cleared, so it is shown.
                if (log != null) {
                    Text("Logged: " + summary(log), fontSize = 15.sp, color = palette.ink, fontWeight = FontWeight.SemiBold)
                    Quiet("Clear", "${row.shown}: clear") { onChange(null) }
                }
                return@Column
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // A range has no tick: a button for each count, so the reps saved are ones that were seen.
                counts?.forEach { reps ->
                    val label = LogDraft.countLabel(row, reps)
                    Choice(label, log?.reps == reps, "${row.shown}: did $label") {
                        // On a row being changed it is that set's reps: the weight picked and
                        // what was said about it stay. Otherwise it was done at the sheet's weight.
                        if (log != null && !listed) onChange(log.copy(reps = reps))
                        // Tapped again, the count as listed is taken back. With the rack open
                        // it closes the rack and keeps the log, as the tick does.
                        else if (listed && log?.reps == reps) { if (open) onOpen(false) else onChange(null) }
                        else if (bare) onChange(asListed!!.copy(reps = reps, hard = listed && log?.hard == true))
                        else onChange(asListed!!.copy(reps = reps, count = said(asListed), easy = listed && log?.easy == true))
                    }
                }
                if (asListed != null && counts == null) {
                    Choice("✓ as listed", listed, "${row.shown}: done as listed") {
                        onOpen(false)
                        // A second tap takes the tick back: it is what "Clear" was on such a row.
                        // With the rack open it says "as listed after all": the rack goes and
                        // a row already as listed stays as it is.
                        if (!listed) onChange(if (bare) asListed else asListed.copy(count = said(asListed)))
                        else if (!open) onChange(null)
                    }
                }
                // Opens the rack, and closes it again. Nothing is logged until a weight is picked,
                // so it is filled by what is logged, like every choice here, not by being open.
                // Where the sheet has no weight to tick, picking one is all there is to do.
                // Whether the rack is open is said to TalkBack as expanded or collapsed.
                val pick = asListed == null
                Choice(if (pick) "Pick weight" else "Changed", log != null && !listed, "${row.shown}: ${if (pick) "pick a weight" else "changed"}", expanded = open) { opened = !open; onOpen(!open) }
                // One tap beside the tick: it is what lets a weight go up after one session.
                // Its room is kept on a row not yet ticked, so the tick doesn't push it onto a
                // line of its own and the rows below down the screen.
                if (asListed != null && !open && (log == null || listed)) {
                    if (bare) Flag(row, "Felt hard", log?.hard == true, shown = listed) { onChange(log!!.copy(hard = it)) }
                    else Flag(row, "Felt easy", log?.easy == true, shown = listed) { onChange(log!!.copy(easy = it)) }
                }
                // A ticked row is cleared by its tick; a changed one has no such button.
                if (log != null && !listed) {
                    Quiet("Clear", "${row.shown}: clear") { onOpen(false); onChange(null) }
                }
                if (onRemove != null) {
                    Quiet("Remove", "${row.shown}: remove", onRemove)
                }
            }
            if (open) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Editor(row, log, onChange)
                // What can be said of the set (an easier version, fewer reps) is there as soon as
                // "Changed" is (madCode, 2026-11-29), not only once a weight is picked. Said first,
                // it is said of the row as listed; where the sheet lists no weight, of the row done
                // with nothing held. A weight picked after keeps it.
                Details(row, log ?: asListed ?: RowLog(RowLog.NOTHING, null, LogDraft.picked(row, Rack.dumbbells.first()).reps), onChange)
            }
            // Under what was just tapped, not over it: the question appearing mustn't move the
            // stepper or the flags out from under the thumb.
            // Asked whenever it isn't known, ticked or changed. Where the lift has a usual
            // number it is chosen already, and stays on show to be changed in one tap.
            val guessed = LogDraft.guessed(row)
            // Only of something held: a push-up ticked as listed has no dumbbells to count.
            if (log != null && log.held && (open || log.count == null || guessed)) {
                // A typed weight may be a kettlebell: the count is asked the same, in its words.
                val bells = log.lb in Rack.dumbbells
                if (log.count == null || guessed) Text(if (bells) "One dumbbell or two?" else "One weight or two?", fontSize = 15.sp, color = palette.ink)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Choice(if (bells) "One dumbbell" else "One", log.count == 1, "${row.shown}: one ${if (bells) "dumbbell" else "of that weight"}") { onChange(log.copy(count = 1)) }
                    Choice("Two", log.count == 2, "${row.shown}: two ${if (bells) "dumbbells" else "of that weight"}") { onChange(log.copy(count = 2)) }
                }
            }
            // Last, so the first pick doesn't move the rack under the thumb.
            // Only of a changed row, which has more to say than its weight; a ticked one doesn't grow.
            log?.takeIf { !listed }?.let { Text("Logged: " + summary(it), fontSize = 15.sp, color = palette.ink, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun StrayView(stray: JournalEntry, cleared: Boolean, spoken: String, onToggle: () -> Unit) {
    Surface(color = palette.card, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stray.line, fontSize = 17.sp, color = palette.ink)
            Text(
                if (cleared) "Removed when you save." else "Logged: " + summary(RowLog.of(stray)),
                fontSize = 15.sp,
                color = palette.ink,
                fontWeight = FontWeight.SemiBold,
            )
            Choice("Clear", cleared, spoken, onClick = onToggle)
        }
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, spoken: String, expanded: Boolean? = null, onClick: () -> Unit) {
    // One button whose look changes, not two swapped: TalkBack keeps its place on a tap, and
    // hears "selected" as a state.
    OutlinedButton(
        onClick = onClick,
        colors = if (selected) ButtonDefaults.buttonColors(containerColor = palette.blue) else ButtonDefaults.outlinedButtonColors(),
        contentPadding = PILL,
        modifier = Modifier.heightIn(min = 48.dp).semantics {
            contentDescription = spoken
            this.selected = selected
            when (expanded) {
                true -> collapse { onClick(); true }
                false -> expand { onClick(); true }
                null -> {}
            }
        },
    ) { Text(label) }
}

// Undoing is rarer than doing: no outline, so it doesn't compete with the choices beside it.
@Composable
internal fun Quiet(label: String, spoken: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = palette.muted),
        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = spoken },
    ) { Text(label) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Editor(row: SheetRow, log: RowLog?, onChange: (RowLog) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val last = row.lastHeld?.let { " Last time: ${it.count?.let { c -> "$c×" }.orEmpty()}${it.lb}." }.orEmpty()
        val rounds = log?.rounds
        if (rounds != null) {
            Text("Each round's dumbbell, lb.$last", fontSize = 15.sp, color = palette.muted)
            // The board's own numbers beside each round; a carried log may have other rounds
            // than this row, and then they go unnumbered.
            val ladder = (row.line.scheme as? Scheme.Ladder)?.takeIf { it.rounds.size == rounds.size }
            val unit = if (ladder?.count == Count.TOTAL) "total" else "reps"
            rounds.forEachIndexed { i, lb ->
                Stepper(
                    "Round ${i + 1}" + ladder?.let { " · ${it.rounds[i]} $unit" }.orEmpty(),
                    "$lb",
                    "${row.shown}: round ${i + 1}, $lb pounds",
                    onDown = Rack.down(lb)?.let { { onChange(log.round(i, it)) } },
                    onUp = Rack.up(lb)?.let { { onChange(log.round(i, it)) } },
                )
            }
            OutlinedButton(
                onClick = { onChange(log.at(log.lb)) },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "${row.shown}: one weight" },
            ) { Text("One weight") }
            return@Column
        }
        Text((if (LogDraft.bare(row)) "If you held a dumbbell, lb." else "Heaviest dumbbell, lb.") + last, fontSize = 15.sp, color = palette.muted)
        // The whole rack, one tap each: thirteen weights are quicker to hit than to step to.
        // A weight for the row. Over one logged with nothing held it is a fresh pick, with the
        // count a pick has, keeping the reps and what was said.
        fun weigh(lb: Int): RowLog = when {
            log == null -> LogDraft.picked(row, lb)
            log.held -> log.at(lb)
            else -> LogDraft.picked(row, lb).copy(reps = log.reps, easy = log.easy, hard = log.hard, hurt = log.hurt, stopped = log.stopped, easier = log.easier)
        }
        val offRack = log != null && log.held && log.lb !in Rack.dumbbells
        var typing by rememberSaveable(row.id) { mutableStateOf(offRack) }
        var typed by rememberSaveable(row.id) { mutableStateOf(if (offRack) "${log!!.lb}" else "") }
        // The keyboard comes up on the tap that asks for the field, not when the field is
        // there because the class was logged at such a weight.
        var asked by remember { mutableStateOf(false) }
        val focus = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        // Narrow keys, as many across as stay wide enough for a thumb: two rows on most phones.
        BoxWithConstraints {
            val fit = ((maxWidth + RACK_GAP) / (48.dp + RACK_GAP)).toInt().coerceIn(1, RACK_ACROSS)
            // Even rows, not full ones and an orphan: thirteen as 5, 5, 3 where 6 would fit.
            val rows = (Rack.dumbbells.size + fit - 1) / fit
            val across = (Rack.dumbbells.size + rows - 1) / rows
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Rack.dumbbells.chunked(across).forEach { some ->
                    Row(horizontalArrangement = Arrangement.spacedBy(RACK_GAP)) {
                        some.forEach { lb ->
                            val picked = log?.lb == lb
                            OutlinedButton(
                                onClick = { typing = false; typed = ""; onChange(weigh(lb)) },
                                colors = if (picked) ButtonDefaults.buttonColors(containerColor = palette.blue) else ButtonDefaults.outlinedButtonColors(),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics {
                                    contentDescription = "${row.shown}: $lb pounds"
                                    selected = picked
                                },
                            ) { Text("$lb", maxLines = 1, softWrap = false) }
                        }
                        repeat(across - some.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        // Something that isn't a dumbbell (a kettlebell at 26 or 53), or a dumbbell the rack
        // here doesn't list: typed, in pounds. Open by itself when that is what is logged.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Done with nothing held, on any row (madCode, 2026-11-29): a squat the board
            // lists with dumbbells, done without. Kept in the log, and no part of what the
            // coach reads.
            Choice("No weight", log != null && !log.held, "${row.shown}: no weight") {
                typing = false; typed = ""
                onChange((log ?: LogDraft.picked(row, Rack.dumbbells.first())).copy(lb = RowLog.NOTHING, count = null, rounds = null))
            }
            // The field opens on a tap, or with a class logged at such a weight; not by itself
            // under the thumb when a flag logs a row as listed at a bell's weight.
            // Filled when such a weight is logged; until then the open field says it was tapped.
            Choice("Other weight", offRack, "${row.shown}: another weight") {
                typing = !typing || offRack
                asked = typing
                if (offRack && typed.isEmpty()) typed = "${log!!.lb}"
            }
        }
        if (typing) {
            // Whole pounds, set with a button: logging as it is typed would log "2" on the
            // way to "26", and again on the way back.
            val lb = typed.toIntOrNull()?.takeIf { it in MIN_TYPED_LB..MAX_TYPED_LB }
            // The keyboard goes once the weight is set: Save and the tabs are under it.
            fun set() { lb?.let { onChange(weigh(it)); keyboard?.hide() } }
            LaunchedEffect(asked) { if (asked) { focus.requestFocus(); asked = false } }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = typed,
                    // A point or a comma is kept so "12.5" is refused, not read as 125.
                    onValueChange = { text -> typed = text.filter { it.isDigit() || it == '.' || it == ',' }.take(5) },
                    label = { Text("Weight, lb") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { set() }),
                    modifier = Modifier.weight(1f, fill = false).widthIn(max = 160.dp).focusRequester(focus).semantics { contentDescription = "${row.shown}: weight in pounds" },
                )
                Button(
                    onClick = ::set,
                    enabled = lb != null && lb != log?.lb,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.blue),
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "${row.shown}: set this weight" },
                ) { Text("Set") }
            }
            if (typed.isNotEmpty() && lb == null) {
                Text("A whole number of pounds, $MIN_TYPED_LB to $MAX_TYPED_LB.", fontSize = 14.sp, color = palette.ink, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
        // Only once a weight is picked: round one starts from it, and the rest copy it.
        val ladder = row.line.scheme as? Scheme.Ladder
        if (ladder != null && log != null && log.held) {
            OutlinedButton(
                onClick = { onChange(log.eachRound(ladder.rounds.size)) },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "${row.shown}: a weight for each round" },
            ) { Text("+ Each round") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Details(row: SheetRow, log: RowLog, onChange: (RowLog) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        log.reps?.let { reps ->
            Stepper(
                "Reps",
                "$reps",
                "${row.shown}: $reps reps",
                onDown = if (reps > 1) ({ onChange(log.copy(reps = reps - 1)) }) else null,
                onUp = if (reps < MAX_REPS) ({ onChange(log.copy(reps = reps + 1)) }) else null,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Flag(row, "Felt easy", log.easy) { onChange(log.copy(easy = it, hard = if (it) false else log.hard)) }
            Flag(row, "Felt hard", log.hard) { onChange(log.copy(hard = it, easy = if (it) false else log.easy)) }
            Flag(row, "Twinge", log.hurt) { onChange(log.copy(hurt = it)) }
            Flag(row, "Had to stop", log.stopped) { onChange(log.copy(stopped = it)) }
            Flag(row, "Easier version", log.easier) { onChange(log.copy(easier = it)) }
        }
    }
}

@Composable
private fun Stepper(label: String, value: String, spoken: String, onDown: (() -> Unit)?, onUp: (() -> Unit)?) {
    // The label above, so the buttons and the number have the row's width at any text size.
    Text(label, fontSize = 15.sp, color = palette.muted)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = { onDown?.invoke() },
            enabled = onDown != null,
            modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "less, $spoken" },
        ) { Text("−", fontSize = 20.sp) }
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.ink, modifier = Modifier.widthIn(min = 72.dp), textAlign = TextAlign.Center)
        OutlinedButton(
            onClick = { onUp?.invoke() },
            enabled = onUp != null,
            modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "more, $spoken" },
        ) { Text("+", fontSize = 20.sp) }
    }
}

// The same pill as a choice, tinted when on: something said about the set, not the set itself.
@Composable
private fun Flag(row: SheetRow, label: String, on: Boolean, shown: Boolean = true, onToggle: (Boolean) -> Unit) {
    if (!shown) {
        // Room only: nothing to see, tap or hear.
        OutlinedButton(onClick = {}, enabled = false, contentPadding = PILL, modifier = Modifier.heightIn(min = 48.dp).alpha(0f).clearAndSetSemantics {}) { Text("✓ $label") }
        return
    }
    OutlinedButton(
        onClick = { onToggle(!on) },
        colors = if (on) ButtonDefaults.outlinedButtonColors(containerColor = palette.tint, contentColor = palette.onTint) else ButtonDefaults.outlinedButtonColors(contentColor = palette.ink),
        contentPadding = PILL,
        modifier = Modifier.heightIn(min = 48.dp).semantics {
            contentDescription = "${row.shown}: ${label.lowercase()}"
            selected = on
        },
    ) {
        // The tick's room is kept when off, so a flag turning on doesn't push its neighbours
        // onto another line.
        Box(contentAlignment = Alignment.Center) {
            Text("✓ $label", color = Color.Transparent, modifier = Modifier.clearAndSetSemantics {})
            Text(if (on) "✓ $label" else label)
        }
    }
}

// Narrower than Material's: the tick, "Changed" and "Felt easy" then share one line on most
// phones, so a row is one line of pills whether ticked or not.
private val PILL = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
private const val RACK_ACROSS = 7
// A hair: at 411dp wide, seven keys of 48dp fit with one dp between and not with two.
private val RACK_GAP = 1.dp
private const val MAX_REPS = 99

/** As the import takes them ([spotter.coach.HistoryImport.MAX_LB]): heavier is a slip of the thumb. */
private const val MAX_TYPED_LB = spotter.coach.HistoryImport.MAX_LB
private val MIN_TYPED_LB = Rack.dumbbells.first()

/** What was held, as the sheet writes a weight. */
internal fun held(log: RowLog): String =
    if (log.held) "${log.count?.let { "$it×" } ?: ""}${log.rounds?.joinToString(" / ") ?: log.lb}" else "no weight"

internal fun summary(log: RowLog): String = listOfNotNull(
    if (log.held) "${log.count?.let { "$it×" } ?: ""}${log.rounds?.joinToString(" / ") ?: log.lb}" else "done",
    log.reps?.let { "$it reps" },
    "felt easy".takeIf { log.easy },
    "felt hard".takeIf { log.hard },
    "twinge".takeIf { log.hurt },
    "had to stop".takeIf { log.stopped },
    "easier version".takeIf { log.easier },
).joinToString(" · ")
