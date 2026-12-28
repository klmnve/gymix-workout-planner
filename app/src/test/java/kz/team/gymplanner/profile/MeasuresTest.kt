package kz.team.gymplanner.profile

import org.junit.Assert.*
import org.junit.Test

class MeasuresTest {
    @Test
    fun heightRange() {
        assertEquals(170, parseHeight("170"))
        assertNull(parseHeight("17"))
        assertNull(parseHeight("abc"))
    }

    @Test
    fun bodyWeightComma() {
        assertEquals(58.5, parseBodyWeight("58,5")!!, 0.001)
        assertNull(parseBodyWeight("5"))
    }

    @Test
    fun bodySizes() {
        assertEquals(78.5, parseSize("78,5")!!, 0.0)
        assertNull(parseSize("5"))
        assertNull(parseSize("abc"))
    }

    @Test
    fun weightSteps() {
        assertEquals("65", stepWeight("", null, 0.1))
        assertEquals("70.1", stepWeight("", 70.0, 0.1))
        assertEquals("58.4", stepWeight("58,5", 70.0, -0.1))
    }
}
