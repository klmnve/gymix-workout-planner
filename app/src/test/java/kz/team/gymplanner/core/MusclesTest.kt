package kz.team.gymplanner.core

import org.junit.Assert.*
import org.junit.Test

class MusclesTest {
    @Test
    fun partsRoundTrip() {
        assertEquals(listOf("chest", "triceps"), partsFrom("chest,triceps,?"))
        assertEquals(emptyList<String>(), partsFrom(""))
    }

    @Test
    fun partsFromMuscles() = assertEquals(listOf("chest", "triceps"), partsOf(listOf(5, 4, 4)))

    @Test
    fun dayTitle() =
        assertEquals("Кеуде, трицепс", partsTitle(listOf("triceps", "chest")) { it.kk })
}
