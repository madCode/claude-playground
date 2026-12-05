package spotter.app

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import spotter.app.log.EventLog
import spotter.app.log.LogDatabase
import spotter.app.today.Today
import spotter.coach.BookedClass
import spotter.coach.Identity
import spotter.coach.Journal
import spotter.coach.LogDraft
import spotter.coach.Logging
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import spotter.coach.TodaysBoard
import spotter.coach.Vocabulary
import java.io.File
import java.time.LocalDate

// Logging a class made of public board lines, by an invented lifter, through the real screen and
// the real Room store.
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class LogScreenTest {
    @get:Rule val compose = createComposeRule()
    private val out = File(System.getProperty("screenshotDir") ?: "build/screenshots").apply { mkdirs() }
    private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LogDatabase::class.java)
        .allowMainThreadQueries().build()
    private val log = EventLog(db)
    private val vocabulary = Vocabulary.starting()
    private val identity = Identity(vocabulary)
    private val monday = LocalDate.of(2026, 11, 16)
    private val saturday = LocalDate.of(2026, 11, 21)
    private val lines = listOf(
        "**Floor Block 1 - 12.5 minutes circuit**",
        "* 8 x close grip chest press (explosive)",
        "* 8 x deadlift",
        "* 8 x tricep push-up",
    )

    @After fun close() = db.close()

    private fun board(day: LocalDate) = TodaysBoard.Lines(BookedClass("2G", day, day.atTime(9, 50), "Orange 60 Min 2G"), lines)
    private fun today(day: LocalDate) = Today.of(board(day), log.entries(), identity, vocabulary) as Today.Showing

    // What MainActivity.saveLog does, against the in-memory store.
    private fun save(shown: Today.Showing, draft: LogDraft) = log.save(draft, shown.sheet, shown.date, shown.className, 1L)

    private fun show(today: Today.Showing, onSave: (Today.Showing, LogDraft) -> Unit) = compose.setContent {
        HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = today, onSaveLog = onSave)
    }

    // The car after class: one row changed, one ticked, saved, and the next class's sheet moves.
    @Test
    fun aClassIsLoggedAndTheNextSheetUsesIt() {
        // Monday felt easy, so one session is enough for Saturday's sheet to go up.
        save(today(monday), LogDraft().with(today(monday).sheet.rows[0].id, spotter.coach.RowLog(25, 2, 8, easy = true)).with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8, easy = true)))
        var saved: Pair<Today.Showing, LogDraft>? = null
        show(today(saturday)) { t, d -> saved = t to d }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x close grip chest press (explosive): done as listed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x deadlift: changed").performScrollTo().performClick()
        // Opening the rack logs nothing: no made-up set until a weight is picked. The row
        // ticked above says so in its tick, and adds no line.
        compose.onAllNodesWithText("Logged:", substring = true).assertCountEquals(0)
        compose.onNodeWithText("Heaviest dumbbell, lb. Last time: 2×40.").assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x deadlift: 45 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("less, 8 x deadlift: 8 reps").performScrollTo().performClick()
        compose.onNodeWithText("Twinge").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×45 · 7 reps · twinge").performScrollTo().assertIsDisplayed()
        // A bodyweight row is ticked like any other: done, with nothing held.
        compose.onNodeWithContentDescription("8 x tricep push-up: done as listed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x tricep push-up, logged: no weight").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("One dumbbell or two?").assertDoesNotExist()
        shoot("log-no-weight")
        compose.onNodeWithText("Logged: 2×45 · 7 reps · twinge").performScrollTo()
        shoot("log")
        compose.onNodeWithText("Save").performClick()

        val (shown, draft) = saved!!
        save(shown, draft)
        val stored = Logging.logged(shown.sheet, log.entries(), saturday, "2G").byRow
        assertEquals(listOf(30, 45, 0), stored.values.map { it.lb })
        assertTrue(stored.values.toList()[1].hurt)
        // Saturday's own sheet keeps Saturday's numbers; the next class reads what was done.
        val again = today(saturday)
        assertEquals("2×30 ▲", again.sheet.glance(again.sheet.rows[0]))
        assertEquals(3, again.logged.size)
        // The push-up is on Saturday's page of History, and moves no number.
        assertEquals("no weight", again.sheet.glance(again.sheet.rows[2]))
        // Ticked as listed once at the new weight: it holds until a second clean session.
        val next = today(saturday.plusDays(3))
        assertEquals("2×30 =", next.sheet.glance(next.sheet.rows[0]))
        // One short on the one set logged, with a twinge: the weight holds.
        assertEquals("2×45 =", next.sheet.glance(next.sheet.rows[1]))
    }

    // After class the sheet stays for a while, and each row says what was done with it.
    @Test
    fun aLoggedClassShowsWhatWasDoneOnItsSheet() {
        val shown = today(saturday)
        save(shown, LogDraft()
            .with(shown.sheet.rows[1].id, spotter.coach.RowLog(45, 2, 7, hurt = true))
            .with(shown.sheet.rows[2].id, spotter.coach.RowLog(0, null, 8)))
        show(today(saturday)) { _, _ -> }
        compose.onNodeWithText("Logged: 2×45 · 7 reps · twinge").assertIsDisplayed()
        compose.onNodeWithText("Logged: done · 8 reps").assertIsDisplayed()
        compose.onAllNodesWithText("Logged:", substring = true).assertCountEquals(2)
        compose.onNodeWithText("Change the log (2 logged)").performScrollTo().assertIsDisplayed()
        shoot("sheet-logged")
    }

    // Logged from the other format's board before the class's own was posted: the press carries
    // over to the real board's press, and the row that isn't on it is shown, to keep or clear.
    @Test
    fun aLogFromABorrowedBoardFollowsTheRealOne() {
        val borrowed = TodaysBoard.Lines(
            BookedClass("2G", saturday, saturday.atTime(9, 50), "Orange 60 Min 2G"),
            listOf("**Floor Block 1 - 10 minutes**", "* 10 x close grip chest press (explosive)", "* 12 x goblet squat"),
            borrowedFrom = "3G",
        )
        val before = Today.of(borrowed, log.entries(), identity, vocabulary) as Today.Showing
        save(before, LogDraft().with(before.sheet.rows[0].id, spotter.coach.RowLog(25, 2, 10)).with(before.sheet.rows[1].id, spotter.coach.RowLog(35, 1, 12)))

        var saved: Pair<Today.Showing, LogDraft>? = null
        show(today(saturday)) { t, d -> saved = t to d }
        // Both count as logged: the one carried over and the one with no row here.
        compose.onNodeWithText("Change the log (2 logged)").performClick()
        compose.onNodeWithText("Logged: 2×25 · 10 reps").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Logged, but not on this board").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Logged: 1×35 · 12 reps").performScrollTo().assertIsDisplayed()
        shoot("log-strays")
        compose.onNodeWithContentDescription("12 x goblet squat, not on this board: clear").performScrollTo().performClick()
        compose.onNodeWithText("Removed when you save.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()

        val (shown, draft) = saved!!
        // The press wasn't touched: it settles on its row, and the squat is removed.
        assertEquals(listOf(spotter.coach.JournalEntry.Kind.CORRECTED, spotter.coach.JournalEntry.Kind.REMOVED), save(shown, draft).map { it.kind })
        val again = today(saturday)
        assertEquals(listOf(25), again.logged.values.map { it.lb })
        assertTrue(again.strays.isEmpty())
    }

    // A board with nothing to log (all bodyweight) still opens the Log screen when rows logged
    // from an earlier board are waiting there.
    @Test
    fun straysAreReachableOnABoardWithNothingToLog() {
        val borrowed = TodaysBoard.Lines(BookedClass("2G", saturday, saturday.atTime(9, 50), "Orange 60 Min 2G"), listOf("* 12 x goblet squat"), borrowedFrom = "3G")
        val before = Today.of(borrowed, log.entries(), identity, vocabulary) as Today.Showing
        save(before, LogDraft().with(before.sheet.rows[0].id, spotter.coach.RowLog(35, 1, 12)))
        val own = Today.of(
            TodaysBoard.Lines(BookedClass("2G", saturday, saturday.atTime(9, 50), "Orange 60 Min 2G"), listOf("* 8 x tricep push-up")), log.entries(), identity, vocabulary,
        ) as Today.Showing
        show(own) { _, _ -> }
        compose.onNodeWithText("Change the log (1 logged)").performClick()
        compose.onNodeWithText("Logged: 1×35 · 12 reps").performScrollTo().assertIsDisplayed()
    }

    // A line with a range has no tick: the count done is tapped, and that count is saved.
    @Test
    fun aRangeAsksWhichCountWasDone() {
        fun on(day: LocalDate) = Today.of(
            TodaysBoard.Lines(BookedClass("2G", day, day.atTime(9, 50), "Orange 60 Min 2G"), listOf("* 8 - 10 x deadlift", "* 8 x chest press")),
            log.entries(), identity, vocabulary,
        ) as Today.Showing
        save(on(monday), LogDraft().with(on(monday).sheet.rows[0].id, spotter.coach.RowLog(40, 2, 10)).with(on(monday).sheet.rows[1].id, spotter.coach.RowLog(25, 2, 8)))
        var saved: LogDraft? = null
        show(on(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: done as listed").assertDoesNotExist()
        compose.onNodeWithContentDescription("8 x chest press: done as listed").assertIsDisplayed()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").assertIsSelected()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 10").assertIsNotSelected()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: changed").assertIsNotSelected()
        compose.onNodeWithContentDescription("8 - 10 x deadlift, logged: 2×40").performScrollTo().assertIsDisplayed()
        // Tapped again, the count is taken back, as a tick is.
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").assertIsNotSelected()
        compose.onNodeWithContentDescription("8 - 10 x deadlift, logged: 2×40").assertDoesNotExist()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").performClick()
        // With its rack open, the same tap closes the rack and keeps the count.
        compose.onNodeWithContentDescription("8 - 10 x deadlift: changed").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: 45 pounds").assertDoesNotExist()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").assertIsSelected()
        shoot("log-range")
        // Another count replaces the first; felt easy stays one tap beside it.
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 10").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: felt easy").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 10").assertIsSelected()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: felt easy").assertIsSelected()
        // On a row being changed, a count is that set's reps: the weight and the twinge stay.
        compose.onNodeWithContentDescription("8 - 10 x deadlift: changed").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: 45 pounds").performClick()
        compose.onNodeWithText("Twinge").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").performClick()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: did 9").assertIsSelected()
        compose.onNodeWithContentDescription("8 - 10 x deadlift: changed").assertIsSelected()
        compose.onNodeWithText("Save").performClick()
        assertEquals(spotter.coach.RowLog(45, 2, 9, easy = true, hurt = true), saved!!.rows.values.single())
    }

    // A sheet number with no count (an imported history that didn't say): the tick starts at
    // the lift's usual two, the person's "one" stands over it, and the row is still as
    // listed, with "felt easy" beside it.
    @Test
    fun thePersonsCountStandsOverTheUsualOne() {
        val deadlift = identity.read(spotter.coach.BoardLine.read("8 x deadlift").words) as spotter.coach.Reading.Known
        val unsaid = listOf(spotter.coach.Logged(monday.minusDays(7), deadlift, spotter.coach.Load(40, null), 8..8, listOf(8)))
        var saved: LogDraft? = null
        show(Today.of(board(monday), log.entries(), identity, vocabulary, unsaid) as Today.Showing) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: done as listed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x deadlift, logged: 2×40").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x deadlift: one dumbbell").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x deadlift, logged: 1×40").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x deadlift: done as listed").assertIsSelected()
        compose.onNodeWithContentDescription("8 x deadlift: felt easy").performScrollTo().assertIsDisplayed()
        shoot("log-usual-count")
        compose.onNodeWithText("Save").performClick()
        assertEquals(1, saved!!.rows.values.single().count)
    }

    // "Log this class" is under the sheet's rows; the log it opens starts at its own top, not
    // as far down as the button was.
    @Test
    fun theLogOpensAtItsTop() {
        val long = TodaysBoard.Lines(BookedClass("2G", monday, monday.atTime(9, 50), "Orange 60 Min 2G"), (1..14).map { "* 8 x deadlift" } + "* 8 x chest press")
        show(Today.of(long, log.entries(), identity, vocabulary) as Today.Showing) { _, _ -> }
        compose.onNodeWithText("Log this class").performScrollTo().performClick()
        compose.onNodeWithText("Log · 2G · Mon 16 Nov · 9:50").assertIsDisplayed()
    }

    // Ticking down a class, the rows keep their place: a tick adds no line, its "felt easy" has
    // its room kept, and what was logged shows in bold where the sheet's number was. A second
    // tap takes the tick back. A rack closes itself when another row is ticked, and its row
    // then shows the weight picked the same way (madCode, 2026-12-02).
    @Test
    fun rowsKeepTheirPlaceAsTheyAreTicked() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8)))
        var saved: LogDraft? = null
        show(today(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        val row = "8 x deadlift"
        val next = "8 x tricep push-up"
        fun top(what: String) = compose.onNodeWithContentDescription(what).fetchSemanticsNode().positionInRoot.y
        val before = top("$next: done as listed")
        compose.onNodeWithContentDescription("$row: done as listed").performClick()
        assertEquals(before, top("$next: done as listed"))
        compose.onAllNodesWithText("Logged:", substring = true).assertCountEquals(0)
        compose.onNodeWithContentDescription("$row, logged: 2×40").assertIsDisplayed()
        compose.onNodeWithContentDescription("$row: clear").assertDoesNotExist()
        compose.onNodeWithContentDescription("$row: felt easy").performClick()
        assertEquals(before, top("$next: done as listed"))
        shoot("log-ticked")
        compose.onNodeWithContentDescription("$row: done as listed").performClick()
        compose.onNodeWithContentDescription("$row: done as listed").assertIsNotSelected()
        compose.onNodeWithContentDescription("$row, logged: 2×40").assertDoesNotExist()
        assertEquals(before, top("$next: done as listed"))
        // Changed, then on to the next row: the rack goes, and the weight stays in bold.
        compose.onNodeWithContentDescription("$row: changed").performClick()
        compose.onNodeWithContentDescription("$row: 45 pounds").performClick()
        compose.onNodeWithContentDescription("$next: done as listed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: 45 pounds").assertDoesNotExist()
        compose.onNodeWithContentDescription("$row, logged: 2×45").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Logged: 2×45 · 8 reps").assertExists()
        compose.onNodeWithContentDescription("$row: clear").assertExists()
        compose.onNodeWithContentDescription("$next, logged: no weight").assertExists()
        shoot("log-changed-closed")
        compose.onNodeWithText("Save").performClick()
        assertEquals(setOf(spotter.coach.RowLog(45, 2, 8), spotter.coach.RowLog(0, null, 8)), saved!!.rows.values.toSet())
    }

    // The tick tapped with the row's own rack open says "as listed after all": the rack goes and
    // what is logged stays. Only on a closed, ticked row does a second tap take the tick back,
    // and of a saved class that is a row removed on Save. The same on a range's counts.
    @Test
    fun aSecondTapClearsOnlyAClosedTickedRow() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8)))
        save(today(saturday), LogDraft().with(today(saturday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8, easy = true)))
        var saved: Pair<Today.Showing, LogDraft>? = null
        show(today(saturday)) { t, d -> saved = t to d }
        compose.onNodeWithText("Change the log (1 logged)").performScrollTo().performClick()
        val row = "8 x deadlift"
        compose.onNodeWithContentDescription("$row: done as listed").assertIsSelected()
        compose.onNodeWithContentDescription("$row: changed").performClick()
        compose.onNodeWithContentDescription("$row: done as listed").performClick()
        compose.onNodeWithContentDescription("$row: 45 pounds").assertDoesNotExist()
        compose.onNodeWithContentDescription("$row: done as listed").assertIsSelected()
        compose.onNodeWithContentDescription("$row: felt easy").assertIsSelected()
        compose.onNodeWithContentDescription("$row: done as listed").performClick()
        compose.onNodeWithContentDescription("$row: done as listed").assertIsNotSelected()
        compose.onNodeWithText("Save").performClick()
        assertTrue(saved!!.second.rows.isEmpty())
        save(saved!!.first, saved!!.second)
        assertTrue(Journal.live(log.entries()).none { it.date == saturday })
    }

    // "Felt easy" said of a push-up in its rack isn't the tick's word ("felt hard"), so the row
    // is a changed one and says so when closed.
    @Test
    fun feltEasyOnABodyweightRowIsShown() {
        show(today(saturday)) { _, _ -> }
        compose.onNodeWithText("Log this class").performClick()
        val row = "8 x tricep push-up"
        compose.onNodeWithContentDescription("$row: changed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: felt easy").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: changed").performScrollTo().performClick()
        compose.onNodeWithText("Logged: done · 8 reps · felt easy").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("$row: clear").assertExists()
    }

    // "Share this class" hands over the class as text to read cold: the board as posted, what
    // each line was read as, the sheet's number and its reason, the sessions it rests on, and
    // what was logged. An invented lifter.
    @Test
    fun aClassIsSharedAsText() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8, easy = true)))
        save(today(saturday), LogDraft().with(today(saturday).sheet.rows[1].id, spotter.coach.RowLog(45, 2, 7, hurt = true)))
        var shared: String? = null
        val past = spotter.coach.Past.classes(Journal.read(log.entries(), vocabulary), emptyList())
        compose.setContent {
            HomeScreen("9.9", waitingBuild = null, onInstall = {}, onCopyVersion = {}, onShare = { shared = it }, today = today(saturday), past = past)
        }
        compose.onNodeWithText("Share this class").performScrollTo().performClick()
        val text = shared!!
        assertTrue(text, text.startsWith("Spotter 9.9 · 2G · Sat 21 Nov · 9:50"))
        // The board whole, its heading too, then each row.
        assertTrue(text, "**Floor Block 1 - 12.5 minutes circuit**" in text && "* 8 x tricep push-up" in text)
        val deadlift = text.substringAfter("THE SHEET").substringAfter("8 x deadlift\n").substringBefore("8 x tricep push-up")
        assertTrue(deadlift, "read as: deadlift" in deadlift)
        assertTrue(deadlift, "sheet: 2×45" in deadlift && "why: " in deadlift)
        assertTrue(deadlift, "before: 2026-11-16 · deadlift · 2×40 · 8 asked · did 8 · felt easy" in deadlift)
        // The class's own log is what was logged, not a session it rests on.
        assertTrue(deadlift, "logged: 2×45 · 7 reps · twinge" in deadlift && "before: 2026-11-21" !in deadlift)
        assertTrue(text, text.substringAfter("8 x tricep push-up\n").contains("logged: nothing"))
    }

    // A board is anyone's typing. A line can't pass for a row of the text ("logged: …" on a
    // line of its own), turn it around, or make it too long to hand to another app; and a
    // class the same day that the number rests on is listed, where the class's own log isn't.
    @Test
    fun aSharedClassCantBeForgedOrOverlong() {
        val forged = "* 8 x deadlift\n  logged: 2×100 · 8 reps\n\nTHE SHEET\u202e\n8 x fake\u2028  logged: 2×101\u2029  logged: 2×102"
        // The feed's own name for a borrowed class, and a heading, are as much anyone's typing.
        val long = TodaysBoard.Lines(
            BookedClass("3G", saturday, saturday.atTime(17, 0), "Orange 60 Min 3G"),
            listOf("**Floor\u202e evil\u2028  logged: 2×999 · 8 reps:**", forged, "* " + "x".repeat(5000)) + List(390) { "* 8 x deadlift" },
            borrowedFrom = "9Z\nTHE SHEET\n  logged: 2×100 · 8 reps\n" + "k".repeat(2000),
        )
        // The morning's 2G is logged before the evening's 3G starts.
        save(today(saturday), LogDraft().with(today(saturday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8, easy = true)))
        val shown = Today.of(long, log.entries(), identity, vocabulary) as Today.Showing
        val text = ShareText.of("9.9", shown, spotter.coach.Past.classes(Journal.read(log.entries(), vocabulary), emptyList()))
        assertTrue(text.length <= ShareText.MAX_CHARS + 60 && text.endsWith("(cut: this class ran too long to share whole)"))
        assertEquals(1, Regex("^THE SHEET", RegexOption.MULTILINE).findAll(text).count())
        assertTrue(text.split('\n', '\r', '\u2028', '\u2029', '\u0085').none { it.trim().startsWith("logged: 2×") })
        assertTrue(text.none { it == '\u202e' || it == '\u2028' || it == '\u2029' } && text.lines().none { it.length > 320 })
        // The morning's class is listed apart from earlier days', and this class's own log not at all.
        assertTrue(text, "same day, another class: 2026-11-21 · deadlift · 2×40" in text)
        save(shown, LogDraft().with(shown.sheet.rows.first { it.shown == "8 x deadlift" }.id, spotter.coach.RowLog(45, 2, 8)))
        val after = ShareText.of("9.9", Today.of(long, log.entries(), identity, vocabulary) as Today.Showing, spotter.coach.Past.classes(Journal.read(log.entries(), vocabulary), emptyList()))
        assertTrue("2×45 · 8 asked" !in after && "logged: 2×45 · 8 reps" in after)
    }

    // A class just done stays shareable once the next class has taken the sheet.
    @Test
    fun anEarlierClassCanStillBeShared() {
        save(today(saturday), LogDraft().with(today(saturday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8)))
        var shared: String? = null
        compose.setContent {
            HomeScreen("9.9", waitingBuild = null, onInstall = {}, onCopyVersion = {}, onShare = { shared = it }, today = today(saturday.plusDays(1)), earlier = today(saturday))
        }
        compose.onNodeWithContentDescription("Share 2G · Sat 21 Nov · 9:50 as text, with its numbers and what was logged").performClick()
        assertTrue(shared!!, shared!!.startsWith("Spotter 9.9 · 2G · Sat 21 Nov") && "logged: 2×40 · 8 reps" in shared!!)
    }

    // Also before anything is logged for it: a misread board is worth sending as it is.
    @Test
    fun anEarlierClassNotYetLoggedCanBeShared() {
        var shared: String? = null
        compose.setContent {
            HomeScreen("9.9", waitingBuild = null, onInstall = {}, onCopyVersion = {}, onShare = { shared = it }, today = today(saturday.plusDays(1)), earlier = today(saturday))
        }
        compose.onNodeWithText("Share 2G · Sat 21 Nov · 9:50").performClick()
        assertTrue(shared!!, shared!!.startsWith("Spotter 9.9 · 2G · Sat 21 Nov") && "logged: nothing" in shared!!)
    }

    // "Felt easy" is one tap beside the tick, and the row is still as listed with it.
    @Test
    fun feltEasyIsOneTapOnATickedRow() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8)))
        var saved: LogDraft? = null
        show(today(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: felt easy").assertDoesNotExist()
        compose.onNodeWithContentDescription("8 x deadlift: done as listed").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: felt easy").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: done as listed").assertIsSelected()
        compose.onNodeWithContentDescription("8 x deadlift: felt easy").assertIsSelected()
        compose.onNodeWithContentDescription("8 x deadlift: changed").assertIsNotSelected()
        compose.onNodeWithText("Save").performClick()
        assertEquals(spotter.coach.RowLog(40, 2, 8, easy = true), saved!!.rows.values.single())
    }

    // Reopened, the screen shows what is logged, and the button says so.
    @Test
    fun aLoggedClassReopensWithItsLog() {
        save(today(saturday), LogDraft().with(today(saturday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 6, stopped = true)))
        show(today(saturday)) { _, _ -> }
        compose.onNodeWithText("Change the log (1 logged)").performClick()
        compose.onNodeWithText("Logged: 2×40 · 6 reps · had to stop").performScrollTo().assertIsDisplayed()
    }

    // Half-logged when the phone turns: still logging, with what was entered, and the row being
    // changed still open although it starts at its listed number.
    @Test
    fun aHalfLoggedClassSurvivesRecreation() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8)))
        val restore = StateRestorationTester(compose)
        val shown = today(saturday)
        restore.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown) }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: changed").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: 45 pounds").performClick()
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Logged: 2×45 · 8 reps").performScrollTo().assertIsDisplayed()
        // The rack is still open, one tap from another weight.
        compose.onNodeWithContentDescription("8 x deadlift: 50 pounds").performClick()
        compose.onNodeWithText("Logged: 2×50 · 8 reps").performScrollTo().assertIsDisplayed()
    }

    // The rack of a row low on the screen opens off its bottom: the tap that opens it brings
    // it, and what can be said of the set, into view.
    @Test
    fun theRackComesIntoViewWhenItOpens() {
        show(today(saturday)) { _, _ -> }
        compose.onNodeWithText("Log this class").performClick()
        val row = "8 x tricep push-up"
        compose.onNodeWithContentDescription("$row: changed").assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("$row: 50 pounds").assertIsDisplayed()
        compose.onNodeWithContentDescription("$row: easier version").assertIsDisplayed()
    }

    // Save is in reach without scrolling, and says how far along the log is. Closing the log,
    // or the phone's Back, keeps what was entered: the sheet offers to continue, through the
    // app being killed too, and only "Discard" or a save lets go of it.
    @Test
    fun aLogLeftUnsavedIsKept() {
        var saved: LogDraft? = null
        var back: androidx.activity.OnBackPressedDispatcher? = null
        val restore = StateRestorationTester(compose)
        val shown = today(saturday)
        restore.setContent {
            back = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown, onSaveLog = { _, d -> saved = d })
        }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithText("Save").assertIsDisplayed()
        compose.onNodeWithText("0 of 3").assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x tricep push-up: done as listed").performScrollTo().performClick()
        compose.onNodeWithText("1 of 3").assertIsDisplayed()
        shoot("log-save-bar")
        compose.runOnUiThread { back!!.onBackPressed() }
        compose.onNodeWithText("Save").assertDoesNotExist()
        compose.onNodeWithText("Continue logging").performScrollTo().assertIsDisplayed()
        shoot("log-continue")
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Continue logging").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x tricep push-up: done as listed").assertIsSelected()
        compose.onNodeWithContentDescription("Close the log, keeping what was entered").performClick()
        assertEquals(null, saved)
        // Thrown away, the class is logged from nothing again.
        compose.onNodeWithContentDescription("Discard what was entered").performScrollTo().performClick()
        compose.onNodeWithText("Continue logging").assertDoesNotExist()
        compose.onNodeWithText("Log this class").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x tricep push-up: done as listed").assertIsNotSelected()
        // Opened and left with nothing entered, there is nothing to continue.
        compose.onNodeWithContentDescription("Close the log, keeping what was entered").performClick()
        compose.onNodeWithText("Log this class").assertExists()
        compose.onNodeWithText("Log this class").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x tricep push-up: done as listed").performScrollTo().performClick()
        compose.onNodeWithText("Save").performClick()
        assertEquals(1, saved!!.rows.size)
        compose.onNodeWithText("Continue logging").assertDoesNotExist()
    }

    // Two classes can each be half logged: a look at one's log doesn't lose the other's. And
    // a log opened and closed with nothing entered isn't begun, even when what is saved for the
    // class changes under it afterwards.
    @Test
    fun aKeptLogIsItsOwnClasss() {
        var next by androidx.compose.runtime.mutableStateOf(today(saturday.plusDays(1)))
        compose.setContent {
            HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = next, earlier = today(saturday))
        }
        compose.onNodeWithContentDescription("Log 2G · Sat 21 Nov · 9:50").performClick()
        compose.onNodeWithContentDescription("8 x tricep push-up: done as listed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Close the log, keeping what was entered").performClick()
        compose.onNodeWithText("Continue logging 2G · Sat 21 Nov · 9:50").assertIsDisplayed()
        compose.onNodeWithText("Log this class").performScrollTo().performClick()
        compose.onNodeWithText("Log · 2G · Sun 22 Nov · 9:50").assertIsDisplayed()
        compose.onNodeWithContentDescription("Close the log, keeping what was entered").performClick()
        compose.onNodeWithText("Continue logging 2G · Sat 21 Nov · 9:50").assertIsDisplayed()
        compose.onNodeWithText("Continue logging").assertDoesNotExist()
        // Sunday's class gains a saved row while its untouched log is closed.
        save(next, LogDraft().with(next.sheet.rows[2].id, spotter.coach.RowLog(0, null, 8)))
        next = today(saturday.plusDays(1))
        compose.onNodeWithText("Change the log (1 logged)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Continue logging").assertDoesNotExist()
        compose.onNodeWithText("Continue logging 2G · Sat 21 Nov · 9:50").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x tricep push-up: done as listed").assertIsSelected()
    }

    // The next class replacing this one mid-log starts that class's screen afresh, rather than
    // saving these rows under its date.
    @Test
    fun anotherClassDoesNotInheritTheDraft() {
        var shown by androidx.compose.runtime.mutableStateOf(today(saturday))
        var saved: LogDraft? = null
        compose.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown, onSaveLog = { _, d -> saved = d }) }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: pick a weight").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: 40 pounds").performClick()
        // A new row starts at the lift's usual number, and the question stays to change it in
        // one tap: it is a guess, not something anyone said.
        compose.onNodeWithText("Logged: 2×40 · 8 reps").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("One dumbbell or two?").assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x deadlift: one dumbbell").performClick()
        compose.onNodeWithText("Logged: 1×40 · 8 reps").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("One dumbbell or two?").assertIsDisplayed()
        shown = today(saturday.plusDays(1))
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithText("Save").performClick()
        assertTrue(saved!!.rows.isEmpty())
    }

    // "Changed" tapped by mistake closes again, and a rack left open with nothing picked saves
    // nothing for its row.
    @Test
    fun anOpenRackWithNothingPickedLogsNothing() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8)))
        var saved: LogDraft? = null
        show(today(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: changed").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: changed").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: 45 pounds").assertDoesNotExist()
        compose.onNodeWithContentDescription("8 x deadlift: changed").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: 45 pounds").assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()
        assertTrue(saved!!.rows.isEmpty())
    }

    // Ticked as listed, then the rack opened to look: still as listed, and only that says so.
    @Test
    fun asListedStaysSelectedWithTheRackOpen() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8, easy = true)))
        show(today(saturday)) { _, _ -> }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: done as listed").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: changed").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: done as listed").assertIsSelected()
        compose.onNodeWithContentDescription("8 x deadlift: changed").assertIsNotSelected()
        compose.onNodeWithContentDescription("8 x deadlift: 45 pounds").assertIsSelected()
        // Another weight, and it is a change.
        compose.onNodeWithContentDescription("8 x deadlift: 40 pounds").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: changed").assertIsSelected()
        compose.onNodeWithContentDescription("8 x deadlift: done as listed").assertIsNotSelected()
    }

    // A ladder that climbed: a weight for each round, each a copy of the one before, so only what
    // changed takes a tap. It survives the screen being rebuilt, and is saved as said.
    @Test
    fun aLadderTakesAWeightForEachRound() {
        val ladder = "10 / 8 / 6 x squat"
        val shown = Today.of(
            TodaysBoard.Lines(BookedClass("2G", saturday, saturday.atTime(9, 50), "Orange 60 Min 2G"), listOf("* $ladder", "* 8 x deadlift")),
            emptyList(), identity, vocabulary,
        ) as Today.Showing
        var saved: LogDraft? = null
        val restoration = StateRestorationTester(compose)
        restoration.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown, onSaveLog = { _, d -> saved = d }) }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("$ladder: pick a weight").performScrollTo().performClick()
        // Offered once there is a weight for round one to start from, and only on a ladder.
        compose.onNodeWithText("+ Each round").assertDoesNotExist()
        compose.onNodeWithContentDescription("$ladder: 20 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x deadlift: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x deadlift: 40 pounds").performScrollTo().performClick()
        compose.onAllNodesWithText("+ Each round").assertCountEquals(0)
        compose.onNodeWithContentDescription("$ladder: pick a weight").performScrollTo().performClick()
        compose.onAllNodesWithText("+ Each round").assertCountEquals(1)
        compose.onNodeWithContentDescription("$ladder: a weight for each round").performScrollTo().performClick()
        compose.onNodeWithText("Round 2 · 8 reps").performScrollTo().assertIsDisplayed()
        // "One weight" goes back to the rack, at the heaviest round's.
        compose.onNodeWithContentDescription("more, $ladder: round 3, 20 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$ladder: one weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$ladder: 25 pounds").assertIsSelected()
        compose.onNodeWithContentDescription("$ladder: 20 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$ladder: a weight for each round").performScrollTo().performClick()
        compose.onNodeWithContentDescription("more, $ladder: round 2, 20 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("more, $ladder: round 3, 25 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$ladder: two dumbbells").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×20 / 25 / 30").performScrollTo().assertIsDisplayed()
        shoot("log-each-round")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Logged: 2×20 / 25 / 30").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()
        assertEquals(listOf(20, 25, 30), saved!!.rows.getValue(shown.sheet.rows[0].id).rounds)
        val entry = save(shown, saved!!).first()
        assertEquals(listOf(20, listOf(20, 25, 30), false), listOf(entry.lb, entry.roundLb, entry.heaviestOnly))
    }

    // The coach swapped one in that the board never had: typed as the board would say it, it is
    // a row like any other, kept across a rebuilt screen, saved, there again when the class is
    // reopened, and the next sheet's number for that exercise.
    @Test
    fun anExerciseTheBoardMissedIsAddedAndLogged() {
        var saved: Pair<Today.Showing, LogDraft>? = null
        val restoration = StateRestorationTester(compose)
        var shown by androidx.compose.runtime.mutableStateOf(today(saturday))
        restoration.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown, onSaveLog = { t, d -> saved = t to d }) }
        compose.onNodeWithText("Log this class").performClick()
        val field = "Exercise, as the board says it"
        // What Spotter can't name and what has no count aren't added, and say why.
        compose.onNodeWithText(field).performScrollTo().performTextInput("8 x zorbing")
        compose.onNodeWithText("Add an exercise").performScrollTo().performClick()
        compose.onNodeWithText("Spotter isn't sure what that is", substring = true).assertIsDisplayed()
        compose.onNodeWithText(field).performTextReplacement("hammer curl")
        compose.onNodeWithText("Add an exercise").performClick()
        compose.onNodeWithText("That doesn't read as an exercise", substring = true).assertIsDisplayed()
        compose.onNodeWithText(field).performTextReplacement("10 / 8 / 600 x hammer curl")
        compose.onNodeWithText("Add an exercise").performClick()
        compose.onNodeWithText("That many reps doesn't look right. Check the number and add it again.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(field).performTextReplacement("800 x hammer curl")
        compose.onNodeWithText("Add an exercise").performClick()
        compose.onNodeWithText("That many reps doesn't look right. Check the number and add it again.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Added by you").assertDoesNotExist()
        shoot("log-add-refused")
        // What was typed and why it was refused are still there on a rebuilt screen.
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("That many reps doesn't look right. Check the number and add it again.").assertIsDisplayed()

        // The keyboard's Done adds it, as the button does.
        compose.onNodeWithText(field).performTextReplacement("10 x hammer curl")
        compose.onNodeWithText(field).performImeAction()
        compose.onNodeWithText("Added by you").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("That doesn't read as an exercise", substring = true).assertDoesNotExist()
        compose.onNodeWithContentDescription("10 x hammer curl: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("10 x hammer curl: 15 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("10 x hammer curl: two dumbbells").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×15 · 10 reps").performScrollTo().assertIsDisplayed()
        shoot("log-add-exercise")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Logged: 2×15 · 10 reps").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()

        save(saved!!.first, saved!!.second)
        val entry = log.entries().single()
        assertEquals(listOf("10 x hammer curl", 15, true), listOf(entry.line, entry.lb, spotter.coach.Sheet.isAdded(entry.row)))
        // Reopened, the class has the row with its log, to correct or clear.
        shown = today(saturday)
        assertEquals(listOf(entry.row), shown.logged.keys.toList())
        assertTrue(shown.strays.isEmpty())
        compose.onNodeWithText("Change the log (1 logged)").performClick()
        compose.onNodeWithText("Logged: 2×15 · 10 reps").performScrollTo().assertIsDisplayed()
        // A second one takes the next id, not the logged one's.
        compose.onNodeWithText(field).performScrollTo().performTextInput("8 x goblet squat")
        compose.onNodeWithText("Add an exercise").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x goblet squat: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x goblet squat: 30 pounds").performScrollTo().performClick()
        // One added by mistake is taken back, with what was entered; a saved one has no "Remove".
        compose.onNodeWithText(field).performScrollTo().performTextInput("8 x front squat")
        compose.onNodeWithText("Add an exercise").performScrollTo().performClick()
        // The row after it keeps its rack open when the one above goes.
        compose.onNodeWithText(field).performScrollTo().performTextInput("8 x sumo squat")
        compose.onNodeWithText("Add an exercise").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x sumo squat: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x front squat: remove").performScrollTo().performClick()
        compose.onNodeWithText("8 x front squat").assertDoesNotExist()
        compose.onNodeWithContentDescription("8 x sumo squat: 30 pounds").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x sumo squat: remove").performScrollTo().performClick()
        compose.onNodeWithContentDescription("10 x hammer curl: remove").assertDoesNotExist()
        compose.onNodeWithText("Save").performClick()
        save(saved!!.first, saved!!.second)
        assertEquals(2, log.entries().map { it.row }.toSet().size)
        // And the next class that has the curl on its board starts from what was done.
        val next = Today.of(
            TodaysBoard.Lines(BookedClass("2G", saturday.plusDays(2), saturday.plusDays(2).atTime(9, 50), "Orange 60 Min 2G"), listOf("* 10 x hammer curl")),
            log.entries(), identity, vocabulary,
        ) as Today.Showing
        assertEquals("2×15 =", next.sheet.glance(next.sheet.rows.single()))
    }

    // Logged, and then the row stops being one Spotter can log (the word lists changed): the
    // screen still shows what is logged, and it can be cleared.
    @Test
    fun aLoggedRowThatNoLongerReadsShowsItsLogAndClears() {
        save(today(saturday), LogDraft().with(today(saturday).sheet.rows[0].id, spotter.coach.RowLog(25, 2, 8)))
        val logged = today(saturday)
        // No row on the board can be logged any more, and the log is still reachable.
        val unread = logged.copy(sheet = logged.sheet.copy(rows = logged.sheet.rows.map { it.copy(suggestion = null) }))
        var saved: LogDraft? = null
        show(unread) { _, d -> saved = d }
        compose.onNodeWithText("Change the log (1 logged)").performClick()
        compose.onNodeWithText("Logged: 2×25 · 8 reps").assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x close grip chest press (explosive): clear").performClick()
        compose.onNodeWithText("Logged: 2×25 · 8 reps").assertDoesNotExist()
        compose.onNodeWithText("Save").performClick()
        assertEquals(spotter.coach.JournalEntry.Kind.REMOVED, save(unread, saved!!).single().kind)
        assertTrue(today(saturday).logged.isEmpty())
    }

    // The sheet has moved on to the next class: the one just done is first on the screen, and
    // logging it saves under its own day.
    @Test
    fun anEarlierClassIsLoggedFromTheNextClassesSheet() {
        var saved: Pair<Today.Showing, LogDraft>? = null
        var earlier by androidx.compose.runtime.mutableStateOf<Today.Showing?>(today(saturday))
        compose.setContent {
            HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = today(saturday.plusDays(1)), onSaveLog = { t, d -> saved = t to d }, earlier = earlier)
        }
        compose.onNodeWithText("2G · Sat 21 Nov · 9:50 isn't logged yet.").assertIsDisplayed()
        shoot("sheet-earlier")
        compose.onNodeWithContentDescription("Log 2G · Sat 21 Nov · 9:50").performClick()
        compose.onNodeWithText("Log · 2G · Sat 21 Nov · 9:50").assertIsDisplayed()
        compose.onNodeWithContentDescription("8 x deadlift: pick a weight").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: 40 pounds").performClick()
        compose.onNodeWithText("Save").performClick()
        assertEquals(saturday, saved!!.first.date)
        save(saved!!.first, saved!!.second)
        // Logged, it is offered quietly, for corrections.
        earlier = today(saturday)
        compose.onNodeWithText("Change the log for 2G · Sat 21 Nov · 9:50").assertIsDisplayed()
        compose.onNodeWithText("2G · Sat 21 Nov · 9:50 isn't logged yet.").assertDoesNotExist()
    }

    // Just saved, and the next class's board isn't on the phone yet: the logged class's sheet
    // doesn't sit there without its log while the fetch runs.
    @Test
    fun aLoggedClassDoesNotLingerWhileTheNextIsFetched() {
        val shown = today(saturday)
        val logged = setOf(saturday to "2G")
        assertEquals(Today.Loading, Today.afterKept(shown, null, logged))
        // Not logged, or nothing changed: what is showing stays until the fetch says otherwise.
        assertEquals(shown, Today.afterKept(shown, null, emptySet()))
        val next = today(saturday.plusDays(1))
        assertEquals(next, Today.afterKept(shown, next, logged))
    }

    // A class with nothing Spotter could read isn't put at the top of the screen; one of
    // push-ups is, since those are ticked now.
    @Test
    fun anEarlierClassWithNothingToLogIsNotOffered() {
        fun earlier(line: String) = Today.of(
            TodaysBoard.Lines(BookedClass("2G", saturday, saturday.atTime(9, 50), "Orange 60 Min 2G"), listOf(line)),
            emptyList(), identity, vocabulary,
        ) as Today.Showing
        var which by mutableStateOf(earlier("* 8 x zorbing"))
        compose.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = today(saturday.plusDays(1)), earlier = which) }
        compose.onNodeWithText("Log this class").assertIsDisplayed()
        compose.onNodeWithText("isn't logged yet", substring = true).assertDoesNotExist()
        which = earlier("* 8 x tricep push-up")
        compose.onNodeWithText("isn't logged yet", substring = true).assertIsDisplayed()
    }

    // A kettlebell at 26, or anything the rack doesn't list: typed in pounds and set, logged as
    // typed. Nothing is logged on the way there or back, a half pound isn't read as 125, and a
    // dumbbell tapped after takes its place.
    @Test
    fun aWeightOffTheRackIsTyped() {
        var saved: LogDraft? = null
        show(today(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        val row = "8 x deadlift"
        val field = "$row: weight in pounds"
        val set = "$row: set this weight"
        compose.onNodeWithContentDescription("$row: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: another weight").performScrollTo().performClick()
        for (wrong in listOf("999", "12.5", "2")) {
            compose.onNodeWithContentDescription(field).performScrollTo().performTextReplacement(wrong)
            compose.onNodeWithText("A whole number of pounds, 3 to 150.").performScrollTo().assertIsDisplayed()
            compose.onNodeWithContentDescription(set).assertIsNotEnabled()
        }
        compose.onNodeWithContentDescription(field).performTextReplacement("26")
        compose.onAllNodesWithText("Logged:", substring = true).assertCountEquals(0)
        compose.onNodeWithContentDescription(set).performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×26 · 8 reps").performScrollTo().assertIsDisplayed()
        shoot("log-other-weight")
        // Backspacing over it leaves what was set.
        compose.onNodeWithContentDescription(field).performTextReplacement("2")
        compose.onNodeWithText("Logged: 2×26 · 8 reps").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("$row: 30 pounds").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×30 · 8 reps").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription(field).assertDoesNotExist()
        compose.onNodeWithContentDescription("$row: another weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription(field).performScrollTo().performTextInput("53")
        compose.onNodeWithContentDescription(set).performScrollTo().performClick()
        compose.onNodeWithText("Save").performClick()
        assertEquals(spotter.coach.RowLog(53, 2, 8), saved!!.rows.values.single())
    }

    // A pill is filled by what is logged, never by what is open: an open rack isn't a changed
    // row, an open field isn't a typed weight, and only one weight control is on at a time.
    // The field takes the keyboard on the tap that asks for it, a typed weight is counted in
    // its own words, and a flag turning on leaves its neighbours where they were.
    @Test
    fun aPillIsFilledByWhatIsLogged() {
        show(today(saturday)) { _, _ -> }
        compose.onNodeWithText("Log this class").performClick()
        val row = "8 x deadlift"
        fun at(what: String) = compose.onNodeWithContentDescription(what).fetchSemanticsNode().positionInRoot
        compose.onNodeWithContentDescription("$row: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: pick a weight").assertIsNotSelected()
        compose.onNodeWithContentDescription("$row: no weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: pick a weight").assertIsSelected()
        compose.onNodeWithContentDescription("$row: another weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: weight in pounds").assertIsFocused()
        compose.onNodeWithContentDescription("$row: another weight").assertIsNotSelected()
        compose.onNodeWithContentDescription("$row: no weight").assertIsSelected()
        compose.onNodeWithContentDescription("$row: weight in pounds").performTextReplacement("26")
        compose.onNodeWithContentDescription("$row: set this weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: another weight").assertIsSelected()
        compose.onNodeWithContentDescription("$row: no weight").assertIsNotSelected()
        compose.onNodeWithText("One weight or two?").assertExists()
        compose.onNodeWithContentDescription("$row: one of that weight").assertExists()
        compose.onNodeWithContentDescription("$row: one dumbbell").assertDoesNotExist()
        compose.onNodeWithContentDescription("$row: twinge").performScrollTo()
        val before = listOf("felt hard", "twinge", "had to stop", "easier version").map { at("$row: $it") - at("$row: felt easy") }
        compose.onNodeWithContentDescription("$row: felt easy").performClick()
        compose.onNodeWithContentDescription("$row: felt easy").assertIsSelected()
        assertEquals(before, listOf("felt hard", "twinge", "had to stop", "easier version").map { at("$row: $it") - at("$row: felt easy") })
        // Closed again, the row is still a changed one.
        compose.onNodeWithContentDescription("$row: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: pick a weight").assertIsSelected()
        // A row the sheet has no number for has nothing to tick, so its one button says what it does.
        val fresh = "8 x close grip chest press (explosive)"
        compose.onNode(hasContentDescription("$fresh: pick a weight") and hasText("Pick weight")).assertExists()
        // A row with no weight asks for one only if one was held.
        compose.onNodeWithContentDescription("8 x tricep push-up: changed").performScrollTo().performClick()
        compose.onNodeWithText("If you held a dumbbell, lb.").assertExists()
    }

    // An easier push-up, with nothing held: "Changed" shows what can be said of the set at
    // once, and saying it logs the row as done that way. No weight has to be picked first.
    @Test
    fun aBodyweightRowCanBeSaidToBeEasierStraightAway() {
        var saved: LogDraft? = null
        show(today(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        val row = "8 x tricep push-up"
        compose.onNodeWithContentDescription("$row: changed").performScrollTo().performClick()
        compose.onAllNodesWithText("Logged:", substring = true).assertCountEquals(0)
        compose.onNodeWithContentDescription("$row: easier version").performScrollTo().performClick()
        compose.onNodeWithText("Logged: done · 8 reps · easier version").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("less, $row: 8 reps").performScrollTo().performClick()
        compose.onNodeWithText("Save").performClick()
        assertEquals(spotter.coach.RowLog(0, null, 7, easier = true), saved!!.rows.values.single())
    }

    // On a weighted row too, "Changed" shows what can be said at once: an easier version said
    // first is said of the row as listed, and a weight picked after keeps it. And any row
    // can be said to have been done with no weight.
    @Test
    fun aWeightedRowCanBeEasierOrDoneWithNoWeight() {
        save(today(monday), LogDraft().with(today(monday).sheet.rows[1].id, spotter.coach.RowLog(40, 2, 8)))
        var saved: LogDraft? = null
        show(today(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        val listed = "8 x deadlift"
        compose.onNodeWithContentDescription("$listed: changed").performScrollTo().performClick()
        compose.onAllNodesWithText("Logged:", substring = true).assertCountEquals(0)
        compose.onNodeWithContentDescription("$listed: easier version").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×40 · 8 reps · easier version").performScrollTo().assertIsDisplayed()
        // The stepper and the flags stay where they were when the row is first logged: nothing
        // appears above them to move them from under the thumb.
        fun top(what: String) = compose.onNodeWithContentDescription(what).fetchSemanticsNode().positionInRoot.y
        val third = "8 x tricep push-up"
        compose.onNodeWithContentDescription("$third: changed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$third: 10 pounds").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$third: clear").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$third: changed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$third: felt hard").performScrollTo()
        val before = top("$third: felt hard") - top("$third: changed")
        compose.onNodeWithContentDescription("$third: 10 pounds").performClick()
        compose.onNodeWithText("One dumbbell or two?").assertExists()
        assertEquals(before, top("$third: felt hard") - top("$third: changed"))
        compose.onNodeWithContentDescription("$third: clear").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$listed: changed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$listed: 30 pounds").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×30 · 8 reps · easier version").performScrollTo().assertIsDisplayed()
        // A row the sheet has no number for, done without the dumbbells.
        val fresh = "8 x close grip chest press (explosive)"
        // A weight picked after "No weight" is a fresh pick, with the count a pick has.
        compose.onNodeWithContentDescription("$listed: no weight").performScrollTo().performClick()
        compose.onNodeWithText("Logged: done · 8 reps · easier version").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("$listed: 30 pounds").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 2×30 · 8 reps · easier version").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("$fresh: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$fresh: no weight").performScrollTo().performClick()
        compose.onNodeWithText("Logged: done · 8 reps").performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText("One dumbbell or two?").assertCountEquals(0)
        shoot("log-no-weight-key")
        compose.onNodeWithText("Save").performClick()
        assertEquals(
            setOf(spotter.coach.RowLog(30, 2, 8, easier = true), spotter.coach.RowLog(0, null, 8)),
            saved!!.rows.values.toSet(),
        )
        // Saved, the row done with no weight is in the log and no part of the coach's history.
        save(today(saturday), saved!!)
        assertEquals(listOf(0, 30), Journal.live(log.entries()).filter { it.date == saturday }.map { it.lb }.sorted())
        assertTrue(Journal.history(log.entries(), vocabulary).none { it.date == saturday && it.load.lb != 30 })
    }

    // A weight added to a push-up: "Changed" opens the same rack, and the row is then an
    // ordinary weighted one, asked one dumbbell or two. Ticked again, it is back to nothing held.
    @Test
    fun aWeightCanBeAddedToABodyweightRow() {
        var saved: LogDraft? = null
        show(today(saturday)) { _, d -> saved = d }
        compose.onNodeWithText("Log this class").performClick()
        val row = "8 x tricep push-up"
        compose.onNodeWithContentDescription("$row: changed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: 10 pounds").performScrollTo().performClick()
        compose.onNodeWithText("One dumbbell or two?").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("$row: one dumbbell").performScrollTo().performClick()
        compose.onNodeWithText("Logged: 1×10 · 8 reps").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("$row: done as listed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row, logged: no weight").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("$row: felt hard").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: felt hard").assertIsSelected()
        compose.onNodeWithText("Save").performClick()
        assertEquals(spotter.coach.RowLog(0, null, 8, hard = true), saved!!.rows.values.single())
    }

    private fun shoot(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val colours = (0 until bitmap.width step 20).flatMap { x -> (0 until bitmap.height step 20).map { y -> bitmap.getPixel(x, y) } }.toSet()
        assertTrue("$name came back flat", colours.size > 2)
        File(out, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}

// At the largest text, the rack's last weight and the stepper's + stay on screen and big enough to tap.
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi", fontScale = 2.0f)
class LogLargeTextTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun theRackAndStepperFitAtTheLargestText() {
        val identity = Identity(Vocabulary.starting())
        val day = LocalDate.of(2026, 11, 21)
        val board = TodaysBoard.Lines(BookedClass("2G", day, day.atTime(9, 50), "Orange 60 Min 2G"), listOf("* 8 x close grip chest press (explosive)"))
        val shown = Today.of(board, emptyList(), identity, Vocabulary.starting()) as Today.Showing
        compose.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown) }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x close grip chest press (explosive): pick a weight").performClick()
        compose.onNodeWithContentDescription("8 x close grip chest press (explosive): 10 pounds").performClick()
        // The field for an exercise the board missed, and its button, are whole too.
        for (text in listOf("Exercise, as the board says it", "Add an exercise")) {
            val b = compose.onNodeWithText(text).performScrollTo().fetchSemanticsNode().boundsInRoot
            assertTrue("$text is ${b.height} high", b.right <= compose.onRoot().fetchSemanticsNode().boundsInRoot.right && b.height >= 48f * 3)
        }
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        for (label in listOf("8 x close grip chest press (explosive): 50 pounds", "more, 8 x close grip chest press (explosive): 8 reps")) {
            val plus = compose.onNodeWithContentDescription(label).performScrollTo().fetchSemanticsNode().boundsInRoot
            assertTrue("$label at ${plus.right} of ${root.right}", plus.right <= root.right && plus.width >= 48f * 3)
        }
    }
}

// On a narrower phone the rack takes another row, not narrower keys: a thumb on 40 mustn't log 35.
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
class LogNarrowPhoneTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun everyRackKeyIsWideEnoughToHit() {
        val identity = Identity(Vocabulary.starting())
        val day = LocalDate.of(2026, 11, 21)
        val board = TodaysBoard.Lines(BookedClass("2G", day, day.atTime(9, 50), "Orange 60 Min 2G"), listOf("* 8 x deadlift"))
        val shown = Today.of(board, emptyList(), identity, Vocabulary.starting()) as Today.Showing
        compose.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown) }
        compose.onNodeWithText("Log this class").performClick()
        compose.onNodeWithContentDescription("8 x deadlift: pick a weight").performClick()
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        for (lb in spotter.coach.Rack.dumbbells) {
            val key = compose.onNodeWithContentDescription("8 x deadlift: $lb pounds").performScrollTo().fetchSemanticsNode().boundsInRoot
            // xhdpi: two pixels to a dp.
            assertTrue("$lb is ${key.width / 2} dp wide", key.width >= 48f * 2 && key.height >= 48f * 2 && key.right <= root.right)
        }
    }
}

// On a short phone a row with its rack open is nearly the screen: brought into view, it keeps
// its name and the button that was tapped on show, with the rack under them.
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class LogShortPhoneTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun aRackOpenedLowOnTheScreenKeepsItsRowsName() {
        val identity = Identity(Vocabulary.starting())
        val day = LocalDate.of(2026, 11, 21)
        val lines = listOf("chest press", "squat", "front squat", "tricep push-up", "bent over row", "shoulder press", "deadlift").map { "* 8 x $it" }
        val board = TodaysBoard.Lines(BookedClass("2G", day, day.atTime(9, 50), "Orange 60 Min 2G"), lines)
        val shown = Today.of(board, emptyList(), identity, Vocabulary.starting()) as Today.Showing
        compose.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown) }
        compose.onNodeWithText("Log this class").performScrollTo().performClick()
        val row = "8 x deadlift"
        // With a rack open above, which the tap closes: the row is still found whole.
        compose.onNodeWithContentDescription("8 x chest press: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$row: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription("8 x chest press: 3 pounds").assertDoesNotExist()
        // Whole, not a sliver under the top edge.
        compose.onNodeWithText(row).assertIsDisplayed()
        val button = compose.onNodeWithContentDescription("$row: pick a weight").assertIsDisplayed().fetchSemanticsNode()
        assertEquals(button.size.height.toFloat(), button.boundsInRoot.height)
        compose.onNodeWithContentDescription("$row: 3 pounds").assertIsDisplayed()
    }

    // A rack closing above the row just ticked doesn't pull that row from under the thumb: the
    // page is scrolled back by the rack's height.
    @Test
    fun aRackClosingAboveLeavesTheTappedRowInPlace() {
        val identity = Identity(Vocabulary.starting())
        val day = LocalDate.of(2026, 11, 21)
        val lines = listOf("chest press", "squat", "front squat", "tricep push-up", "bent over row", "shoulder press", "deadlift").map { "* 8 x $it" }
        val board = TodaysBoard.Lines(BookedClass("2G", day, day.atTime(9, 50), "Orange 60 Min 2G"), lines)
        val shown = Today.of(board, emptyList(), identity, Vocabulary.starting()) as Today.Showing
        compose.setContent { HomeScreen("v", waitingBuild = null, onInstall = {}, onCopyVersion = {}, today = shown) }
        compose.onNodeWithText("Log this class").performScrollTo().performClick()
        val tick = "8 x tricep push-up: done as listed"
        fun top() = compose.onNodeWithContentDescription(tick).fetchSemanticsNode().positionInRoot.y
        compose.onNodeWithContentDescription("8 x chest press: pick a weight").performScrollTo().performClick()
        compose.onNodeWithContentDescription(tick).performScrollTo()
        val before = top()
        compose.onNodeWithContentDescription(tick).performClick()
        compose.onNodeWithContentDescription("8 x chest press: 3 pounds").assertDoesNotExist()
        compose.onNodeWithContentDescription(tick).assertIsSelected()
        assertEquals(before, top())
    }
}
