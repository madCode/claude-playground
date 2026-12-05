package spotter.coach

/** One movement in an exercise, with its variations: one value per axis. */
data class Part(val movement: Movement, val variations: Map<String, String>) {
    /** Done on one leg: the movement always is (trap 10), or a stance word says so. */
    val oneLeg: Boolean
        get() = movement.oneLeg || variations["legs"] in setOf("single", "split", "staggered", "rear foot elevated")

    /** What is held, or null when the line doesn't say. A bare line isn't bodyweight (trap 6). */
    val implement: String? get() = variations["implement"]
}

/** What a line's words were read as. */
sealed interface Reading {
    /** Every word accounted for: one exercise, of one part or a combo of several. */
    data class Known(val parts: List<Part>, val hints: Set<String>) : Reading {
        /**
         * The exercise's identity, fixed when a row is logged: each movement with its variations
         * in a set order, parts joined by " + ". Intensity hints ("heavy") are not part of it.
         */
        val key: String get() = keyOf { true }

        /**
         * The history this exercise shares with its other wordings: [key] without the words that
         * leave the weight as it is (DESIGN.md, "Words that share a weight"). "Alt chest press",
         * "chest press" and "floor close grip chest press" are one history.
         */
        val weightKey: String get() = keyOf { (p, axis, value) -> !SharedWeight.neutral(p.movement, axis, value) }

        private fun keyOf(keep: (Triple<Part, String, String>) -> Boolean) = parts.joinToString(" + ") { p ->
            val vs = p.variations.toSortedMap().entries.filter { keep(Triple(p, it.key, it.value)) }.joinToString(", ") { "${it.key}=${it.value}" }
            if (vs.isEmpty()) p.movement.name else "${p.movement.name} [$vs]"
        }
    }

    /** Not read with confidence. It is shown and can be logged, but it borrows no number. */
    data class NotSure(val why: Why, val words: List<String>) : Reading
}

/**
 * The words that leave the dumbbells as they are, as madCode ruled on 2026-11-23. Each needs its
 * reason: a word that changes leverage or balance (one arm, one leg, a bosu, a tempo, an incline)
 * is not here, and keeps a history of its own. Nor is a grip: a board sets "close grip chest
 * press" beside "chest press", and the two are lifted at different weights.
 */
internal object SharedWeight {
    // Lifts done lying down, where the floor only shortens the range a bench allows. Not a
    // triceps extension: on a bench it is two dumbbells lying back, bare it is one overhead.
    private val lying = setOf("horizontal_push", "fly", "pullover")

    // Lifts the legs don't move: sitting or standing changes the balance, not the load.
    val upper = lying + setOf("vertical_push", "horizontal_pull", "vertical_pull", "curl", "raise", "triceps")

    // Presses the legs drive, whatever their pattern says.
    val legDriven = setOf("thruster", "push press", "clean and press")

    fun neutral(movement: Movement, axis: String, value: String): Boolean = when (axis) {
        // One side at a time, with the same dumbbell in each hand.
        "alternating" -> true
        // "Dumbbell" on a lift already done with dumbbells says nothing new.
        "implement" -> value == "dumbbell"
        // A bare "tricep extension" on these boards is the overhead one (madCode, 2026-11-24).
        // The bench of a "bench tap squat" is the one tapped: the squat isn't done on it.
        "position" -> (value in setOf("floor", "bench") && movement.pattern in lying) ||
            (value == "overhead" && movement.name == "tricep extension") ||
            (value == "bench" && movement.name in Estimated.tapped)
        "legs" -> value in setOf("seated", "standing") && movement.pattern in upper && movement.name !in legDriven
        else -> false
    }
}

/**
 * Tweaks to a lift that leave the weight about as it is, as madCode ruled on 2026-11-24: "if
 * it's the same exercise with minor tweaks", the sheet gives a number. Unlike [SharedWeight]
 * these keep a history of their own once logged; before that, the nearest logged version lends
 * its weight as an estimate.
 */
internal object Estimated {
    private val pressed = setOf("horizontal_push", "fly")
    private val legs = setOf("squat", "hinge")

    private val arms = setOf("horizontal_push", "vertical_push", "horizontal_pull", "curl", "fly", "raise")

    /** A lift an arm limits, so two arms take the dumbbell one arm held; not a press the legs drive. */
    fun armLimited(movement: Movement) = movement.pattern in arms && movement.name !in SharedWeight.legDriven

    private val lying = setOf("horizontal_push", "fly", "pullover")

    /**
     * What a tweak does to the weight of a lift that has it, against the same lift without:
     * 1.0 is the same dumbbell. The reasons and what stands behind each number are in
     * TRAINING.md, 10 to 12. A word with no rule of its own still leaves the same lift
     * (madCode, 2026-11-28: "go light" is rarely wanted for the same exercise with a tweak),
     * so it takes [UNMEASURED], the lighter guess. Null only where there are no pounds to
     * carry across: a TRX, bodyweight, a lift held overhead that isn't otherwise.
     */
    fun factor(movement: Movement, axis: String, value: String): Double? = when (axis) {
        // The same dumbbell in the one hand as in each of two, together or in turn.
        "arms" -> if (value in setOf("single", "reciprocating")) 1.0 else UNMEASURED
        "alternating" -> 1.0
        "tempo" -> when (value) {
            // Faster, not heavier.
            "explosive" -> 1.0
            "slow", "eccentric", "pulse" -> 0.85
            "pause", "stick" -> 0.9
            else -> UNMEASURED
        }
        // The band pulls somewhere the dumbbell doesn't: on a squat it works the hips sideways.
        "band" -> 1.0
        "legs" -> when (value) {
            // Measured with a barbell, a wide stance lifts the same or a little less.
            "sumo" -> if (movement.pattern in legs) 1.0 else UNMEASURED
            // The back foot down but doing less: more than one leg, less than two. On a lift
            // the legs don't move it is only where the feet are.
            "b-stance", "staggered" -> if (movement.pattern in oneLegged) 0.8 else 1.0
            // One leg doing the work, as [Part.oneLeg] counts them (trap 10): about 0.6 of what
            // two move, from whichever two-legged version is logged. On a lift the legs don't
            // move, a split stance is where the feet are, and one leg a balance.
            "single", "split", "rear foot elevated" -> when {
                movement.pattern in oneLegged -> ONE_LEG
                value == "split" -> 1.0
                else -> UNMEASURED
            }
            // Off the feet, or sitting: the same lift, unless the legs move it (a squat, a push press).
            "kneeling", "half kneeling", "seated", "standing" ->
                if (movement.pattern !in legs && movement.pattern != "lunge" && movement.name !in SharedWeight.legDriven) 1.0 else UNMEASURED
            else -> UNMEASURED
        }
        "position" -> when {
            value in setOf("incline", "decline") && movement.pattern in pressed -> 1.0
            // Held overhead, the shoulders are the limit and not the lift's own muscles: a
            // squat's weight says nothing of an overhead squat's. On a press it is only a word.
            value == "overhead" -> 1.0.takeIf { movement.pattern == "vertical_push" }
            else -> UNMEASURED
        }
        "stability" -> when (value) {
            // Lying on it costs a press less than standing on it costs anything.
            "bosu" -> if (movement.pattern in lying) 0.9 else 0.8
            // A hand on the bench makes it easier, not harder: at least the plain lift's weight.
            "feet on bosu", "hand on bench" -> 1.0
            else -> UNMEASURED
        }
        // Half the range leaves out the hard part.
        "range" -> if (value == "half") 1.0 else UNMEASURED
        // How the handle is turned. Not a shared history: a board sets a grip beside the plain
        // lift at its own weight. But the plain lift's weight is where a first go starts.
        // Nothing was found on a reverse grip, so it takes the lighter guess.
        "grip" -> if (value in setOf("close", "neutral", "hammer", "wide")) 1.0 else UNMEASURED
        // How many dumbbells, and in how many hands, is [hold]. A kettlebell or y-bell weighs
        // what it weighs: pounds are pounds, whatever their shape (madCode, 2026-11-28).
        "implement" -> when (value) {
            "one dumbbell, both hands", "two dumbbells", "dumbbell", "kettlebell", "ybell", "y-bell" -> 1.0
            "trx", "bodyweight" -> null
            else -> UNMEASURED
        }
        else -> UNMEASURED
    }

    /**
     * Words for one thing said differently, where a board has no single name for it: the back
     * foot up on something, bench or bosu. A lift with one of them takes the weight of a lift
     * with another as it stands.
     */
    fun family(axis: String, value: String): String? =
        "rear foot raised".takeIf { value in setOf("foot on bench", "rear foot on bosu", "rear foot elevated") }

    private val oneLegged = legs + setOf("lunge", "calf")

    /**
     * A word that makes the lift easier than the plain one: a hand on the bench takes the
     * trunk's share, half the range the hard part. Its weight says too much for the lift
     * without it, as a hammer curl's does for a curl, so that way it is discounted too.
     */
    fun easier(axis: String, value: String) = (axis == "stability" && value == "hand on bench") || (axis == "range" && value == "half")

    /**
     * A kettlebell or y-bell lift done with one of them, where the dumbbell version may be a
     * pair. Not a side at a time, nor a carry: those are one in each hand.
     */
    fun oneBell(part: Part) = part.implement in setOf("kettlebell", "y-bell", "ybell") &&
        part.variations["alternating"] == null && part.movement.pattern != "carry"

    /** The stance words that put the work on one leg ([Part.oneLeg]), a staggered stance apart. */
    val oneLegWords = setOf("single", "split", "rear foot elevated")

    /** A harder way of doing a lift, with nothing measured: start lighter, and say it is an estimate. */
    const val UNMEASURED = 0.8

    /** What one leg moves of what two do, on a lift the legs move (TRAINING.md, 7). */
    const val ONE_LEG = 0.6

    /**
     * The number of dumbbells [part] is usually done with ([Movement.usual]), for a row nobody
     * counted. Only the plain lift, or the one way of doing it the list names: a one-legged
     * deadlift is as often one dumbbell, and a triceps extension lying on a bench is two.
     */
    fun usual(part: Part): Int? {
        val told = part.variations.filterNot { SharedWeight.neutral(part.movement, it.key, it.value) }
        val usual = when (told.size) {
            0 -> part.movement.usual
            1 -> told.entries.single().let { part.movement.usualWith["${it.key}=${it.value}"] }
            else -> null
        }
        // One dumbbell in both hands can't be done a side at a time.
        return usual?.takeUnless { it == 1 && part.variations["alternating"] != null }
    }

    private val lunges = setOf("lunge", "forward lunge", "reverse lunge", "walking lunge")

    // Lunges out of the straight line: the knee and hip are loaded at an angle, so they start
    // lighter (TRAINING.md has nothing measured; the lighter guess). A curtsy and a cross-back
    // lunge are one move under two names.
    private val angled = setOf("lateral lunge", "curtsy lunge", "cross-back lunge")
    private val crossed = setOf("curtsy lunge", "cross-back lunge")

    // A squat down to a bench and up again: the bench marks the depth, and the lift and what
    // is held are the squat's. Filed under names of their own in the list.
    internal val tapped = mapOf("tap squat" to "squat", "tap front squat" to "front squat")
    private fun untapped(m: Movement) = tapped[m.name] ?: m.name

    /**
     * Movements filed apart that are one lift done another way, as madCode ruled on 2026-11-24:
     * what [mine] starts at against a logged [theirs], or null where they aren't linked. A step
     * forward or back, or walking, is the same lunge; a lateral, curtsy or cross-back lunge
     * starts lighter, and a lateral one says nothing of a crossed one; a split squat is the
     * squat mostly on one leg (TRAINING.md, 7). Never upwards: a squat takes nothing from a
     * split squat, and a lunge takes a lateral lunge's weight as it stands.
     */
    fun kin(mine: Movement, theirs: Movement): Double? = when {
        mine == theirs -> 1.0
        mine.name in lunges && (theirs.name in lunges || theirs.name in angled) -> 1.0
        mine.name in angled && theirs.name in lunges -> 0.8
        mine.name in crossed && theirs.name in crossed -> 1.0
        mine.name == "split squat" && theirs.name == "squat" -> 0.6
        untapped(mine) == untapped(theirs) -> 1.0
        // Held up at the shoulders, a front squat is limited by the arms before the legs:
        // nothing measured, so the lighter guess. The other way its weight is a floor.
        untapped(mine) == "front squat" && untapped(theirs) == "squat" -> UNMEASURED
        untapped(mine) == "squat" && untapped(theirs) == "front squat" -> 1.0
        else -> null
    }

    /**
     * How close a linked movement is: 0 the lift itself, 1 the same lift under another name (a
     * forward and a reverse lunge; a curtsy and a cross-back), 2 a lift it only starts from.
     * The closest logged decides, so a curtsy lunge can't pull a reverse lunge under what the
     * forward lunge holds, nor a twinge on it blank that number.
     */
    fun kinship(mine: Movement, theirs: Movement): Int = when {
        mine == theirs -> 0
        (mine.name in lunges && theirs.name in lunges) || (mine.name in crossed && theirs.name in crossed) -> 1
        untapped(mine) == untapped(theirs) -> 1
        else -> 2
    }

    /** One dumbbell held in both hands, or one in each, where the words say: "goblet", "two dumbbells". */
    fun hold(part: Part): Int? = when (part.implement) {
        "one dumbbell, both hands" -> 1
        "two dumbbells" -> 2
        else -> null
    }

    /**
     * How many of one of a pair the single dumbbell held in both hands weighs: 1.5 where it is
     * held up at the chest or overhead, which the arms tire of first; 2 on a deadlift, where it
     * hangs from straight arms as the pair does (madCode, 2026-11-24; TRAINING.md, 12). Null on
     * any other lift.
     */
    fun inBothHands(part: Part): Double? = when {
        part.movement.pattern in setOf("squat", "lunge") || part.movement.name == "tricep extension" -> 1.5
        // Not every hinge: a good morning holds it at the chest, and a swing is one by nature.
        // Nor on one leg, where "single dumbbell" is as often one hand's.
        part.movement.name in setOf("deadlift", "romanian deadlift") -> 2.0.takeIf { !part.oneLeg }
        else -> null
    }

    /** Whether a lift held as [mine] can take an estimate from one held as [theirs] at all. */
    fun holds(part: Part, theirs: Int?): Boolean = hold(part).let { mine ->
        when {
            mine == theirs -> true
            mine == 1 || theirs == 1 -> mine != null && inBothHands(part) != null
            else -> true
        }
    }

    /** The stronger grip on a curl: its weight says too much for the plain one (TRAINING.md, 11). */
    fun stronger(movement: Movement, axis: String, value: String) = axis == "grip" && movement.pattern == "curl" && value in setOf("hammer", "neutral")

    // The order a person says them in: how the sides take turns, what is held and worn, how
    // one stands or lies, then how it is moved, nearest the movement's name.
    private val order = listOf("alternating", "arms", "band", "implement", "legs", "lying", "torso", "position", "grip", "tempo", "range", "direction")

    /**
     * How the card and a reason name an exercise: its movement with every word that tells it
     * apart, as a person would say it, not the key it is filed under. What a combo's parts all
     * share is said once, in front.
     */
    fun name(exercise: Reading.Known): String {
        val shared = if (exercise.parts.size == 1) emptySet() else exercise.parts.map { it.variations.entries }.reduce { a, b -> a intersect b }
        val parts = exercise.parts.joinToString(" to ") { p -> words(p, p.variations.entries - shared) }
        return (said(exercise.parts.first(), shared).first + parts).joinToString(" ")
    }

    private fun words(p: Part, entries: Set<Map.Entry<String, String>>): String {
        val (before, after) = said(p, entries)
        return (before + p.movement.name + after).joinToString(" ")
    }

    // The words that go before the movement's name, and the ones that follow it.
    private fun said(p: Part, entries: Set<Map.Entry<String, String>>): Pair<List<String>, List<String>> {
        val sorted = entries.sortedBy { order.indexOf(it.key).let { i -> if (i < 0) order.size else i } }
        val before = sorted.mapNotNull { (axis, value) ->
            when (axis) {
                "alternating" -> "alternating"
                "arms" -> if (value == "single") "single arm" else value
                "legs" -> when (value) {
                    "single" -> "single leg"
                    "split", "wide", "staggered" -> "$value stance"
                    else -> value
                }
                "band" -> if (value == "on") "banded" else "$value band"
                "grip" -> "$value grip"
                "implement" -> when (value) {
                    "one dumbbell, both hands" -> if (p.movement.pattern in setOf("squat", "lunge")) "goblet" else "one-dumbbell"
                    "two dumbbells" -> "two-dumbbell"
                    else -> value
                }
                "tempo" -> when (value) {
                    "pulse" -> "pulsing"
                    "stick" -> null
                    else -> value
                }
                // Said after the name, below; and a position the movement is named for ("high
                // plank" on a plank) isn't said twice.
                "mode", "stability" -> null
                "position" -> value.takeUnless { p.movement.name in it }
                // A yes-or-no axis is said by its name: "lying".
                else -> if (value == "yes") axis else value
            }
        }
        val after = sorted.mapNotNull { (axis, value) ->
            when {
                axis == "mode" -> value
                axis == "tempo" && value == "stick" -> "(stick it)"
                axis == "stability" -> if (value == "bosu") "on a bosu" else "($value)"
                else -> null
            }
        }
        return before to after
    }
}

/** Why a line is "not sure". */
enum class Why {
    /** A word in no list. [Reading.NotSure.words] holds them, for madCode's review list. */
    UNKNOWN_WORDS,
    /** Two movements side by side with nothing joining them ("bench bird dog low row"). */
    TWO_MOVEMENTS,
    /** Words that change an exercise, but no exercise ("high plank alt"). */
    NO_MOVEMENT,
    /** "squat or lunge": one number can't be right for both. */
    A_CHOICE,
    /** Two values on one axis ("single arm" and "two dumbbells"). */
    CONFLICT,
    /** Nothing left to read. */
    EMPTY,
}

/**
 * Reads the words [BoardLine] leaves into an exercise, or "not sure" (see DESIGN.md, "Reading a
 * board line"). Every word must be accounted for, longest phrase first, and a line that reads in
 * full is still refused when its shape is one a full read gets wrong.
 */
class Identity(private val vocabulary: Vocabulary) {
    // Positions that are an exercise in themselves when a line names nothing else.
    private val heldAs = mapOf(
        "high plank" to "plank", "low plank" to "plank", "bear plank" to "plank", "bridge hold" to "glute bridge",
    )

    // A value that says more about another on the same axis.
    // A plank with the hands on a bench is one position, not a bench and a plank in conflict.
    private val together = mapOf(
        setOf("bench", "high plank") to "bench high plank",
        setOf("low bench", "high plank") to "low bench high plank",
    )

    // "dumbbell goblet …" is one dumbbell in both hands: goblet says how the dumbbell is held.
    private val refines = mapOf("hands on bosu" to "bosu", "feet on bosu" to "bosu", "one dumbbell, both hands" to "dumbbell")

    companion object {
        /**
         * Words in no list that are read by what stands beside them ([fromNeighbours]). One
         * answer for such a word would be read first on every line, and change the lines its
         * neighbours settle today ("squat to press" is a shoulder press), so it takes none.
         */
        val byNeighbours = setOf("rotation", "reach", "press")
    }

    // Words that name a movement only next to certain others, as madCode read the boards
    // (2026-11-22): "with rotation" is a torso rotation, while "trx rotation chest press" isn't;
    // a bare "press" after a squat or lunge is a shoulder press, while "deadbug with press" lies
    // on its back. Anywhere else the word stays unknown.
    private fun fromNeighbours(token: String, before: List<Pair<String, Meaning>>): Meaning? {
        val (lastPhrase, last) = before.lastOrNull() ?: return null
        if (last !is Meaning.Connector || last.kind != "combo") return null
        fun movement(name: String) = vocabulary.movements.firstOrNull { it.name == name }?.let { Meaning.OfMovement(it) }
        return when {
            // A plank, side plank or deadbug "with rotation" is a rotation of its own, not this one.
            token == "rotation" && lastPhrase == "with" ->
                if (previous(before)?.pattern.let { it != null && it != "core" }) movement("torso rotation") else null
            // The reach at the top of a chest press (madCode, 2026-11-22). Elsewhere ("high plank
            // lateral reach") a reach is some other move, so it stays unknown.
            token == "reach" && lastPhrase in setOf("to", "into") ->
                if (previous(before)?.name == "chest press") movement("press reach") else null
            token == "press" && lastPhrase in setOf("to", "into") ->
                if (previous(before)?.name?.let { it.endsWith("squat") || it.endsWith("lunge") } == true) movement("shoulder press") else null
            else -> null
        }
    }

    // "deadlift to 2 x calf raise": a small count right after "to" says how often the second
    // part is done, not what it is, so it is passed over (how many tokens, or 0). Only there:
    // "3 x 8 x squat" is sets and reps misread, "squat and 8 x deadlift" or "squat to 12 x row"
    // is two exercises, and "2 x dumbbell" is two dumbbells, so each stays a word nobody listed.
    private fun innerCount(tokens: List<String>, at: Int, before: List<Pair<String, Meaning>>): Int {
        val (phrase, last) = before.lastOrNull() ?: return 0
        if (last !is Meaning.Connector || phrase !in setOf("to", "into", "with") || tokens.getOrNull(at - 1) != phrase) return 0
        val length = when {
            tokens[at].matches(Regex("""[2-4]x""")) -> 1
            tokens[at].matches(Regex("""[2-4]""")) && tokens.getOrNull(at + 1) == "x" -> 2
            else -> return 0
        }
        val next = tokens.getOrNull(at + length) ?: return 0
        return if ((vocabulary.lookup(next) as? Meaning.Variation)?.axis == "implement") 0 else length
    }

    private fun previous(before: List<Pair<String, Meaning>>): Movement? =
        (before.lastOrNull { it.second is Meaning.OfMovement }?.second as? Meaning.OfMovement)?.movement

    fun read(words: String): Reading {
        val tokens = Vocabulary.normalise(words).replace(Regex("""[:;.]"""), " ").split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return Reading.NotSure(Why.EMPTY, emptyList())

        // Longest phrase first, so "high plank" is a position before "high pull" can be tried.
        val meanings = mutableListOf<Pair<String, Meaning>>()
        val unknown = mutableListOf<String>()
        var i = 0
        while (i < tokens.size) {
            var matched = false
            for (n in minOf(vocabulary.longestPhrase, tokens.size - i) downTo 1) {
                val phrase = tokens.subList(i, i + n).joinToString(" ")
                val meaning = vocabulary.lookup(phrase) ?: continue
                meanings += phrase to meaning
                i += n
                matched = true
                break
            }
            if (!matched) {
                val counted = innerCount(tokens, i, meanings)
                if (counted > 0) {
                    i += counted
                    continue
                }
                val guessed = fromNeighbours(tokens[i], meanings)
                if (guessed != null) meanings += tokens[i] to guessed else unknown += tokens[i]
                i++
            }
        }
        // A choice first: whatever its other words, one number can't be right for both sides.
        if (meanings.any { it.second == Meaning.Connector("choice") }) {
            return Reading.NotSure(Why.A_CHOICE, tokens)
        }
        if (unknown.isNotEmpty()) return Reading.NotSure(Why.UNKNOWN_WORDS, unknown)

        // Split into parts at combo connectors. "with" joins a second movement only when one
        // follows; "press with y-bell" is a press done with a Y-bell.
        val segments = mutableListOf(mutableListOf<Pair<String, Meaning>>())
        for ((index, m) in meanings.withIndex()) {
            val (phrase, meaning) = m
            when {
                meaning is Meaning.Connector && phrase == "with" -> {
                    val rest = meanings.drop(index + 1).takeWhile { it.second !is Meaning.Connector }
                    // "bridge hold with chest press": nothing but a position before "with", so
                    // the position is how the press is done, not a part of its own.
                    val before = segments.last().any { it.second is Meaning.OfMovement }
                    if (before && rest.any { it.second is Meaning.OfMovement }) {
                        segments.add(mutableListOf())
                    } else if (!before) {
                        // "single leg hold with shoulder press": the hold is the stance, and the
                        // press isn't an isometric "shoulder press hold".
                        segments.last().removeAll { (it.second as? Meaning.Variation)?.axis == "mode" }
                    }
                }
                meaning is Meaning.Connector -> segments.add(mutableListOf())
                meaning == Meaning.Filler || meaning == Meaning.Scheme -> Unit
                else -> segments.last() += m
            }
        }

        val hints = mutableSetOf<String>()
        val parts = mutableListOf<Part>()
        for (segment in segments.filter { it.isNotEmpty() }) {
            var movements = segment.mapNotNull { (it.second as? Meaning.OfMovement)?.movement }
            if (movements.isEmpty()) {
                // "1 min of low plank", "bench bridge hold": the position is the exercise.
                val held = segment.firstNotNullOfOrNull { (_, m) ->
                    (m as? Meaning.Variation)?.takeIf { it.axis == "position" }?.let { heldAs[it.value] }
                }?.let { name -> vocabulary.movements.firstOrNull { it.name == name } }
                    ?: return Reading.NotSure(Why.NO_MOVEMENT, segment.map { it.first })
                movements = listOf(held)
            }
            if (movements.size > 1) return Reading.NotSure(Why.TWO_MOVEMENTS, segment.map { it.first })
            val variations = mutableMapOf<String, String>()
            for ((phrase, m) in segment) {
                val meaning = when (m) {
                    is Meaning.Scoped -> m.byMovement[movements.single().name]
                        ?: return Reading.NotSure(Why.UNKNOWN_WORDS, listOf(phrase))
                    else -> m
                }
                if (meaning !is Meaning.Variation) continue
                if (meaning.axis == "intensity") {
                    hints += meaning.value
                    continue
                }
                val earlier = variations.put(meaning.axis, meaning.value)
                if (earlier != null && earlier != meaning.value) {
                    // "bosu … (feet on bosu)": the second says where on the Bosu, not a second one.
                    when {
                        refines[meaning.value] == earlier -> Unit
                        refines[earlier] == meaning.value -> variations[meaning.axis] = earlier
                        setOf(earlier, meaning.value) in together -> variations[meaning.axis] = together.getValue(setOf(earlier, meaning.value))
                        else -> return Reading.NotSure(Why.CONFLICT, listOf(phrase))
                    }
                }
            }
            parts += Part(movements.single(), variations)
        }
        if (parts.isEmpty()) return Reading.NotSure(Why.EMPTY, meanings.map { it.first })
        return Reading.Known(shareAcross(parts), hints)
    }

    // A combo names what is held, stood on or worn once, for every part: "TRX high row to bicep
    // curl" is a TRX curl too, "single arm squat to press" a single-arm press, and "cross-back lunge to knee raise (bodyweight)" a bodyweight
    // lunge. A part that says otherwise keeps its own, and two parts that disagree share nothing.
    private fun shareAcross(parts: List<Part>): List<Part> {
        if (parts.size < 2) return parts
        var shared = parts
        for (axis in listOf("implement", "stability", "band", "arms")) {
            val values = shared.mapNotNull { it.variations[axis] }.toSet()
            if (values.size != 1) continue
            shared = shared.map { p -> if (axis in p.variations) p else p.copy(variations = p.variations + (axis to values.single())) }
        }
        return shared
    }
}
