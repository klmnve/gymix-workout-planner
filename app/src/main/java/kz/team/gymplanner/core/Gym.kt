package kz.team.gymplanner.core

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kz.team.gymplanner.plan.*

/** Беттерге керек деректің бәрі бір жерде. Базада бірдеңе өзгерсе, жаңа көшірмесі келеді. */
class Gym(
    val user: UserProfile,
    val programs: List<WorkoutProgram>,
    val contents: Map<Long, List<Int>>, // бағдарлама -> жаттығулары ретімен
    val plan: Map<Int, Long>, // апта күні (1..7) -> бағдарлама
    val dates: Map<LocalDate, Long>, // бір күнге ғана қойылғандар
    val exercises: Map<Int, Exercise>,
    val links: Map<Int, List<Int>>, // жаттығу -> бұлшықеттері
    val done: List<WorkoutSession>, // кемінде бір сеті белгіленген жаттығулар, жаңасы бірінші
    val sets: List<WorkoutSet>,
    val body: List<BodyMeasurement> = emptyList(), // өлшемдер, жаңасы бірінші
) {
    val byDay by lazy { done.groupBy { dayOf(it.startedAt) } }
    private val bySession by lazy { sets.groupBy { it.sessionId } }
    val street
        get() = user.place == "street"

    fun name(exercise: Int) = exercises[exercise]?.title.orEmpty()

    fun program(id: Long?) = programs.firstOrNull { it.id == id }

    fun training(d: LocalDate) = d in dates || d.dayOfWeek.value in user.days

    /** Сол күні не жасалады: бөлек қойылғаны апталық жоспардан жоғары */
    fun programOn(d: LocalDate) =
        program(dates[d] ?: plan[d.dayOfWeek.value].takeIf { d.dayOfWeek.value in user.days })

    /** Жоспарда болып, өткізіліп алған күн. Алғашқы жаттығудан бұрынғы күндер есептелмейді. */
    fun missed(d: LocalDate, today: LocalDate) =
        d < today &&
            training(d) &&
            d !in byDay &&
            done.isNotEmpty() &&
            d >= dayOf(done.last().startedAt)

    fun mark(d: LocalDate) = dayMark(d in byDay, training(d), programOn(d) != null)

    fun exercisesOf(p: WorkoutProgram) = contents[p.id].orEmpty()

    fun muscles(p: WorkoutProgram) = musclesOf(exercisesOf(p))

    fun musclesOf(exercises: List<Int>) = exercises.flatMap { links[it].orEmpty() }

    fun weekdays(p: WorkoutProgram) =
        plan.filter { it.value == p.id && it.key in user.days }.keys.sorted()

    /** 4 жаттығу · ~25 мин */
    fun about(p: WorkoutProgram) =
        exercisesOf(p).size.let { n ->
            countText(n) +
                if (n == 0) ""
                else " · ~${estimateMinutes(n, user.restSeconds)}\u00A0" + tr("мин", "мин", "min")
        }

    fun setsOf(s: WorkoutSession) = bySession[s.id].orEmpty()

    fun muscles(s: WorkoutSession) = musclesOf(setsOf(s).map { it.exerciseId }.distinct())
}

/** Базадағы әр өзгерісті тыңдап, беттерге дайын көшірмесін беріп тұрады */
class GymViewModel(app: Application) : AndroidViewModel(app) {
    private val db = WorkoutDatabase.get(app)

    private class Plans(
        val programs: List<WorkoutProgram>,
        val items: List<ProgramExercise>,
        val days: List<PlanDay>,
        val dates: List<PlanDate>,
    )

    private val plans =
        db.programDao().run { combine(programs(), exercises(), plan(), dates(), ::Plans) }
    private val workouts = db.workoutDao().run { combine(history(), doneSets(), ::Pair) }
    private val exercises = db.exerciseDao().run { combine(all(), muscleLinks(), ::Pair) }

    /** null - әлі оқылып жатыр */
    val gym: StateFlow<Gym?> =
        combine(plans, workouts, exercises, db.measurementDao().all(), ProfileStore.profile) {
                p,
                (history, sets),
                (all, links),
                body,
                user ->
                if (user == null) return@combine null
                // жүріп жатқан жаттығудың сеттері аяқталғанша саналмайды
                val finished = history.map { it.id }.toSet()
                val own = sets.filter { it.sessionId in finished }
                val trained = own.map { it.sessionId }.toSet()
                Gym(
                    user,
                    p.programs,
                    p.items.groupBy({ it.programId }, { it.exerciseId }),
                    p.days.associate { it.day to it.programId },
                    p.dates.associate { LocalDate.ofEpochDay(it.date) to it.programId },
                    all.associateBy { it.id },
                    links.groupBy({ it.exerciseId }, { it.muscleId }),
                    history.filter { it.id in trained },
                    own,
                    body,
                )
            }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}

/** Беттерге керек дерек: сурет пен жаттығу беті бұлшықеттер мен тарихты осыдан алады */
val LocalGym = compositionLocalOf<Gym?> { null }

/** Апта жолағындағы күннің белгісі */
enum class DayMark {
    DONE,
    REST,
    PLANNED,
    EMPTY,
}

fun dayMark(done: Boolean, training: Boolean, planned: Boolean) =
    if (done) DayMark.DONE
    else if (!training) DayMark.REST else if (planned) DayMark.PLANNED else DayMark.EMPTY

/** Бағдарламадан бастағанда әр жаттығуға қойылатын сет саны */
const val SETS_PER_EXERCISE = 3

private const val SET_SECONDS = 45

/** Шамамен ұзақтығы, 5 минутқа дейін дөңгелектелген */
fun estimateMinutes(exercises: Int, restSeconds: Int): Int {
    val minutes = exercises * SETS_PER_EXERCISE * (SET_SECONDS + restSeconds) / 60.0
    return (Math.round(minutes / 5) * 5).toInt().coerceAtLeast(5)
}

fun sessionTitle(s: WorkoutSession) =
    planName(s.title).ifBlank { tr("Жаттығу", "Тренировка", "Workout") }

fun sessionDate(time: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale(lang)).format(Date(time))

/** 18:05 – 18:57 */
fun sessionTime(s: WorkoutSession): String =
    SimpleDateFormat("HH:mm", Locale.US).let {
        it.format(Date(s.startedAt)) + " – " + it.format(Date(s.finishedAt ?: s.startedAt))
    }
