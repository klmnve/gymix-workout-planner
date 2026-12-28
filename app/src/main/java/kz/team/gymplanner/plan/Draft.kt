package kz.team.gymplanner.plan

import java.io.Serializable
import java.time.LocalDate
import kz.team.gymplanner.core.*

/**
 * Құрылып не өзгертіліп жатқан бағдарлама. Әр әрекет жаңа көшірме қайтарады, сондықтан экран
 * өзгерісті бірден көреді. Serializable болғандықтан, экран бұрылса да жоғалмайды.
 */
data class Draft(
    val name: String = "",
    val typed: Boolean = false, // атауын адам өзі жазды, енді бөліктерден құралмайды
    val parts: List<String> = emptyList(),
    val chosen: List<Int> = emptyList(),
    val days: List<Int> = emptyList(),
    val changed: Boolean = false,
) : Serializable {
    fun rename(text: String) = copy(name = text.take(40), typed = true, changed = true)

    fun togglePart(id: String): Draft {
        val now = if (id in parts) parts - id else parts + id
        return copy(name = if (typed) name else partsName(now), parts = now, changed = true)
    }

    fun toggle(exercise: Int) =
        copy(
            chosen = if (exercise in chosen) chosen - exercise else chosen + exercise,
            changed = true,
        )

    fun moveUp(i: Int) = copy(chosen = swapUp(chosen, i), changed = true)

    fun onDays(now: Set<Int>) = copy(days = now.sorted(), changed = true)

    /** Атауы бос қалса, дене бөліктерінен құралады */
    fun title() =
        name
            .trim()
            .ifBlank { partsName(parts) }
            .ifBlank { tr("Менің бағдарламам", "Моя программа", "My routine") }
}

private fun partsName(parts: List<String>) = partsTitle(parts) { tr(it.kk, it.ru, it.en) }

/** Бар бағдарламаны өзгертуге ашу */
fun Gym.draftOf(p: WorkoutProgram) =
    Draft(planName(p.name), true, partsOf(muscles(p)), exercisesOf(p), weekdays(p))

/** Жаңа бағдарлама. weekly берілсе, сол апта күні бірден белгіленіп тұрады */
fun newDraft(weekly: LocalDate?) = Draft(days = listOfNotNull(weekly?.dayOfWeek?.value))
