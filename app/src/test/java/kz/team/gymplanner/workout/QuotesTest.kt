package kz.team.gymplanner.workout

import org.junit.Assert.*
import org.junit.Test

class QuotesTest {
    @Test
    fun everyGoalHasQuotes() {
        listOf("gain", "lose", "muscle", "fit").forEach { g ->
            assertTrue(g, quotesFor(g).size >= 5)
        }
        assertTrue(
            quotes.all { q ->
                listOf(q.text, q.author, q.source).all {
                    it.kk.isNotBlank() && it.ru.isNotBlank() && it.en.isNotBlank()
                }
            }
        )
    }
}
