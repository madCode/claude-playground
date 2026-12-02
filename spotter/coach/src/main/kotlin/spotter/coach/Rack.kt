package spotter.coach

/**
 * The studio's dumbbells, in pounds. One "step" is the next one in this list, not a fixed amount.
 * Dumbbells only: a Y-bell is another implement, and stepping it onto this rack would mix the two.
 */
object Rack {
    val dumbbells: List<Int> = listOf(3, 5, 8, 10, 12, 15, 20, 25, 30, 35, 40, 45, 50)

    /** The next dumbbell heavier than [lb], or null above the heaviest: there is none to name. */
    fun up(lb: Int): Int? = dumbbells.firstOrNull { it > lb }

    /**
     * The next dumbbell lighter than [lb], or null below the lightest. Above the rack (a heavy
     * kettlebell, typed in) a step down is five pounds, not all the way to the heaviest dumbbell.
     */
    fun down(lb: Int): Int? = if (lb > dumbbells.last() + ABOVE) (lb - 1) / ABOVE * ABOVE else dumbbells.lastOrNull { it < lb }

    /**
     * The heaviest dumbbell no heavier than [lb], or null if even the lightest is too heavy.
     * Above the rack, down to five pounds: 58.3 is 55, not 50.
     */
    fun atMost(lb: Double): Int? = if (lb >= dumbbells.last() + ABOVE) (lb / ABOVE).toInt() * ABOVE else dumbbells.lastOrNull { it <= lb }

    private const val ABOVE = 5
}
