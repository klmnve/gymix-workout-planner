package kz.team.gymplanner.exercises

import org.junit.Assert.*
import org.junit.Test

class ChartsTest {
    @Test
    fun roundAxis() {
        assertEquals(2.0, axisTop(0.0), 0.0)
        assertEquals(2.0, axisTop(1.0), 0.0)
        assertEquals(4.0, axisTop(3.0), 0.0)
        assertEquals(8000.0, axisTop(7200.0), 0.01)
        assertEquals(100.0, axisTop(100.0), 0.01)
        assertEquals(12.0, axisTop(10.5), 0.01)
    }

    /** Сызықты графиктің шегі барлық мәнді қамтиды, ортасы дөңгелек */
    @Test
    fun lineAxis() {
        assertEquals(60.0 to 70.0, axisRange(61.4, 64.8))
        listOf(61.4 to 64.8, 0.0 to 3.0, 40.0 to 100.0, 97.5 to 102.5, 0.4 to 0.9).forEach {
            (min, max) ->
            val (low, top) = axisRange(min, max)
            assertTrue("$min $max", low <= min && top >= max && top - low <= (max - min) * 5)
        }
        val (low, top) = axisRange(50.0, 50.0)
        assertTrue(low < 50 && top > 50)
        assertEquals(0.0, axisRange(0.0, 0.0).first, 0.0)
    }

    @Test
    fun figureSide() {
        assertEquals(BodyView.FRONT, bodyViewFor(listOf(2, 1, 5)))
        assertEquals(BodyView.BACK, bodyViewFor(listOf(12, 101, 1)))
        assertEquals(BodyView.LEGS_FRONT, bodyViewFor(listOf(10, 10, 11, 7)))
        assertEquals(BodyView.LEGS_BACK, bodyViewFor(listOf(8, 11)))
        assertEquals(BodyView.FRONT, bodyViewFor(emptyList()))
    }
}
