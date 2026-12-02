package spotter.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RackTest {
    @Test
    fun stepsFollowTheRackNotAFixedAmount() {
        assertEquals(10, Rack.up(8))
        assertEquals(15, Rack.up(12))
        assertEquals(20, Rack.up(15))
        assertEquals(12, Rack.down(15))
    }

    @Test
    fun theEndsOfTheRack() {
        assertNull(Rack.up(50))
        assertNull(Rack.down(3))
        assertNull(Rack.atMost(2.5))
        assertEquals(50, Rack.atMost(54.9))
    }

    // Above the rack (a heavy kettlebell, typed in) there is no dumbbell to go up to, and down
    // is by five pounds, not all the way to the heaviest dumbbell.
    @Test
    fun aboveTheRack() {
        assertNull(Rack.up(53))
        assertEquals(listOf(50, 50, 55, 145), listOf(53, 55, 60, 150).map(Rack::down))
        assertEquals(listOf(55, 80, 50), listOf(58.3, 80.0, 53.0).map(Rack::atMost))
    }
}
