package kz.team.gymplanner.profile

import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class SurveyTest {
    @Test
    fun stepsWaitForAnswers() {
        SurveyStep.entries
            .filter { it != SurveyStep.BODY }
            .forEach { assertFalse("$it", Answers().ready(it)) }
        assertTrue(Answers().ready(SurveyStep.BODY)) // бойы мен салмағы міндетті емес
        assertFalse(Answers(height = "17").ready(SurveyStep.BODY))
        assertFalse(Answers(name = "  ").ready(SurveyStep.NAME))
        assertTrue(Answers(days = listOf(1)).ready(SurveyStep.DAYS))
    }

    @Test
    fun answersBecomeProfileAndBack() {
        val answers = Answers("Аружан", "f", "fit", "165", "58.5", 2, listOf(1, 3), VARIES, "gym")
        val profile = answers.toProfile()
        assertNull(profile.timeMinutes)
        assertEquals(165, profile.heightCm)
        assertEquals(setOf(1, 3), profile.days)
        assertEquals(answers, profile.toAnswers(58.5))
    }
}
