package spotter.coach

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import java.time.LocalDate

/** One history row as the coach reads it, with the class it was logged in. */
data class Imported(
    val logged: Logged, val className: String?, val line: String?,
    /** Neither the line nor the row said how many dumbbells: the owner's counts file did. */
    val countRuled: Boolean = false,
    /** Nobody said, the counts file included: the lift's usual number was taken ([Movement.usual]). */
    val countAssumed: Boolean = false,
    /** Where in the file the row is, so a class's rows can be shown in the order they were done. */
    val at: Int = 0,
)

/**
 * Reads gym-coach's `history.jsonl` (docs/HISTORY-FORMAT.md) into the coach's own history.
 *
 * A row becomes history only when all of it can be read: the exercise by Spotter's own lists,
 * the weight, and what the reps were against. Anything less is left out and counted by reason,
 * because a half-read row would put a number on the sheet that nothing later could tell from a
 * sound one. The file is someone's training data: nothing from it is logged or kept here.
 */
object HistoryImport {
    /** Why a row isn't in the history. */
    enum class Left {
        /** Not a JSON object, or no date it could have been logged on. */
        UNREADABLE,
        /** Beyond [MAX_LINES]: the oldest lines of a file too long to be a history. */
        TOO_MANY,
        /** Marked skipped: it wasn't done. */
        SKIPPED,
        /** Bodyweight, timed with nothing held, or the weight wasn't said. */
        NO_WEIGHT,
        /** No weight it could have been: lighter than the lightest dumbbell, over [MAX_LB], or a "dumbbell" heavier than any. */
        OFF_RACK,
        /** An easier version was done than the one the line names, so it isn't that exercise's set. */
        EASIER,
        /** Form broke down, so the reps aren't to be trusted: gym-coach never builds on such a row either. */
        BROKE_DOWN,
        /** Spotter's lists don't name the exercise in full. */
        NOT_NAMED,
        /** The reps can't be set against what was asked, so the set can't be called clean or short. */
        REPS_UNCLEAR,
    }

    data class Result(
        val rows: List<Imported>,
        val left: Map<Left, Int>,
        val all: List<Row> = emptyList(),
        /**
         * The rows left out, as the file has them: no part of the coach's history, but part of
         * the class they were in, for looking back at it.
         */
        val others: List<Row> = emptyList(),
    ) {
        val logged: List<Logged> get() = rows.map { it.logged }
    }

    /**
     * A row of the file as it stands, read or not, for [Replay]: grading the coach needs what
     * was lifted on the rows it couldn't read too, since a blank row counts against it.
     */
    data class Row(
        val date: LocalDate,
        val className: String?,
        /** The line as written, or the name an old row was filed under. */
        val line: String?,
        /** One dumbbell's weight as the file has it, not brought down to the rack. */
        val weight: Double?,
        val reps: Int?,
        val skipped: Boolean,
        /** A timed or bodyweight row finished. */
        val done: Boolean,
        val hurt: Boolean,
        val easy: Boolean,
        val hard: Boolean,
        val easier: Boolean,
        /** What the coach made of it; null when [left] says why it made nothing. */
        val logged: Logged?,
        val left: Left?,
        /** Where in the file the row is. */
        val at: Int = 0,
    )

    /** Heavier than anything held in a class; a typing slip past it isn't history. */
    const val MAX_LB = 150

    /** More than any history holds; a file built to exhaust memory stops here. */
    const val MAX_LINES = 200_000

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * [today] bounds the dates: a row dated after it was never logged, and would outrank every
     * real one. [everyRow] also keeps each row as the file has it ([Result.all]), which only the
     * replay wants: on a phone it would hold a second copy of a history in memory for nothing.
     * [counts] is the owner's own rulings on how many dumbbells, for the rows that don't say.
     */
    fun read(text: String, identity: Identity, today: LocalDate, everyRow: Boolean = true, counts: DumbbellCounts = DumbbellCounts.NONE): Result {
        val rows = mutableListOf<Imported>()
        val all = mutableListOf<Row>()
        val left = sortedMapOf<Left, Int>()
        // A byte-order mark some editors put first would cost the first row.
        val lines = text.removePrefix("\uFEFF").lineSequence().filter { it.isNotBlank() }.toList()
        // The file is appended to, so the newest rows are last: those are the ones to keep.
        if (lines.size > MAX_LINES) left[Left.TOO_MANY] = lines.size - MAX_LINES
        val others = mutableListOf<Row>()
        lines.takeLast(MAX_LINES).forEachIndexed { at, line ->
            val o = line.takeIf { it.length <= MAX_ROW }?.let { runCatching { json.parseToJsonElement(it) as? JsonObject }.getOrNull() }
            val date = o?.let { date(it, today) }
            val row = if (o == null || date == null) Left.UNREADABLE else row(o, date, identity, counts)
            when (row) {
                is Left -> left.merge(row, 1, Int::plus)
                is Imported -> rows += row.copy(at = at)
            }
            if (o != null && date != null && (everyRow || row is Left)) {
                val whole = Row(
                    date, o.string("class"), o.string("line")?.takeIf { it.isNotBlank() } ?: filedAs(o), o.number("weight")?.takeIf { it > 0 }, o.int("reps"),
                    o.flag("skipped"), o.flag("done"), o.flag("hurt"), o.flag("easy"), o.flag("hard"), o.flag("easier"),
                    (row as? Imported)?.logged, row as? Left, at,
                )
                if (everyRow) all += whole
                if (row is Left) others += whole
            }
        }
        // Appended roughly by date, not strictly: the coach reads history in date order.
        return Result(rows.sortedBy { it.logged.date }, left, all.sortedBy { it.date }, others)
    }

    private fun date(o: JsonObject, today: LocalDate): LocalDate? =
        o.string("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() }?.takeIf { it <= today && it.year >= 2000 }

    // The name an old row was filed under: its exercise, or a combo's parts.
    private fun filedAs(o: JsonObject): String? = filed(o).takeIf { it.isNotEmpty() }?.joinToString(" to ")

    private fun filed(o: JsonObject): List<String> =
        o.string("exercise")?.let(::listOf) ?: (o["components"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.content }.orEmpty()

    // An Imported, or the reason there isn't one.
    private fun row(o: JsonObject, date: LocalDate, identity: Identity, counts: DumbbellCounts): Any {
        if (o.flag("skipped")) return Left.SKIPPED
        val weight = o.number("weight")?.takeIf { it > 0 } ?: return Left.NO_WEIGHT
        // A whole number of pounds is what was held, on the dumbbell rack or not: a kettlebell
        // weighs 26 or 53 (madCode, 2026-11-28). A half pound is someone's sum: down to a
        // dumbbell that exists, never up, so 22.5 is read as 20.
        // Nothing lighter than the lightest dumbbell, nothing past [MAX_LB]; and a row that says
        // it was a dumbbell can't be heavier than the heaviest: that is a total, or a slip.
        val dumbbell = (o["variant"] as? JsonObject)?.string("implement") in setOf("dumbbell", "double_dumbbell", "single_dumbbell")
        if (weight < Rack.dumbbells.first() || weight > MAX_LB || (dumbbell && weight > Rack.dumbbells.last())) return Left.OFF_RACK
        val lb = if (weight % 1.0 == 0.0) weight.toInt() else Rack.atMost(weight) ?: return Left.OFF_RACK
        if (o.string("breakdown") != null) return Left.BROKE_DOWN
        if (o.flag("easier")) return Left.EASIER

        val written = o.string("line")
        val line = written?.let(BoardLine::read)
        // The line as written says most; an old row has only the name it was filed under.
        val words = line?.words ?: filedAs(o)
        val exercise = words?.let { identity.read(it) } as? Reading.Known ?: return Left.NOT_NAMED

        val variant = o["variant"] as? JsonObject
        // A name that fixes the count wins (a goblet squat is one dumbbell, a single-arm press
        // one): the row's own hint is filled in by default and says "two" on single-arm lines.
        // Where the name says nothing the hint is the next word. Where neither says, the
        // owner's counts file, by the name the row is filed under; else the count stays unknown.
        val implement = variant?.string("implement")
        val said = Sheet.rowCount(exercise) ?: when (implement) {
            "double_dumbbell" -> 2
            "single_dumbbell", "ybell" -> 1
            else -> null
        }
        // The file rules on dumbbells nobody counted. Where the row or its words name something
        // else held (a kettlebell, a Y-bell, a TRX), or a combo's parts say different counts,
        // somebody did say, and it has no word.
        val unsaid = implement in setOf(null, "dumbbell") && exercise.parts.all { it.implement in setOf(null, "dumbbell") && it.variations["arms"] != "single" }
        val ruled = if (unsaid) counts.count(filed(o), written) else null
        // Last, the number the lift is usually done with, where the list gives one: a guess,
        // counted apart so the screen can say how many rows rest on it. One lift only: a
        // combo's parts needn't be held alike.
        val usual = if (unsaid && said == null && ruled == null) usual(exercise, variant, filed(o), counts) else null
        val count = said ?: ruled ?: usual
        val reps = o.int("reps")
        val asked = o.int("prescribed_reps")
        // Not finished, though the reps may not show it: read as "felt hard", which delays a step.
        val hard = o.flag("hard") || o.flag("incomplete")
        val flags = Flags(o.flag("hurt"), hard, o.flag("easy") && !hard)
        val load = Load(lb, count)
        val logged = when (val scheme = line?.scheme) {
            is Scheme.Reps -> {
                val target = scheme.perSide()
                val done = if (reps == null) emptyList() else listOf(perSide(reps, asked, scheme, target) ?: return Left.REPS_UNCLEAR)
                Logged(date, exercise, load, target, done, hurt = flags.hurt, hard = flags.hard, easy = flags.easy)
            }
            is Scheme.Ladder -> {
                val rounds = scheme.perSide()
                if (rounds.any { it < 1 }) return Left.REPS_UNCLEAR
                val short = if (reps != null && asked != null) maxOf(0, asked - reps) else 0
                // Asked as a round's own total ("10 / 8 / 6 total", asked 10): both sides were
                // counted, so the shortfall is halved, upwards.
                val bothSides = scheme.count == Count.TOTAL && asked in scheme.rounds && asked !in rounds
                val off = -(if (bothSides) (short + 1) / 2 else short)
                // One weight for the whole ladder, its heaviest. Which round the row's numbers
                // are for isn't said, so a shortfall is put on the last; a ladder read this way
                // never raises a number, so the choice only tells a near miss from a miss.
                val done = if (reps == null) emptyList() else rounds.dropLast(1) + maxOf(0, rounds.last() + minOf(0, off))
                Logged(date, exercise, load, rounds.first().let { it..it }, done, hurt = flags.hurt, hard = flags.hard, easy = flags.easy, ladder = rounds, heaviestOnly = true)
            }
            is Scheme.Timed, Scheme.AsManyAsPossible -> Logged(date, exercise, load, null, emptyList(), hurt = flags.hurt, hard = flags.hard, easy = flags.easy)
            null -> {
                // No line to read the reps from: only what the row itself says was asked.
                if (reps == null || asked == null || asked < 1) return Left.REPS_UNCLEAR
                Logged(date, exercise, load, asked..asked, listOf(reps), hurt = flags.hurt, hard = flags.hard, easy = flags.easy)
            }
        }
        return Imported(logged, o.string("class"), written, countRuled = said == null && ruled != null, countAssumed = usual != null)
    }

    /**
     * The number of dumbbells the plain lift is usually done with, for a row nobody counted.
     * Only the plain lift: a sumo or one-legged deadlift is as often one dumbbell, a triceps
     * extension lying on a bench is two, and a row the file marks one-armed or one-legged isn't
     * the usual way either. And never where the owner's file has a rule for the lift that
     * didn't fit this line: their silence there is deliberate.
     */
    private fun usual(exercise: Reading.Known, variant: JsonObject?, filed: List<String>, counts: DumbbellCounts): Int? {
        val part = exercise.parts.singleOrNull() ?: return null
        val usual = Estimated.usual(part) ?: return null
        val bothSides = variant?.string("arms") in setOf(null, "both") && variant?.string("stance") in setOf(null, "both", "none")
        val owners = (filed + part.movement.name).any(counts::rulesOn)
        return usual.takeIf { bothSides && !owners }
    }

    /**
     * The reps done, a side, from the row's two numbers. The row doesn't say whether they count
     * a side or both sides, so the asked number is matched to the line: against "12 total" an
     * asked 6 is a side and an asked 12 is both. Where that can't be told, null: 10 reported
     * against "12 total" may be five a side, one short, or ten a side.
     */
    private fun perSide(reps: Int, asked: Int?, scheme: Scheme.Reps, target: IntRange): Int? {
        val halves = scheme.count == Count.TOTAL
        val sided = scheme.count != Count.PLAIN
        return when {
            // "1 total" is no reps a side: nothing to hold a set against.
            target.first < 1 -> null
            // Both sides counted: 8 of 12 total is 4 a side. The shortfall is halved upwards,
            // so one short of an odd total ("5 total", 4 done) is still one short.
            halves && asked == scheme.low && asked != target.first ->
                if (reps < asked) maxOf(0, target.first - (asked - reps + 1) / 2) else target.first + (reps - asked) / 2
            // Nothing asked on the row: only a number the line itself could have asked for.
            asked == null -> reps.takeIf { !halves && it in target }
            asked != target.first -> null
            // A side. More than a side was asked may be both sides counted: twice what was
            // asked is the set done as asked, and anything else can't be told.
            !sided || reps <= target.first -> reps
            // Twice what a side was asked: the set as asked with both sides counted, unless a
            // wide range ("4 - 8 each") could also have asked for that many a side.
            reps == 2 * target.first -> target.first.takeIf { reps > target.last }
            reps <= target.last -> reps
            else -> null
        }
    }

    private class Flags(val hurt: Boolean, val hard: Boolean, val easy: Boolean)

    private const val MAX_ROW = 20_000

    private fun JsonObject.prim(key: String): JsonPrimitive? = (this[key] as? JsonPrimitive)?.takeIf { it !is JsonNull }
    private fun JsonObject.string(key: String): String? = prim(key)?.takeIf { it.isString }?.content
    private fun JsonObject.flag(key: String): Boolean = prim(key)?.booleanOrNull == true
    private fun JsonObject.number(key: String): Double? = prim(key)?.takeIf { !it.isString }?.doubleOrNull?.takeIf { it.isFinite() }
    private fun JsonObject.int(key: String): Int? = prim(key)?.takeIf { !it.isString }?.intOrNull?.takeIf { it in 0..9999 }
}
