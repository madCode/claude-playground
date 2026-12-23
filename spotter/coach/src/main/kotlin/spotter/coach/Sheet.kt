package spotter.coach

/** One exercise row on the sheet: the board's own words, what Spotter read, and the number. */
data class SheetRow(
    /**
     * Which row this is, stable across sheets made from the same board: the kept board and the
     * fetched one give a row the same id even when other rows come or go around it, as an index
     * wouldn't. Its block, its words, and which repeat of those words in the block it is.
     */
    val id: String,
    val block: String?,
    val line: BoardLine,
    val reading: Reading,
    /** Reps a side the row asks for (the first round of a ladder); null when timed. */
    val target: IntRange?,
    /** Null when the row wants no weight: bodyweight, or a movement done without one. */
    val suggestion: Suggestion?,
    /** Said before the number: "not sure what this is", a part with no number. */
    val warnings: List<String>,
    /** What was held the last time this exercise was logged, whatever the sheet says now. */
    val lastHeld: Load? = null,
) {
    /** The board's own words, as posted, without the bullet. */
    val shown: String get() = line.raw.trim().trimStart('*', '•', '-', ' ').replace("**", "").replace("&amp;", "&")

    /** What Spotter read the line as, shown beneath the board's words so a misreading is visible. */
    val understood: String
        get() = when (reading) {
            is Reading.Known -> reading.key
            is Reading.NotSure -> "not sure: " + reading.why.name.lowercase().replace('_', ' ') +
                reading.words.takeIf { it.isNotEmpty() }?.let { " (" + it.joinToString(" ") + ")" }.orEmpty()
        }

    /**
     * What leads the row at a glance: the dumbbells to pick up ("2×30"), or in two words why
     * there are none to say ("go light", "no weight", "not sure").
     */
    val headline: String
        get() = when (val s = suggestion) {
            is Suggestion.Weight -> s.load.count?.let { "$it×${s.load.lb}" } ?: "${s.load.lb} lb"
            is Suggestion.NoNumber -> if (fresh(s)) "go light" else "no number"
            null -> if (reading is Reading.NotSure) "not sure" else "no weight"
        }

    // New to the log, whether or not there is more to say about why it has no number.
    private fun fresh(s: Suggestion.NoNumber) = s.new || s.reason.startsWith("new:")

    /** A word or two under [headline] on where it comes from; null when it needs none. */
    val caption: String?
        get() = when (val s = suggestion) {
            is Suggestion.Weight -> when (s.change) {
                Change.UP -> "▲ up"
                Change.DOWN -> "▼ down"
                Change.SAME -> "same"
                Change.NEW -> "new"
                Change.EST -> "estimate"
            }
            is Suggestion.NoNumber -> "new".takeIf { fresh(s) }
            null -> null
        }

    /**
     * A sentence that goes with the row, beside the board's words and not under the number,
     * where it would push the exercises out of line: an offer, a count nobody knows, why there
     * is no number, why the line wasn't read. Null when there is nothing to add.
     */
    val aside: String?
        get() = when (val s = suggestion) {
            is Suggestion.Weight -> listOfNotNull(
                "one dumbbell or two isn't known".takeIf { s.load.count == null },
                s.test?.let { "try ${it.lb} if set 1 felt easy" },
            ).joinToString(" · ").ifEmpty { null }
            // "new: its parts are held differently" is new all the same, with a reason to give.
            is Suggestion.NoNumber -> s.reason.removePrefix("new: ").takeIf { !s.new }
            null -> (reading as? Reading.NotSure)?.let { r ->
                when (r.why) {
                    // Where it can be put right.
                    Why.UNKNOWN_WORDS -> "\"${r.words.joinToString(" ")}\" isn't known yet: say what it is under Settings"
                    Why.TWO_MOVEMENTS -> "reads as two exercises side by side"
                    Why.A_CHOICE -> "a choice of two"
                    Why.CONFLICT -> "two words that don't go together"
                    else -> "no exercise named"
                }
            }
        }

    /** The exercise in plain words, for the row's detail, so a misreading can be seen; null when not read. */
    val readAs: String? get() = (reading as? Reading.Known)?.let(Estimated::name)

    /** Why the number is what it is, for the row's detail. */
    val why: List<String>
        get() = when (val s = suggestion) {
            is Suggestion.Weight -> s.reasons
            is Suggestion.NoNumber -> listOf(
                if (s.new) "Nothing logged for this exercise yet, and no sound link to one that has: start light." else s.reason,
            )
            null -> if (reading is Reading.NotSure) listOf("Not sure what this is, so no number.") else {
                listOfNotNull("Done without a weight.", lastHeld?.let { "Last time you held ${it.label}." })
            }
        }
}

/** Today's sheet for one class, rows in board order. */
data class Sheet(val rows: List<SheetRow>, val borrowedFrom: String? = null) {
    /** Every row's warnings, gathered for the top of the sheet. */
    val warnings: List<String> get() = rows.flatMap { row -> row.warnings.map { "${row.shown}: $it" } }

    /**
     * The sheet as text: what the glance shows, a row per line, warnings first. The board's own
     * words lead each row, so a misreading is visible at the gym.
     */
    fun text(): String = buildString {
        borrowedFrom?.let { appendLine("Borrowed from the $it board: leave rows that weren't in your class.") }
        warnings.forEach { appendLine("! $it") }
        var block: String? = null
        for (row in rows) {
            if (row.block != block) {
                block = row.block
                block?.let { appendLine("== $it") }
            }
            appendLine("${row.shown}  ${glance(row)}")
        }
    }.trimEnd()

    /** A row's number as the glance shows it: "2×30 ▲", "no weight", "new: go light", "?". */
    fun glance(row: SheetRow): String = when (val s = row.suggestion) {
        null -> if (row.reading is Reading.NotSure) "?" else "no weight"
        is Suggestion.NoNumber -> s.reason
        is Suggestion.Weight -> buildString {
            append(s.load.label)
            append(
                when (s.change) {
                    Change.UP -> " ▲"
                    Change.DOWN -> " ▼"
                    Change.SAME -> " ="
                    Change.NEW -> " new"
                    Change.EST -> " est."
                },
            )
            s.test?.let { append(" · try ${it.lb} if set 1 felt easy") }
        }
    }

    companion object {
        /**
         * The sheet for a class's board [lines] in order, from the [log]. [borrowedFrom] names the
         * other class whose board this is, when the class had none of its own.
         */
        private val topLevel = Regex("""\bblock\b|intel""")

        fun make(lines: List<String>, log: List<Logged>, identity: Identity, borrowedFrom: String? = null, rules: Rules = Rules()): Sheet {
            var block: String? = null
            val rows = mutableListOf<SheetRow>()
            val seen = mutableMapOf<Pair<String, String>, Int>()
            for (raw in lines) {
                val line = BoardLine.read(raw)
                when (line.kind) {
                    LineKind.HEADING -> {
                        val name = line.words.trimEnd(':').trim()
                        // "Back-to-back complex:" inside a floor block names part of it, not a new block.
                        block = if (topLevel.containsMatchIn(name) || block == null) name else "${block.substringBefore(" · ")} · $name"
                    }
                    LineKind.INSTRUCTION -> Unit
                    LineKind.EXERCISE -> {
                        // From what the reader made of the line and the block's name, not their
                        // raw text: a later fix to a capital, a quote or a block's minutes keeps it.
                        val name = block?.split(" · ")?.joinToString(" · ") { it.substringBefore(" - ").trim() }.orEmpty()
                        val read = listOfNotNull(line.label, line.scheme?.let(::schemeId), line.words, line.side).joinToString(" ")
                        val n = seen.merge(name to read, 1, Int::plus)!!
                        rows += row("$name / $read / $n", block, line, log, identity, rules)
                    }
                }
            }
            return Sheet(rows, borrowedFrom)
        }

        /** The block of the rows the person added on the Log screen, for exercises the board missed. */
        const val ADDED = "Added by you"

        private const val ADDED_ID = "added by you / "

        /** Whether a row id is one the person added, not one from the board. */
        fun isAdded(id: String): Boolean = id.startsWith(ADDED_ID)

        /**
         * The id for the [n]th line the person added to a class. Not counted per line as a
         * board row's is: the board's rows are all there at once, while added ones come and go
         * one at a time, and an id is what the log files an entry under.
         */
        fun addedId(n: Long): String = "$ADDED_ID$n"

        /** Which added line an id is, or null for a board row. */
        fun addedNumber(id: String): Long? = id.takeIf(::isAdded)?.removePrefix(ADDED_ID)?.toLongOrNull()

        /**
         * A row for a line the person typed, read exactly as a board line is; null when it isn't
         * an exercise line at all. Its number comes from the [log] like any row's.
         */
        fun added(id: String, typed: String, log: List<Logged>, identity: Identity, rules: Rules = Rules()): SheetRow? {
            val line = BoardLine.read(typed)
            return if (line.kind == LineKind.EXERCISE) row(id, ADDED, line, log, identity, rules) else null
        }

        // A row id's count, in a format of its own: ids are stored in the log, so a renamed field
        // in Scheme must not change them.
        internal fun schemeId(s: Scheme): String = when (s) {
            is Scheme.Reps -> "reps ${s.low}-${s.high} ${s.count.name.lowercase()}"
            is Scheme.Ladder -> "ladder ${s.rounds.joinToString("/")} ${s.count.name.lowercase()}"
            is Scheme.Timed -> "timed ${s.seconds}"
            Scheme.AsManyAsPossible -> "amrap"
        }

        private fun row(id: String, block: String?, line: BoardLine, log: List<Logged>, identity: Identity, rules: Rules): SheetRow {
            val reading = identity.read(line.words)
            val target = when (val s = line.scheme) {
                is Scheme.Reps -> s.perSide()
                is Scheme.Ladder -> s.perSide().first().let { it..it }
                else -> null
            }
            if (reading !is Reading.Known) {
                val why = (reading as Reading.NotSure).why
                return SheetRow(id, block, line, reading, target, null, listOf("not sure what this is (${why.name.lowercase().replace('_', ' ')})"))
            }
            // No number, ever (madCode, 2026-11-27): a weight once added to a push-up is said in
            // the row's why, not suggested.
            if (!wantsWeight(reading)) return SheetRow(id, block, line, reading, target, null, emptyList(), log.lastOrNull { it.key == reading.key }?.load)
            val warnings = mutableListOf<String>()
            // What the counted sum couldn't find is only said when the estimate finds nothing either.
            val missed = mutableListOf<String>()
            val suggestion = withRowCount(combo(reading, target, log, missed, rules), reading)
                .let { made -> if (made is Suggestion.Weight) made else timed(line.scheme, reading, log, warnings, rules) ?: made.also { warnings += missed } }
            (suggestion as? Suggestion.Weight)?.caution?.let { warnings += it }
            val lastHeld = Progression.own(reading, log, rules).lastOrNull()?.load
            return SheetRow(id, block, line, reading, target, suggestion, warnings, lastHeld)
        }

        /**
         * A timed set of a lift only ever logged by its reps: an estimate (madCode, 2026-12-21),
         * from about how many reps the time holds at [SECONDS_A_REP]. "1 min of bicep curls"
         * is about ten, so it starts at the curl's weight for ten. The sums stop at twelve reps
         * (TRAINING.md, 5): past that it is the weight for twelve less a dumbbell for every
         * [REPS_A_STEP] reps more, and past [MOST_REPS] there is no number. A carry has no reps
         * to count. Never a step up the lift has earned: that is the counted row's to take.
         * Once the timed row is logged, what was held then is its number, and this isn't asked.
         */
        private fun timed(scheme: Scheme?, reading: Reading.Known, log: List<Logged>, warnings: MutableList<String>, rules: Rules): Suggestion? {
            val seconds = (scheme as? Scheme.Timed)?.seconds ?: return null
            if (reading.parts.any { it.movement.pattern == "carry" }) return null
            val about = seconds / SECONDS_A_REP
            if (about < MIN_REPS || about > MOST_REPS) return null
            val reps = minOf(about, MAX_REPS)
            val scratch = mutableListOf<String>()
            val made = withRowCount(combo(reading, reps..reps, log, scratch, rules), reading) as? Suggestion.Weight ?: return null
            // Held to what the basis was lifted at: an estimate takes no step up.
            val held = Progression.own(reading, log, rules).lastOrNull()?.load?.lb
            // What was held may be a kettlebell's 26: the row shows the dumbbell at or under it.
            val capped = held != null && made.load.lb > held
            var lb = if (capped) Rack.atMost(held!!.toDouble()) ?: held else made.load.lb
            val under = if (about > MAX_REPS) (about - MAX_REPS + REPS_A_STEP - 1) / REPS_A_STEP else 0
            repeat(under) { lb = Rack.down(lb) ?: return null }
            warnings += scratch
            val said = "an estimate: $seconds sec is about $about reps, and this is ${
                when (under) {
                    0 -> ""
                    1 -> "a dumbbell under "
                    else -> "$under dumbbells under "
                }
            }your weight for $reps"
            // The sum's own reasons explain its number and promise its next step: they stay
            // only where that number is the one shown and no step is promised.
            val same = lb == made.load.lb && !made.oneMore && made.test == null && made.caution == null
            return made.copy(
                load = made.load.copy(lb = lb), change = Change.EST, test = null, oneMore = false,
                reasons = listOf(said) + when {
                    same -> made.reasons
                    capped && under == 0 -> listOf("held at what you last lifted: fewer reps don't raise an estimate")
                    else -> emptyList()
                },
                // A kettlebell's own weight is "as listed" only at the number it stands behind.
                held = if (capped && under == 0) held.takeIf { it != lb } else made.held.takeIf { lb == made.load.lb },
            )
        }

        // Done on the way through another lift, with whatever that lift holds: standing up from
        // a seat or a sit-up costs it nothing; a twist of the trunk or a leg held out makes it
        // harder. Alone on a line, each is its own exercise.
        private val harderRiders = setOf("torso rotation", "leg extension")
        private val riders = setOf("stand", "sit-up to stand") + harderRiders
        private val lowerBody = setOf("legs", "glutes", "hamstrings", "posterior chain", "calves", "inner thigh")

        // madCode's figure (2026-12-23): a rep in a timed block, with the set-up and the breath
        // the clock also counts. People left alone take about three.
        private const val SECONDS_A_REP = 6
        private const val MIN_REPS = 3
        private const val MAX_REPS = 12
        private const val REPS_A_STEP = 8
        private const val MOST_REPS = 30

        // Trap 6: a bare squat wants a weight. Bodyweight and TRX don't, nor a hold or pulse with
        // nothing held, nor a bare push-up or plank, done without one unless the line names it.
        // A band doesn't decide it (madCode, 2026-11-24): it pulls across the lift, round the
        // wrists on a row or the knees on a squat, and says nothing of what is held.
        // In a combo the band keeps its old reading: "low band squat to lateral leg lift" is
        // the band's own exercise, and the squat's dumbbells would be a guess.
        internal fun wantsWeight(reading: Reading.Known): Boolean = reading.parts.any {
            wantsWeight(it) && (reading.parts.size == 1 || it.implement != null || it.variations["band"] == null || it.variations["arms"] == "single")
        }

        private fun wantsWeight(p: Part): Boolean = when (p.implement) {
            "bodyweight", "trx" -> false
            null -> !p.movement.bodyweight && p.variations["mode"] != "hold" && p.variations["tempo"] != "pulse"
            else -> true
        }

        /**
         * A combo's number: its own history first. Without it, the lightest of its weighted parts,
         * since one dumbbell goes through every part, but only when every weighted part has a
         * number of its own and all are held the same way (trap 2). A part with no number leaves
         * the combo without one: a gap beats the heavier part's guess. No part lends more than
         * it was last lifted at. A part that twinged holds
         * the combo at what twinged, with the warning.
         */
        private fun combo(reading: Reading.Known, target: IntRange?, log: List<Logged>, warnings: MutableList<String>, rules: Rules): Suggestion {
            val own = Progression.suggest(reading, target, log, rules)
            if (reading.parts.size == 1 || own is Suggestion.Weight) return own
            // Logged in any wording, however it was held and judged or not, its "no number"
            // stands: the parts aren't a way round it.
            if (log.any { it.key == reading.key || (rules.shared && it.exercise.weightKey == reading.weightKey) }) return own
            // Some parts only come along with the lift: they hold what the other part does and
            // have no number of their own to wait for, also where the line's dumbbell is read
            // onto them ("dumbbell hammer curl to stand").
            val weighted = reading.parts.filter { wantsWeight(it) && it.movement.name !in riders }
            // With both on a line the twist decides how it is held.
            val harder = reading.parts.filter { it.movement.name in harderRiders }.minByOrNull { it.movement.name != "torso rotation" }
            val legs = weighted.any { p -> p.movement.muscles.any { it in lowerBody } }
            // Nothing left to hold a number ("dumbbell stand to stand").
            if (weighted.isEmpty()) return own
            // A leg held out under a leg's own lift isn't along for the ride: it is that lift
            // on one leg, which is another sum.
            if (harder?.movement?.name == "leg extension" && legs) return own
            // A part that comes along names what it is held with only when the line says so.
            val held = weighted.map { it.implement } + reading.parts.filter { it.movement.name in riders }.mapNotNull { it.implement }
            if (held.toSet().size > 1) return Suggestion.NoNumber("new: its parts are held differently")
            val parts = weighted.map { part -> part to Progression.suggest(Reading.Known(listOf(part), emptySet()), target, log, rules) }
            val missing = parts.filter { it.second !is Suggestion.Weight }
            if (missing.isNotEmpty()) {
                if (missing.size < parts.size) warnings += "no number for the ${missing.joinToString(" or ") { it.first.movement.name }} yet"
                return own
            }
            // Never above what the part was last lifted at: a step up it has earned is its own
            // to take first, not a combo's that has never been done (as an estimate never is).
            // What it was last lifted at for fewer reps than these counts as what that is worth
            // at these; and the number is a dumbbell's, as every number on the sheet is.
            val (part, lightest) = parts.map { (part, s) ->
                s as Suggestion.Weight
                val last = Progression.own(Reading.Known(listOf(part), emptySet()), log, rules).lastOrNull()
                val cap = last?.let { row ->
                    val did = row.target?.first ?: row.reps.minOrNull()
                    val want = target?.aim
                    // On the same range it is the part's own history, and stands.
                    val lb = if (row.target != target && did != null && want != null && did < want) Progression.converted(row.load.lb, did, want) ?: row.load.lb else row.load.lb
                    Rack.atMost(lb.toDouble()) ?: lb
                }
                part to if (cap != null && s.load.lb > cap) s.copy(load = s.load.copy(lb = cap)) else s
            }.minBy { it.second.load.lb }
            // A twist or a leg held out makes the lift harder by an amount nobody has measured:
            // the lighter guess, as for any such tweak ([Estimated.UNMEASURED]).
            // Under a twist a leg's lift is held as one dumbbell in both hands, whatever it
            // holds alone; a press keeps its pair and turns at the top.
            val load = when (harder?.movement?.name) {
                null -> lightest.load
                else -> Load(
                    Rack.atMost(lightest.load.lb * Estimated.UNMEASURED) ?: return own,
                    if (harder.movement.name == "torso rotation" && legs) 1 else lightest.load.count,
                )
            }
            return Suggestion.Weight(
                load,
                if (harder == null) Change.NEW else Change.EST,
                listOf("new combo: the lightest of its parts, the ${part.movement.name} (${lightest.load.label})") +
                    listOfNotNull(harder).map { "it starts at about ${Estimated.UNMEASURED} times ${if (lightest.load.count == 2 && load.count == 1) "one of those" else "that"}, for the ${it.movement.name}" },
                // A part that twinged says so on the combo too.
                caution = parts.firstNotNullOfOrNull { (it.second as Suggestion.Weight).caution },
            )
        }

        // A load imported with no count takes the row's, when the row's words fix it.
        private fun withRowCount(s: Suggestion, reading: Reading.Known): Suggestion {
            if (s !is Suggestion.Weight || s.load.count != null) return s
            val count = rowCount(reading) ?: return s
            return s.copy(load = s.load.copy(count = count), test = s.test?.copy(count = count))
        }

        /** How many dumbbells the row's words say: null when they don't. */
        fun rowCount(reading: Reading.Known): Int? {
            val counts = reading.parts.map { p ->
                when {
                    p.implement == "two dumbbells" -> 2
                    p.implement == "one dumbbell, both hands" -> 1
                    p.variations["arms"] == "single" -> 1
                    else -> null
                }
            }.toSet()
            return counts.singleOrNull()
        }
    }
}
