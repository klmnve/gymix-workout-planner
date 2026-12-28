package kz.team.gymplanner.plan

import android.app.Application
import androidx.lifecycle.*
import androidx.room.withTransaction
import java.time.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.*
import kz.team.gymplanner.core.*

/** Бағдарламалар мен жоспарды өзгерту. Әр өзгерісті «Қайтару» арқылы кері алуға болады. */
class PlanViewModel(app: Application) : AndroidViewModel(app) {
    private val db = WorkoutDatabase.get(app)
    private val dao = db.programDao()
    /** Басты беттегі прогресс картасында таңдалған ай, null - қазіргі апта мен ай */
    val shownMonth = MutableStateFlow<YearMonth?>(null)
    /** «Жаттығу» бетінде таңдалған апта күні, 0 - бүгін */
    val weekDay = MutableStateFlow(0)

    /** Өзгеріс алдындағы күй: қайтарғанда осы қайта жазылады */
    private class Saved(
        val programs: List<WorkoutProgram>,
        val items: List<ProgramExercise>,
        val days: List<PlanDay>,
        val dates: List<PlanDate>,
    )

    init {
        sortOld()
    }

    /** Бұрынғы нұсқада қосылған бағдарламалардың қайдан шыққаны бір рет анықталады */
    private fun sortOld() = viewModelScope.launch {
        db.withTransaction {
            val old = dao.programs().first().filter { it.source.isEmpty() }
            val sources = guessSources(old.map { it.name })
            old.forEach { dao.updateProgram(it.copy(source = sources[it.name] ?: OWN)) }
        }
    }

    private val lock = Mutex()

    /** Өзгерісті жасайды. onDone сол өзгерісті кері қайтаратын әрекетпен шақырылады. */
    private fun change(onDone: (undo: () -> Unit) -> Unit, act: suspend (UserProfile) -> Unit) =
        viewModelScope.launch {
            val user = ProfileStore.profile.value ?: return@launch
            val old = lock.withLock { copy().also { db.withTransaction { act(user) } } }
            onDone { restore(old, user.days) }
        }

    private suspend fun copy() =
        Saved(
            dao.programs().first(),
            dao.exercises().first(),
            dao.plan().first(),
            dao.dates().first(),
        )

    private fun restore(old: Saved, days: Set<Int>) = viewModelScope.launch {
        lock.withLock {
            db.withTransaction {
                dao.clearPrograms()
                old.programs.forEach { dao.addProgram(it) }
                old.items.forEach { dao.saveExercise(it) }
                old.days.forEach { dao.setPlanDay(it) }
                old.dates.forEach { dao.setPlanDate(it) }
            }
            setDays(days)
        }
    }

    private fun setDays(days: Set<Int>) {
        val user = ProfileStore.profile.value ?: return
        if (user.days != days) saveProfile(getApplication(), user.copy(days = days))
    }

    private suspend fun add(name: String, source: String, exercises: List<Int>): Long =
        dao.addProgram(WorkoutProgram(name = name, source = source)).also { write(it, exercises) }

    private suspend fun write(program: Long, exercises: List<Int>) =
        exercises.forEachIndexed { i, e ->
            dao.saveExercise(ProgramExercise(programId = program, exerciseId = e, position = i))
        }

    /** Күнге бағдарлама қою. once - тек осы күнге, әйтпесе апта сайын */
    fun assign(date: LocalDate, once: Boolean, p: WorkoutProgram, onDone: (() -> Unit) -> Unit) =
        change(onDone) { user ->
            if (once) return@change dao.setPlanDate(PlanDate(date.toEpochDay(), p.id))
            dao.clearPlanDate(date.toEpochDay())
            dao.setPlanDay(PlanDay(date.dayOfWeek.value, p.id))
            setDays(user.days + date.dayOfWeek.value)
        }

    /** Осы күнгі жоспарды алып тастау. rest - апта сайынғы демалыс күні болады */
    fun clear(date: LocalDate, rest: Boolean, onDone: (() -> Unit) -> Unit) =
        change(onDone) { user ->
            val day = date.dayOfWeek.value
            val once = dao.dates().first().any { it.date == date.toEpochDay() }
            dao.clearPlanDate(date.toEpochDay())
            if (rest || !once) dao.clearPlanDay(day)
            if (rest) setDays(user.days - day)
        }

    fun delete(programs: List<WorkoutProgram>, onDone: (() -> Unit) -> Unit) =
        change(onDone) { programs.forEach { dao.deleteProgram(it) } }

    /**
     * Өзі құрған бағдарлама: жаңа (p = null) не өзгертілген. days - апта күндері, date - тек бір
     * күнге қойылса
     */
    fun save(
        p: WorkoutProgram?,
        name: String,
        exercises: List<Int>,
        days: Set<Int>,
        date: LocalDate?,
        onDone: (() -> Unit) -> Unit,
    ) =
        change(onDone) { user ->
            val id = p?.id ?: add(name, OWN, exercises)
            if (p != null) {
                if (name != planName(p.name)) dao.updateProgram(p.copy(name = name))
                dao.clearExercises(id)
                write(id, exercises)
            }
            if (date != null) return@change dao.setPlanDate(PlanDate(date.toEpochDay(), id))
            val before = dao.plan().first().filter { it.programId == id }.map { it.day }.toSet()
            (before - days).forEach { dao.clearPlanDay(it) }
            (days - before).forEach { dao.setPlanDay(PlanDay(it, id)) }
            setDays(user.days + days)
        }

    /**
     * Дайын үлгіні тізімге қосады. days берілсе, апта сол күндерге бөлінеді: үлгінің өзі күн санына
     * бейімделеді. onDone(null) - жаттығулар әлі жүктелмеген, ештеңе өзгерген жоқ.
     */
    fun useTemplate(t: Template, days: Set<Int>, onDone: ((() -> Unit)?) -> Unit) =
        viewModelScope.launch {
            val street = ProfileStore.profile.value?.place == "street"
            val week = if (days.isEmpty()) t.days else t.week(days.size)
            val known = db.exerciseDao().all().first()
            val found = week.distinct().associateWith { it.find(known, street) }
            if (found.values.any { it.isEmpty() }) return@launch onDone(null)
            change(onDone) {
                val own = dao.programs().first().filter { it.source == t.id }
                // соңынан бастап қосылады: жаңасы жоғарыда тұратын тізімде бірінші күн бірінші
                // шығады
                val ids =
                    found.entries.reversed().associate { (day, exercises) ->
                        val same = own.firstOrNull { day.isNameOf(it.name, street) }
                        day to (same?.id ?: add(day.title(street), t.id, exercises))
                    }
                if (days.isEmpty()) return@change
                (1..7).forEach { dao.clearPlanDay(it) }
                days.sorted().zip(week).forEach { (d, f) ->
                    dao.setPlanDay(PlanDay(d, ids.getValue(f)))
                }
                setDays(days)
                dropUnused(t, own.filter { it.id !in ids.values }, known, street)
            }
        }

    /** Үлгінің бұрынғы бөлінісінен қалған, адам өзгертпеген бағдарламалар алынады */
    private suspend fun dropUnused(
        t: Template,
        old: List<WorkoutProgram>,
        known: List<Exercise>,
        street: Boolean,
    ) {
        val items = dao.exercises().first().groupBy({ it.programId }, { it.exerciseId })
        val planned = dao.dates().first().map { it.programId }.toSet()
        old.filter { it.id !in planned }
            .forEach { p ->
                val day = t.all.firstOrNull { it.isNameOf(p.name, street) }
                if (day != null && day.find(known, street) == items[p.id].orEmpty())
                    dao.deleteProgram(p)
            }
    }
}
