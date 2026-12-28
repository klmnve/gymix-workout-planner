package kz.team.gymplanner.plan

import java.time.LocalDate
import java.util.Calendar
import kz.team.gymplanner.core.*

/**
 * Келесі жаттығудың уақыты. Бүгінгісі орындалса, келесі күн алынады. days - аптаның жаттығу
 * күндері, dates - күнтізбеден бөлек белгіленген күндер. timeMinutes = null (әр уақытта) болса, тек
 * күні дұрыс, сағаты 23:59.
 */
fun nextWorkout(
    now: Calendar,
    days: Set<Int>,
    timeMinutes: Int?,
    doneToday: Boolean,
    dates: Set<LocalDate> = emptySet(),
): Calendar? {
    if (days.isEmpty() && dates.isEmpty()) return null
    val t = timeMinutes ?: (23 * 60 + 59)
    for (plus in 0..366) {
        val c =
            (now.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, plus)
                set(Calendar.HOUR_OF_DAY, t / 60)
                set(Calendar.MINUTE, t % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        if ((isoDay(c) in days || dateOf(c) in dates) && c.after(now) && !(plus == 0 && doneToday))
            return c
    }
    return null
}

fun leftText(min: Long): String {
    val d = min / 1440
    val h = min % 1440 / 60
    val m = min % 60
    return if (d > 0 && h == 0L) tr("$d күн қалды", "Осталось $d дн.", "$d d left")
    else if (d > 0) tr("$d күн $h сағ қалды", "Осталось $d дн. $h ч", "$d d $h h left")
    else if (h > 0) tr("$h сағ $m мин қалды", "Осталось $h ч $m мин", "$h h $m min left")
    else tr("$m мин қалды", "Осталось $m мин", "$m min left")
}
