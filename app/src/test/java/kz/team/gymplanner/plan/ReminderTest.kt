package kz.team.gymplanner.plan

import java.util.Calendar
import org.junit.Assert.*
import org.junit.Test

class ReminderTest {
    /** 26.12.2026 күнгі сағат, жаттығу уақыты 18:00 */
    private fun delay(hour: Int, minute: Int): Long {
        val now =
            Calendar.getInstance().apply {
                clear()
                set(2026, Calendar.DECEMBER, 26, hour, minute)
            }
        return reminderDelay(now, 18 * 60)
    }

    @Test fun laterToday() = assertEquals(30 * 60_000L, delay(17, 0))

    @Test fun tomorrowIfPassed() = assertEquals(23 * 3_600_000L, delay(18, 30))

    /** Дәл ескерту минутында қайта шықпауы керек, келесі күнге қойылады */
    @Test fun exactMinuteGoesToTomorrow() = assertEquals(24 * 3_600_000L, delay(17, 30))
}
