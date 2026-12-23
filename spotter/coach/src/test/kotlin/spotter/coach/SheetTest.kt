package spotter.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

// A board in the feed's shape, made of public board lines, and an invented lifter's log.
class SheetTest {
    private val identity = Identity(Vocabulary.starting())
    private fun exercise(line: String) = identity.read(BoardLine.read(line).words) as Reading.Known
    private fun logged(line: String, lb: Int, reps: List<Int>, count: Int? = 2, target: IntRange? = 8..8, easy: Boolean = false) =
        Logged(LocalDate.of(2026, 3, 1), exercise(line), Load(lb, count), target, reps, easy = easy)

    private val board = listOf(
        "**Tread / Row Block 1 - 12.5 minutes**",
        "* 3 min push (PW @ 4%+)",
        "**Floor Block 1 - 12.5 minutes circuit**",
        "* 8 x close grip chest press (explosive)",
        "* 8 x deadlift",
        "* 8 each x swing lunge with rotation",
        "* Repeat until time is called",
        "**Floor Block 2 - 9.5 minutes circuit**",
        "* 8 x tricep push-up",
        "* 8 x deadlift to bicep curl",
    )

    // The glance as the person sees it: board words, then the number, ▲ ▼ =, warnings on top.
    @Test
    fun theSheetReadsInBoardOrderWithWarningsFirst() {
        val log = listOf(
            logged("8 x close grip chest press (explosive)", 25, listOf(8, 8, 8), easy = true),
            logged("8 x deadlift", 40, listOf(8, 8, 8), easy = true),
            logged("8 x bicep curl", 20, listOf(8, 8, 7)),
        )
        val text = Sheet.make(board, log, identity).text()
        assertEquals(
            """
            ! 8 each x swing lunge with rotation: not sure what this is (unknown words)
            == floor block 1 - 12.5 minutes circuit
            8 x close grip chest press (explosive)  2×30 ▲
            8 x deadlift  2×45 ▲
            8 each x swing lunge with rotation  ?
            == floor block 2 - 9.5 minutes circuit
            8 x tricep push-up  no weight
            8 x deadlift to bicep curl  2×20 new
            """.trimIndent(),
            text,
        )
    }

    // Trap 2: a combo's part takes a number only from that part done the same way.
    @Test
    fun aComboPartCountsOnlyOnTheSameImplement() {
        val log = listOf(logged("8 x bicep curl", 20, listOf(8, 8, 8)))
        val ybell = Sheet.make(listOf("8 x y-bell high row to bicep curl"), log, identity).rows.single()
        assertEquals(Suggestion.NoNumber.NEW, ybell.suggestion)
        // A part with no number leaves the combo without one, rather than the other part's guess.
        val plain = Sheet.make(listOf("8 x squat to bicep curl"), log, identity).rows.single()
        assertEquals(Suggestion.NoNumber.NEW, plain.suggestion)
        assertTrue(plain.warnings.single().contains("squat"))
        // Parts held differently share no number.
        val mixed = listOf(logged("8 x goblet squat", 30, listOf(8, 8, 8), count = 1), logged("8 x dumbbells shoulder press", 15, listOf(8, 8, 8)))
        assertTrue(Sheet.make(listOf("8 x goblet squat to dumbbells shoulder press"), mixed, identity).rows.single().suggestion is Suggestion.NoNumber)
    }

    // A part that twinged holds the combo at what twinged, with the warning on the row (trap 3:
    // it never raises a number), and a bodyweight part neither blocks nor gets a warning.
    @Test
    fun aComboWithAPartThatTwingedIsHeldThere() {
        val log = listOf(
            logged("8 x deadlift", 30, listOf(8, 8, 8), easy = true),
            Logged(LocalDate.of(2026, 3, 2), exercise("8 x high pull"), Load(15, 2), 8..8, listOf(8, 8, 8), hurt = true),
        )
        val twinged = Sheet.make(listOf("8 x deadlift to high pull"), log, identity).rows.single()
        assertEquals(Load(15, 2), (twinged.suggestion as Suggestion.Weight).load)
        assertEquals(listOf("it twinged last time at 2×15"), twinged.warnings)
        // The deadlift felt easy at 30 and has earned 35: the combo, never done, stays at 30.
        val pushUp = Sheet.make(listOf("8 x deadlift to push-up"), log, identity).rows.single()
        assertEquals(Load(30, 2), (pushUp.suggestion as Suggestion.Weight).load)
        assertTrue(pushUp.warnings.isEmpty())
    }

    // A combo that hurt at the lightest dumbbell has no number, and its other wording doesn't
    // get one from its parts instead. The last weight held is the shared history's too.
    @Test
    fun aCombosNoNumberStandsInItsOtherWording() {
        val log = listOf(
            logged("8 x lateral lunge", 20, listOf(8, 8)),
            logged("8 x upright row", 15, listOf(8, 8)),
            Logged(LocalDate.of(2026, 3, 2), exercise("8 x alt lateral lunge to upright row"), Load(3, 2), 8..8, listOf(4), hurt = true, stopped = true),
        )
        for (line in listOf("8 x alt lateral lunge to upright row", "8 x lateral lunge to upright row")) {
            val row = Sheet.make(listOf(line), log, identity).rows.single()
            assertTrue(line, row.suggestion is Suggestion.NoNumber && !(row.suggestion as Suggestion.NoNumber).new)
        }
        // Nor when it was held another way, which the coach doesn't count: still not the parts'.
        val oneDumbbell = log.dropLast(1) + Logged(LocalDate.of(2026, 3, 2), exercise("8 x alt lateral lunge to upright row"), Load(10, 1), 8..8, listOf(8, 8))
        assertEquals(Suggestion.NoNumber.NEW, Sheet.make(listOf("8 x lateral lunge to upright row"), oneDumbbell, identity).rows.single().suggestion)
        val floor = Sheet.make(listOf("8 x floor chest press"), listOf(logged("8 x chest press", 25, listOf(8, 8))), identity).rows.single()
        assertEquals(Load(25, 2), floor.lastHeld)
    }

    // Trap 6: bodyweight rows want no weight; a bare line does, banded or not, since a band
    // pulls across the lift and says nothing of what is held. A walk in a band is the band's.
    @Test
    fun bodyweightRowsWantNoWeightAndABandDoesNotDecide() {
        val none = listOf("8 x bodyweight squat", "8 x low band lateral walk", "8 x mid band TRX low row", "8 x low band high plank alt toe tap",
            "6 x low band squat to lateral leg lift", "8 x push-up", "8 x TRX low row", "30 sec of squat hold", "8 x squat pulses", "8 x v-up")
        Sheet.make(none, emptyList(), identity).rows.forEach { assertNull(it.shown, it.suggestion) }
        val some = listOf("5 x squat", "8 x banded squat", "8 x mid band upright row", "8 x dumbbell burpee", "8 each x low band single leg hold with single arm shoulder press", "30 sec of goblet squat hold")
        Sheet.make(some, emptyList(), identity).rows.forEach { assertEquals(it.shown, Suggestion.NoNumber.NEW, it.suggestion) }
    }

    // Trap 8 and trap 7: a ladder's number is for its first round; "12 total" is 6 a side.
    @Test
    fun theTargetIsRepsASideForTheFirstRound() {
        val rows = Sheet.make(listOf("10 / 8 / 6 x squat", "12 total x alt reverse lunge", "6 / 8 / 10 total x goblet alt lateral lunge"), emptyList(), identity).rows
        assertEquals(10..10, rows[0].target)
        assertEquals(6..6, rows[1].target)
        // A ladder in totals is a side's half too (from the corpus).
        assertEquals(3..3, rows[2].target)
    }

    // An imported load with no count takes the row's count when the row's words fix it.
    @Test
    fun anUnknownCountTakesTheRowsWhenItsWordsFixIt() {
        val log = listOf(logged("8 x goblet squat", 40, listOf(8, 8, 8), count = null, easy = true))
        val row = Sheet.make(listOf("8 x goblet squat"), log, identity).rows.single()
        assertEquals(Load(45, 1), (row.suggestion as Suggestion.Weight).load)
        val bare = Sheet.make(listOf("8 x squat"), listOf(logged("8 x squat", 40, listOf(8, 8, 8), count = null, easy = true)), identity)
        assertEquals("45 lb each (count?)", (bare.rows.single().suggestion as Suggestion.Weight).load.label)
    }

    // Trap 9: a borrowed board says so, so leaving its rows blank is normal.
    @Test
    fun aBorrowedBoardSaysSo() {
        val text = Sheet.make(listOf("8 x squat"), emptyList(), identity, borrowedFrom = "3G").text()
        assertTrue(text.startsWith("Borrowed from the 3G board"))
    }

    @Test
    fun aBigJumpShowsItsTest() {
        val log = listOf(logged("8 x bicep curl", 12, listOf(8, 8, 8), easy = true))
        assertTrue(Sheet.make(listOf("8 x bicep curl"), log, identity).text().endsWith("2×12 = · try 15 if set 1 felt easy"))
    }

    // From the 2026-11-20 board: a complex inside a floor block stays under it, and a row block
    // is a block of its own.
    @Test
    fun aComplexStaysInsideItsBlock() {
        val lines = listOf("**Floor Block 1 - 10 minutes**", "Back-to-back complex:", "* 8 x deadlift", "**Floor Block 2 - 10 minutes**", "Back-to-back complex:", "* 8 x squat", "**Row Block - 2.5 minutes**")
        val rows = Sheet.make(lines, emptyList(), identity).rows
        assertEquals(listOf("floor block 1 - 10 minutes · back-to-back complex", "floor block 2 - 10 minutes · back-to-back complex"), rows.map { it.block })
    }

    // Reps changed but the rules held: the glance says =, not ▼.
    @Test
    fun aChangeOfRepsIsNotADrop() {
        val log = listOf(logged("8 x squat", 20, listOf(8, 8, 7)))
        val row = Sheet.make(listOf("12 x squat"), log, identity).rows.single()
        assertEquals(Change.SAME, (row.suggestion as Suggestion.Weight).change)
    }

    // One leg is 0.6 of what the legs move; a curl on one leg is only a balance, and starts at
    // the lighter guess for a harder way of doing a lift: 0.8 of 15, down to the rack.
    @Test
    fun aBalanceCurlStartsALittleLighter() {
        val log = listOf(logged("8 x bicep curl", 15, listOf(8, 8, 8)))
        val curl = Sheet.make(listOf("8 each x balance bicep curl"), log, identity).rows.single().suggestion as Suggestion.Weight
        assertEquals(listOf(Load(12, 2), Change.EST), listOf(curl.load, curl.change))
    }

    // Logging finds its row by id: a row keeps it when the board gains or loses rows around it,
    // and a line repeated in a block gets one per repeat.
    @Test
    fun aRowsIdSurvivesTheBoardChangingAroundIt() {
        val kept = Sheet.make(board, emptyList(), identity).rows
        val fetched = Sheet.make(board.take(3) + "* 8 x squat" + board.drop(3), emptyList(), identity).rows
        val deadlift = kept.first { it.shown == "8 x deadlift" }
        assertEquals(deadlift.id, fetched.first { it.shown == "8 x deadlift" }.id)
        assertTrue(kept.indexOf(deadlift) != fetched.indexOfFirst { it.id == deadlift.id })
        // A board fixed after posting: a capital, a double space, the block's minutes.
        val edited = Sheet.make(listOf("**Floor Block 1 - 13 minutes circuit**", "* 8 x close grip chest press (explosive)", "* 8 x  Deadlift"), emptyList(), identity).rows
        assertEquals(deadlift.id, edited.first { it.shown.endsWith("Deadlift") }.id)
        // The count is part of the row.
        assertTrue(Sheet.make(listOf("**Floor Block 1 - 12.5 minutes circuit**", "* 10 x deadlift"), emptyList(), identity).rows.single().id != deadlift.id)
        val twice = Sheet.make(listOf("**Floor Block 1**", "* 8 x squat", "* 8 x deadlift", "* 8 x squat", "**Floor Block 2**", "* 8 x squat"), emptyList(), identity).rows
        assertEquals(4, twice.map { it.id }.toSet().size)
        // Ids are stored in the log: their format is fixed here, apart from the code's names.
        assertEquals("floor block 1 / reps 8-8 plain deadlift / 1", deadlift.id)
        assertEquals(" / ladder 10/8/6 plain squat / 1", Sheet.make(listOf("10 / 8 / 6 x squat"), emptyList(), identity).rows.single().id)
        assertEquals(" / timed 30 goblet squat hold / 1", Sheet.make(listOf("30 sec of goblet squat hold"), emptyList(), identity).rows.single().id)
    }

    // What logging shows back: what Spotter read, and why the number, for each kind of row.
    @Test
    fun eachRowSaysWhatWasReadAndWhy() {
        val log = listOf(logged("8 x deadlift", 40, listOf(8, 8, 8), easy = true))
        val rows = Sheet.make(listOf("8 x deadlift", "8 x close grip chest press", "20 x deadlift", "8 x push-up", "8 x zorbing"), log, identity).rows
        val (deadlift, press, far, pushUp, unknown) = rows
        assertEquals("deadlift", deadlift.understood)
        assertEquals(listOf("clean at 2×40: up a dumbbell"), deadlift.why)
        assertEquals("chest press [grip=close]", press.understood)
        assertEquals(listOf("Nothing logged for this exercise yet, and no sound link to one that has: start light."), press.why)
        // A gap with its own reason says that reason, not the one for a new exercise.
        assertEquals(listOf("last time was 8 reps and this is 20 reps: no sound conversion"), far.why)
        assertEquals(listOf("Done without a weight."), pushUp.why)
        assertEquals("not sure: unknown words (zorbing)", unknown.understood)
        assertEquals(listOf("Not sure what this is, so no number."), unknown.why)
    }

    // The feed writes "&" as "&amp;": the row shows the board's words, not its markup.
    @Test
    fun aRowShowsAnAmpersandAsOne() {
        val row = Sheet.make(listOf("* 8 x squat &amp; press"), emptyList(), identity).rows.single()
        assertEquals("8 x squat & press", row.shown)
    }

    // A bench tap squat is the squat, with the bench marking the depth: it starts at what the
    // squat holds, each way, and the bench in its name costs it nothing. A front squat starts
    // lighter than a squat, and a curl "to stand" is the curl, since standing up holds nothing
    // of its own. An invented lifter; the lines are a board's own (5 December 2026).
    @Test
    fun aTappedSquatAndACurlToStandTakeTheLiftsNumber() {
        fun row(line: String, log: List<Logged>) = Sheet.make(listOf(line), log, identity).rows.single()
        fun load(line: String, log: List<Logged>) = (row(line, log).suggestion as? Suggestion.Weight)?.load
        val front = listOf(logged("8 x front squat", 25, listOf(8, 8)))
        val squat = listOf(logged("8 x squat", 25, listOf(8, 8)))
        val tapped = "8 x bench tap front squat"
        assertEquals(Load(25, 2), load(tapped, front))
        // The board's own line, a range: weighed at its middle, eight, so the weight stands.
        assertEquals(Load(25, 2), load("6 - 10 x bench tap front squat, rest", front))
        // The squat takes a front squat's weight as it stands, a floor.
        assertEquals(Load(25, 2), load("8 x squat", front))
        // With both logged, each tapped squat follows its own lift, not the other's.
        val both = listOf(logged("8 x squat", 40, listOf(8, 8)), logged("8 x front squat", 20, listOf(8, 8)))
        assertEquals(Load(40, 2), load("8 x bench tap squat", both))
        assertEquals(Load(20, 2), load(tapped, both))
        // "Bench tap squat" and "tap squat" are one history.
        assertEquals(exercise("8 x tap squat").weightKey, exercise("8 x bench tap squat").weightKey)
        assertEquals(Load(25, 2), load("8 x front squat", listOf(logged("8 x bench tap front squat", 25, listOf(8, 8)))))
        assertEquals(Load(25, 2), load("8 x bench tap squat", squat))
        // From the plain squat, the lighter guess: 0.8 of 25, down to the rack.
        assertEquals(Load(20, 2), load("8 x front squat", squat))
        assertEquals(Load(20, 2), load(tapped, squat))
        // Nothing upwards from nothing: with no squat logged it is still new.
        assertTrue(row(tapped, emptyList()).suggestion is Suggestion.NoNumber)
        val curl = listOf(logged("8 x seated hammer curl", 12, listOf(8, 8)))
        val toStand = row("8 x seated hammer curl to stand", curl)
        assertEquals(Load(12, 2), (toStand.suggestion as Suggestion.Weight).load)
        assertTrue(toStand.warnings.none { "stand" in it })
        // The board's own line gets what the same range of the curl alone gets, and so does
        // one that names the dumbbells.
        assertEquals(Load(12, 2), load("6 - 10 x seated hammer curl to stand, rest", curl))
        assertEquals(load("6 - 10 x seated hammer curl, rest", curl), load("6 - 10 x seated hammer curl to stand, rest", curl))
        assertEquals(Load(12, 2), load("8 x dumbbell seated hammer curl to stand", curl))
        // A step up the press has earned is the press's to take first: the combo, never done,
        // stays at what was lifted.
        val press = listOf(logged("8 x seated shoulder press", 25, listOf(8, 8), easy = true))
        assertEquals(Load(30, 2), load("8 x seated shoulder press", press))
        assertEquals(Load(25, 2), load("8 x seated shoulder press to stand", press))
        // Nor what it was lifted at for fewer reps: 35 for six is worth 30 for eight.
        val heavier = listOf(
            logged("8 x deadlift", 30, listOf(8, 8, 8), easy = true),
            Logged(LocalDate.of(2026, 3, 2), exercise("6 x deadlift"), Load(35, 2), 6..6, listOf(6, 6, 6)),
        )
        assertEquals(Load(30, 2), load("8 x deadlift to push-up", heavier))
        // A weight off the rack is held to the dumbbell under it.
        assertEquals(Load(25, 2), load("8 x deadlift to push-up", listOf(logged("8 x deadlift", 26, listOf(8, 8, 8), easy = true))))
        // A line where standing up is all that could hold a weight has no number, and reads.
        assertTrue(row("8 x bodyweight squat to dumbbell stand", emptyList()).suggestion !is Suggestion.Weight)
    }

    // A timed set of a lift only logged by its reps gets an estimate (madCode, 2026-12-21):
    // about six seconds a rep, so a minute is ten reps' weight. Over twelve reps the
    // sums stop, so it is twelve reps' weight and a dumbbell less. No step up the lift has
    // earned, and once the timed row itself is logged, what was held then is the number.
    @Test
    fun aTimedSetIsWeighedByTheRepsItsTimeHolds() {
        fun row(line: String, log: List<Logged>) = Sheet.make(listOf(line), log, identity).rows.single()
        fun weight(line: String, log: List<Logged>) = row(line, log).suggestion as? Suggestion.Weight
        val curls = listOf(logged("8 x bicep curl", 20, listOf(8, 8)))
        val minute = weight("1 min of bicep curls", curls)!!
        assertEquals(Load(15, 2), minute.load)
        assertEquals(Change.EST, minute.change)
        assertEquals("an estimate: 60 sec is about 10 reps, and this is your weight for 10", minute.reasons.first())
        // Thirty seconds is five reps, fewer than the eight logged: what was lifted, no more.
        val thirty = weight("30 sec of bicep curls", curls)!!
        assertEquals(Load(20, 2), thirty.load)
        assertEquals(Change.EST, thirty.change)
        // Where the sum for fewer reps comes out heavier, the row says it is held back.
        val twelve = listOf(logged("12 x bicep curl", 20, listOf(12, 12), target = 12..12))
        val short = weight("18 sec of bicep curls", twelve)!!
        assertEquals(Load(20, 2), short.load)
        assertEquals(listOf("an estimate: 18 sec is about 3 reps, and this is your weight for 3", "held at what you last lifted: fewer reps don't raise an estimate"), short.reasons)
        // Ninety seconds is about fifteen: twelve reps' weight is 15 too, and one under is 12.
        val longer = weight("90 sec of bicep curls", curls)!!
        assertEquals(Load(12, 2), longer.load)
        assertEquals("an estimate: 90 sec is about 15 reps, and this is a dumbbell under your weight for 12", longer.reasons.first())
        // Two minutes is about twenty, eight past twelve: still one under. Two and a half
        // is two under, and four minutes is more reps than a guess can stand on.
        assertEquals(Load(12, 2), weight("2 min of bicep curls", curls)!!.load)
        val long = weight("150 sec of bicep curls", curls)!!
        assertEquals(Load(10, 2), long.load)
        assertEquals("an estimate: 150 sec is about 25 reps, and this is 2 dumbbells under your weight for 12", long.reasons.first())
        assertNull(weight("4 min of bicep curls", curls))
        // A carry is walked, not counted.
        assertNull(weight("30 sec of farmer's carry", listOf(logged("8 x farmer's carry", 40, listOf(8)))))
        // A kettlebell's 26 is "as listed" at its own twelve reps, not a dumbbell further down.
        val bell = listOf(Logged(LocalDate.of(2026, 3, 2), exercise("12 x kettlebell swing"), Load(26, 1), 12..12, listOf(12, 12)))
        assertEquals(26, weight("72 sec of kettlebell swing", bell)?.held)
        assertNull(weight("90 sec of kettlebell swing", bell)!!.held)
        // Fewer reps than its twelve: still the dumbbell under the bell, and the bell "as listed".
        assertEquals(Load(25, 1), weight("30 sec of kettlebell swing", bell)!!.load)
        assertEquals(26, weight("30 sec of kettlebell swing", bell)!!.held)
        // After a twinge the row keeps the warning and drops the sum that named a heavier number.
        val sore = listOf(logged("12 x bicep curl", 20, listOf(12, 12), target = 12..12).copy(hurt = true))
        val careful = row("30 sec of bicep curls", sore)
        assertEquals(Load(20, 2), (careful.suggestion as Suggestion.Weight).load)
        assertTrue(careful.suggestion.reasons.none { "25" in it })
        assertTrue(careful.warnings.isNotEmpty())
        // Too short to count reps in, or nothing logged for the lift: no number.
        assertNull(weight("15 sec of bicep curls", curls))
        assertNull(weight("30 sec of bicep curls", emptyList()))
        // The curl felt easy at twelve and has earned 30: the timed set, never done, stays at 25.
        val easy = listOf(logged("12 x bicep curl", 25, listOf(12, 12), target = 12..12, easy = true))
        assertEquals(Load(30, 2), weight("12 x bicep curl", easy)!!.load)
        assertEquals(Load(25, 2), weight("72 sec of bicep curls", easy)!!.load)
        // Easy twice at 20, the counted row offers 25 as a test; the estimate offers nothing.
        val twice = listOf(1, 2).map { logged("8 x bicep curl", 20, listOf(8, 8), easy = true) }
        assertEquals(1, weight("48 sec of bicep curls", twice)!!.reasons.size)
        // Logged as a timed set at 15, that is its number from then on, and not an estimate.
        val done = curls + Logged(LocalDate.of(2026, 3, 2), exercise("30 sec of bicep curls"), Load(15, 2), null, emptyList())
        val after = weight("30 sec of bicep curls", done)!!
        assertEquals(Load(15, 2), after.load)
        assertEquals(Change.SAME, after.change)
    }

    // A twist, a leg held out, or getting up from a sit-up comes along with the lift and holds
    // what it holds: the row takes the lift's number, a step lighter where the extra makes
    // it harder. A second real lift with no number of its own still leaves the row without.
    @Test
    fun aPartThatOnlyComesAlongTakesTheLiftsNumber() {
        fun row(line: String, log: List<Logged>) = Sheet.make(listOf(line), log, identity).rows.single()
        fun load(line: String, log: List<Logged>) = (row(line, log).suggestion as? Suggestion.Weight)?.load
        val log = listOf(
            logged("8 x goblet reverse lunge", 25, listOf(8, 8), count = 1),
            logged("8 x chest press", 25, listOf(8, 8)),
            logged("8 x shoulder press", 15, listOf(8, 8)),
            logged("8 x lateral lunge", 20, listOf(8, 8), count = 1),
        )
        // 0.8 of 25, down to the rack, and it says why.
        val twist = row("8 x goblet reverse lunge with torso rotation", log)
        assertEquals(Load(20, 1), (twist.suggestion as Suggestion.Weight).load)
        assertTrue(twist.warnings.isEmpty())
        assertTrue((twist.suggestion as Suggestion.Weight).reasons.any { "torso rotation" in it })
        assertEquals(Load(20, 1), load("6 each x single arm chest press with leg extension, rest", log))
        assertEquals(Change.EST, (twist.suggestion as Suggestion.Weight).change)
        // A pair at the sides can't be twisted with: one dumbbell, at 0.8 of one of them.
        val pair = log + logged("8 x split squat", 25, listOf(8, 8))
        assertEquals(Load(20, 1), load("8 each x split squat with torso rotation", pair))
        // A press keeps its pair and turns at the top.
        assertEquals(Load(12, 2), load("8 total x alt shoulder press with rotation", log))
        assertNull(load("8 x good morning with leg extension", log + logged("8 x good morning", 25, listOf(8, 8), count = 1)))
        // A leg held out under a bridge is a one-legged bridge, not a bridge made a bit harder.
        assertNull(load("8 x glute bridge with leg extension", log + logged("8 x glute bridge", 40, listOf(8, 8), count = 1)))
        // The twist names a bell of its own: not the lunge's dumbbell.
        assertNull(load("8 x goblet reverse lunge with y-bell torso rotation", log))
        // Up from a sit-up and into a press: the press's weight as it stands.
        assertEquals(Load(15, 2), load("8 x dumbbell sit-up to stand to shoulder press", log))
        // An upright row is a lift of its own, and lighter than the lunge: no number until it has one.
        val two = row("8 each x lateral lunge to single arm upright row", log)
        assertTrue(two.suggestion is Suggestion.NoNumber)
        assertEquals(listOf("no number for the upright row yet"), two.warnings)
        // Alone on a line, a twist is its own exercise.
        assertTrue(row("8 x torso rotation", log).suggestion !is Suggestion.Weight)
    }
}
