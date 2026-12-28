package kz.team.gymplanner.plan

import kz.team.gymplanner.core.*

/**
 * Дайын үлгінің бір күні: залға және далаға арналған жаттығулар, assets/exercises.tsv ішіндегі
 * ағылшынша атаулары
 */
class Focus(
    val kk: String,
    val ru: String,
    val en: String,
    val gym: List<String>,
    val street: List<String>,
) {
    val names
        get() = listOf(kk, ru, en)

    fun exercises(outside: Boolean) = if (outside) street else gym
}

/** Аяқ күні бірнеше үлгіде ортақ */
private val legDay =
    Focus(
        "Аяқ",
        "Ноги",
        "Legs",
        listOf(
            "Squat (Barbell)",
            "Leg Press (Machine)",
            "Lying Leg Curl (Machine)",
            "Standing Calf Raise (Machine)",
        ),
        listOf("Squat (Bodyweight)", "Lunge", "Glute Bridge", "Standing Calf Raise"),
    )

/**
 * Танымал бағдарлама. Әр күні «Бағдарламаларым» тізіміне бөлек бағдарлама болып қосылады. best -
 * аптасына неше күн ең қолайлы. weeks - адам 1, 2, ... 6 күн бара алса, апта қалай бөлінетіні: әр
 * сөз бір жаттығу, цифры - days ішіндегі күннің нөмірі. "12 3" - алғашқы екі күн бір жаттығуға
 * біріктірілген.
 */
class Template(
    val id: String,
    val name: Say,
    val tag: Say,
    val about: Say,
    val best: IntRange,
    val days: List<Focus>,
    private vararg val weeks: String,
) {
    private val parts by lazy {
        (days.indices.map { "${it + 1}" } + weeks.flatMap { it.split(" ") })
            .distinct()
            .associateWith(::join)
    }
    /** Осы үлгіден шығатын барлық бағдарлама, біріктірілгендерін қоса */
    val all
        get() = parts.values.toList()

    /** Аптасына n күн барғанда әр күні не жасалады */
    fun week(n: Int): List<Focus> {
        val six = weeks[n.coerceIn(1, 6) - 1].split(" ").map { parts.getValue(it) }
        return if (n == 7) six + six.first() else six
    }

    /**
     * Бірнеше күнді бір жаттығуға біріктіреді: әрқайсысынан негізгілері алынады, барлығы 6
     * жаттығудан аспайды
     */
    private fun join(digits: String): Focus {
        val some = digits.map { days[it - '1'] }
        if (some.size == 1) return some[0]
        val each = (6 / some.size).coerceAtLeast(1)
        fun take(list: (Focus) -> List<String>) = some.flatMap { list(it).take(each) }.distinct()
        fun title(name: (Focus) -> String) =
            some
                .joinToString(" + ") { name(it).substringAfter(": ") }
                .replaceFirstChar { it.uppercase() }
        return if (some.size == days.size)
            Focus("Бүкіл дене", "Всё тело", "Full body", take { it.gym }, take { it.street })
        else
            Focus(
                title { it.kk },
                title { it.ru },
                title { it.en },
                take { it.gym },
                take { it.street },
            )
    }

    /** Картада көрінетін алғашқы жаттығулар: әр күннен кезекпен алынады */
    fun preview(count: Int, outside: Boolean): List<String> {
        val every = days.map { it.exercises(outside) }
        return (0 until every.maxOf { it.size })
            .flatMap { i -> every.mapNotNull { it.getOrNull(i) } }
            .distinct()
            .take(count)
    }
}

val templates =
    listOf(
        Template(
            "ppl",
            Say("Push / Pull / Legs", "Push / Pull / Legs", "Push / Pull / Legs"),
            Say("Залдағы хит", "Хит в зале", "Gym favourite"),
            Say("Бұлшықет өсіруге", "Для роста мышц", "Builds muscle"),
            3..6,
            listOf(
                Focus(
                    "Push",
                    "Push",
                    "Push",
                    listOf(
                        "Bench Press (Barbell)",
                        "Shoulder Press (Dumbbell)",
                        "Lateral Raise (Dumbbell)",
                        "Triceps Pushdown (Cable)",
                    ),
                    listOf("Push Up", "Pike Pushup", "Chest Dip", "Diamond Push Up"),
                ),
                Focus(
                    "Pull",
                    "Pull",
                    "Pull",
                    listOf(
                        "Lat Pulldown (Cable)",
                        "Bent Over Row (Barbell)",
                        "Face Pull",
                        "Hammer Curl (Dumbbell)",
                    ),
                    listOf("Pull Up", "Inverted Row", "Wide Pull Up", "Chin Up"),
                ),
                legDay,
            ),
            "123",
            "12 3",
            "1 2 3",
            "1 2 3 123",
            "1 2 3 12 3",
            "1 2 3 1 2 3",
        ),
        Template(
            "ul",
            Say("Upper / Lower", "Upper / Lower", "Upper / Lower"),
            Say("Күш теңгерімі", "Баланс силы", "Balanced strength"),
            Say("Күш пен массаға", "Для силы и массы", "Strength and size"),
            2..4,
            listOf(
                Focus(
                    "Жоғарғы бөлік",
                    "Верх тела",
                    "Upper body",
                    listOf(
                        "Incline Bench Press (Dumbbell)",
                        "Wide Pull Up",
                        "Shoulder Press (Dumbbell)",
                        "Seated Cable Row",
                    ),
                    listOf("Push Up", "Wide Pull Up", "Pike Pushup", "Inverted Row"),
                ),
                Focus(
                    "Төменгі бөлік",
                    "Низ тела",
                    "Lower body",
                    listOf(
                        "Romanian Deadlift (Barbell)",
                        "Leg Press (Machine)",
                        "Leg Extension (Machine)",
                        "Standing Calf Raise (Machine)",
                    ),
                    listOf("Squat (Bodyweight)", "Lunge", "Glute Bridge", "Standing Calf Raise"),
                ),
            ),
            "12",
            "1 2",
            "1 2 12",
            "1 2 1 2",
            "1 2 1 2 12",
            "1 2 1 2 1 2",
        ),
        Template(
            "full",
            Say("Full Body база", "Full Body База", "Full Body Basics"),
            Say("Тонус үшін", "Для тонуса", "For tone"),
            Say(
                "Бүкіл дене бір жаттығуда",
                "Всё тело за одну тренировку",
                "Whole body in one workout",
            ),
            1..3,
            listOf(
                Focus(
                    "Бүкіл дене",
                    "Всё тело",
                    "Full body",
                    listOf("Goblet Squat", "Chest Dip", "Bent Over Row (Barbell)", "Plank"),
                    listOf("Squat (Bodyweight)", "Chest Dip", "Inverted Row", "Plank"),
                )
            ),
            "1",
            "1 1",
            "1 1 1",
            "1 1 1 1",
            "1 1 1 1 1",
            "1 1 1 1 1 1",
        ),
        Template(
            "arnold",
            Say("Арнольд сплиті", "Арнольд Сплит", "Arnold Split"),
            Say("Тәжірибелілерге", "Продвинутый", "Advanced"),
            Say("Классикалық үлкен көлем", "Классика, большой объём", "Classic high volume"),
            3..6,
            listOf(
                Focus(
                    "Арнольд: кеуде, арқа",
                    "Арнольд: грудь, спина",
                    "Arnold: chest, back",
                    listOf(
                        "Bench Press (Barbell)",
                        "Bent Over Row (Barbell)",
                        "Incline Bench Press (Barbell)",
                        "Wide Pull Up",
                    ),
                    listOf("Push Up", "Wide Pull Up", "Decline Push Up", "Inverted Row"),
                ),
                Focus(
                    "Арнольд: иық, қол",
                    "Арнольд: плечи, руки",
                    "Arnold: shoulders, arms",
                    listOf(
                        "Overhead Press (Barbell)",
                        "Lateral Raise (Dumbbell)",
                        "EZ Bar Biceps Curl",
                        "Skullcrusher (Barbell)",
                    ),
                    listOf("Pike Pushup", "Chin Up", "Bench Dip", "Diamond Push Up"),
                ),
                legDay,
            ),
            "123",
            "12 3",
            "1 2 3",
            "1 2 3 123",
            "1 2 3 12 3",
            "1 2 3 1 2 3",
        ),
        Template(
            "five",
            Say("Күніне бір бөлік", "Одна группа в день", "One area a day"),
            Say("Кардиомен", "С кардио", "With cardio"),
            Say(
                "Әр күні бір бұлшықет тобы",
                "Каждый день своя группа мышц",
                "A different muscle group each day",
            ),
            4..5,
            listOf(
                Focus(
                    "Кеуде",
                    "Грудь",
                    "Chest",
                    listOf(
                        "Bench Press (Barbell)",
                        "Incline Bench Press (Dumbbell)",
                        "Butterfly (Pec Deck)",
                        "Triceps Pushdown (Cable)",
                    ),
                    listOf("Push Up", "Decline Push Up", "Chest Dip", "Diamond Push Up"),
                ),
                Focus(
                    "Арқа",
                    "Спина",
                    "Back",
                    listOf(
                        "Lat Pulldown (Cable)",
                        "Bent Over Row (Barbell)",
                        "Seated Cable Row",
                        "Hammer Curl (Dumbbell)",
                    ),
                    listOf("Pull Up", "Wide Pull Up", "Inverted Row", "Chin Up"),
                ),
                legDay,
                Focus(
                    "Иық және қол",
                    "Плечи и руки",
                    "Shoulders and arms",
                    listOf(
                        "Shoulder Press (Dumbbell)",
                        "Lateral Raise (Dumbbell)",
                        "EZ Bar Biceps Curl",
                        "Triceps Pushdown (Cable)",
                    ),
                    listOf("Pike Pushup", "Chin Up", "Bench Dip", "Diamond Push Up"),
                ),
                Focus(
                    "Кардио",
                    "Кардио",
                    "Cardio",
                    listOf("Treadmill", "Rowing Machine", "Burpee", "Mountain Climber"),
                    listOf("Jumping Jack", "Burpee", "Mountain Climber", "High Knees"),
                ),
            ),
            "12345",
            "12 345",
            "12 3 45",
            "1 2 3 45",
            "1 2 3 4 5",
            "1 2 3 4 5 12",
        ),
    )

fun templateOf(source: String) = templates.firstOrNull { it.id == source }

/**
 * n жаттығуды аптаға бөледі: алдымен адамның өз күндері, содан кейін арасында демалысы біркелкі
 * күндер алынады
 */
fun suggestDays(n: Int, mine: Set<Int>): Set<Int> {
    fun rest(days: List<Int>): Int { // аз болса, демалыс біркелкі
        val gaps = days.mapIndexed { i, d ->
            if (i < days.lastIndex) days[i + 1] - d else days[0] + 7 - d
        }
        val row =
            gaps
                .fold(1 to 1) { (now, max), g ->
                    (if (g == 1) now + 1 else 1).let { it to maxOf(max, it) }
                }
                .second
        return gaps.sumOf { it * it } * 10 + row
    }
    return (1..127)
        .map { bits -> (1..7).filter { bits shr (it - 1) and 1 == 1 } }
        .filter { it.size == n }
        .minBy { days -> rest(days) - 1000 * days.count { it in mine } }
        .toSet()
}

private val outdoors = listOf(" (далада)", " (улица)", " (outdoors)")

private val focuses = templates.flatMap { it.all }

/** Үлгідегі атаулар бойынша жаттығулардың нөмірлері. Дәл атауы болмаса, ең қысқа ұқсасы алынады. */
fun Focus.find(all: List<Exercise>, street: Boolean): List<Int> =
    exercises(street)
        .mapNotNull { word ->
            val exact = all.filter { it.name.equals(word, ignoreCase = true) }
            val like = all.filter { it.name.contains(word, ignoreCase = true) }
            (exact.maxByOrNull { it.id } ?: like.minByOrNull { it.name.length })?.id
        }
        .distinct()

fun Focus.title(street: Boolean = false) =
    tr(kk, ru, en) + if (street) " (" + tr("далада", "улица", "outdoors") + ")" else ""

/** Сақталған бағдарлама осы күннен жасалған ба? Қай тілде сақталғаны маңызды емес. */
fun Focus.isNameOf(saved: String, street: Boolean): Boolean {
    val end = outdoors.firstOrNull { saved.endsWith(it) }
    return (end != null) == street && saved.removeSuffix(end.orEmpty()) in names
}

/**
 * Дайын үлгіден не дене бөліктерінен шыққан атау басқа тілде сақталса да, таңдалған тілде
 * көрсетіледі. Қолданушы ойлап тапқан атау өзгермейді.
 */
fun planName(saved: String): String {
    val end = outdoors.firstOrNull { saved.endsWith(it) }
    val name = saved.removeSuffix(end.orEmpty())
    focuses
        .firstOrNull { name in it.names }
        ?.let {
            return it.title(end != null)
        }
    val parts =
        name.split(", ").map { w ->
            bodyParts
                .firstOrNull { p ->
                    listOf(p.kk, p.ru, p.en).any { it.equals(w, ignoreCase = true) }
                }
                ?.id ?: return saved
        }
    return partsTitle(parts) { tr(it.kk, it.ru, it.en) }
}

/**
 * Бұрын қосылған бағдарламалардың үлгісін атауынан табады: атау бірнеше үлгіде болса, көбірек
 * сәйкес келгені алынады
 */
fun guessSources(names: List<String>): Map<String, String> {
    fun fits(t: Template, name: String) =
        t.days.any { it.isNameOf(name, false) || it.isNameOf(name, true) }
    val best = templates.sortedByDescending { t -> names.count { fits(t, it) } }
    return names.mapNotNull { n -> best.firstOrNull { fits(it, n) }?.let { n to it.id } }.toMap()
}

/** Бағдарламаларды шыққан жері бойынша топтау: үлгі -> бағдарламалары, null - өзі құрғандары */
fun groups(programs: List<WorkoutProgram>): List<Pair<Template?, List<WorkoutProgram>>> =
    programs.groupBy { templateOf(it.source) }.toList()
