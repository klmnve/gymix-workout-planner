package kz.team.gymplanner.plan

import java.time.LocalDate
import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class DraftTest {
    @Test
    fun nameFollowsPartsUntilTyped() {
        val d = Draft().togglePart("legs").togglePart("abs")
        assertEquals(partsTitle(listOf("legs", "abs")) { it.kk }, d.name)
        assertEquals("Менікі", d.rename("Менікі").togglePart("chest").name)
    }

    @Test
    fun partIsSwitchedOff() {
        val d = Draft().togglePart("legs").togglePart("legs")
        assertTrue(d.parts.isEmpty())
        assertEquals("", d.name)
        assertTrue(d.changed)
    }

    @Test
    fun emptyNameIsFilled() {
        assertEquals("Менің бағдарламам", Draft().title())
        assertEquals("Аяқ", Draft(name = "  ", parts = listOf("legs")).title())
        assertEquals("Күш", Draft(name = " Күш ").title())
    }

    @Test
    fun exercisesKeepOrder() {
        val d = Draft().toggle(5).toggle(8).toggle(3)
        assertEquals(listOf(5, 8, 3), d.chosen)
        assertEquals(listOf(5, 3, 8), d.moveUp(2).chosen)
        assertEquals(d.chosen, d.moveUp(0).chosen)
        assertEquals(listOf(5, 3), d.toggle(8).chosen)
    }

    @Test fun longNameIsCut() = assertEquals(40, Draft().rename("а".repeat(60)).name.length)

    @Test
    fun weeklyDateMarksItsDay() {
        assertEquals(listOf(1), newDraft(LocalDate.of(2026, 12, 28)).days) // дүйсенбі
        assertTrue(newDraft(null).days.isEmpty())
        assertFalse(newDraft(null).changed)
    }
}
