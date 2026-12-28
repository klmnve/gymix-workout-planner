package kz.team.gymplanner.workout

import kz.team.gymplanner.core.*

/** goals - сауалнамадағы мақсаттар: gain, lose, muscle, fit. source - сөз қайдан алынғаны */
class Quote(val text: Say, val author: Say, val source: Say, vararg val goals: String)

private val arnold = Say("Арнольд Шварценеггер", "Арнольд Шварценеггер", "Arnold Schwarzenegger")

private val kipchoge = Say("Элиуд Кипчоге", "Элиуд Кипчоге", "Eliud Kipchoge")

private val epictetus = Say("Эпиктет", "Эпиктет", "Epictetus")

private val abai = Say("Абай Құнанбайұлы", "Абай Кунанбаев", "Abai Kunanbaiuly")

/**
 * Жаттығу басталғанда шығатын сөздер. Тек дереккөзі табылған сөздер алынды, аудармасы өзіміздікі.
 * Жаңасын қосқанда source өрісіне кітабын, сұхбатын не фильмін міндетті түрде жазыңыз.
 */
val quotes =
    listOf(
        Quote(
            Say(
                "Соңғы екі, үш не төрт қайталау: бұлшықетті өсіретін дәл солар.",
                "Последние два, три или четыре повторения: именно они заставляют мышцу расти.",
                "The last two or three or four repetitions, that's what makes the muscle then " +
                    "grow.",
            ),
            arnold,
            Say("«Качая железо» фильмі, 1977", "Фильм «Качая железо», 1977", "Pumping Iron, 1977"),
            "muscle",
        ),
        Quote(
            Say(
                "Ақырын жүріп, анық бас,\nЕңбегің кетпес далаға.",
                "Иди не спеша, но ступай уверенно,\nи твой труд не пропадёт даром.",
                "Walk slowly, but step surely,\nand your work will not be wasted.",
            ),
            abai,
            Say(
                "«Әсемпаз болма әрнеге» өлеңі",
                "Стихотворение «Әсемпаз болма әрнеге»",
                "From the poem “Әсемпаз болма әрнеге”",
            ),
            "lose",
            "gain",
            "fit",
        ),
        Quote(
            Say(
                "Ұлы нәрсенің ешқайсысы бірден жасалмайды: жүзім де, інжір де бірден піспейді.",
                "Ничто великое не создаётся внезапно, как не созревает вдруг ни виноград, ни " +
                    "инжир.",
                "No great thing is created suddenly, any more than a bunch of grapes or a fig.",
            ),
            epictetus,
            Say("«Әңгімелер», I кітап, 15", "«Беседы», книга I, 15", "Discourses, book I, 15"),
            "gain",
            "muscle",
            "lose",
        ),
        Quote(
            Say(
                "Тек тамақпен адам денін сау ұстай алмайды, оған қимыл да керек.",
                "Одна еда не сохранит человеку здоровье, ему нужны ещё и упражнения.",
                "Eating alone will not keep a man well; he must also take exercise.",
            ),
            Say("Гиппократ", "Гиппократ", "Hippocrates"),
            Say("«Өмір салты туралы» еңбегі", "Трактат «О диете»", "Regimen"),
            "lose",
            "fit",
        ),
        Quote(
            Say(
                "Төте жол жоқ. Бәрі қайталау, қайталау, қайталау.",
                "Коротких путей нет. Всё решают повторения, повторения, повторения.",
                "There are no shortcuts. Everything is reps, reps, reps.",
            ),
            arnold,
            Say(
                "«Вспомнить всё» кітабы, 2012",
                "Книга «Вспомнить всё», 2012",
                "Total Recall, 2012",
            ),
            "muscle",
            "gain",
        ),
        Quote(
            Say(
                "Оның әр минутын жек көрдім. Бірақ өзіме айттым: «Қазір шыда да, қалған өміріңді " +
                    "чемпион болып өткіз».",
                "Я ненавидел каждую минуту. Но сказал себе: «Потерпи сейчас и живи до конца " +
                    "жизни чемпионом».",
                "I hated every minute of it. But I said to myself, “Suffer now, and live the " +
                    "rest of your life as a champion.”",
            ),
            Say("Мұхаммед Әли", "Мухаммед Али", "Muhammad Ali"),
            Say("Newsweek журналы, 1978", "Журнал Newsweek, 1978", "Newsweek, 1978"),
            "lose",
            "muscle",
        ),
        Quote(
            Say(
                "Дене шынықтыру сау дененің басты кілттерінің бірі ғана емес, ол белсенді әрі " +
                    "шығармашыл ой еңбегінің де негізі.",
                "Физическая форма не только один из главных ключей к здоровому телу, но и основа " +
                    "живой творческой работы ума.",
                "Physical fitness is not only one of the most important keys to a healthy body, " +
                    "it is the basis of dynamic and creative intellectual activity.",
            ),
            Say("Джон Кеннеди", "Джон Кеннеди", "John F. Kennedy"),
            Say("Sports Illustrated, 1960", "Sports Illustrated, 1960", "Sports Illustrated, 1960"),
            "fit",
        ),
        Quote(
            Say(
                "Дүниеде күш салмай, ауырсынбай, қиналмай қол жеткізген ештеңенің құны жоқ.",
                "Ничто в мире не стоит того, чтобы его иметь или делать, если оно не требует " +
                    "усилий, боли и трудностей.",
                "Nothing in the world is worth having or worth doing unless it means effort, " +
                    "pain, difficulty.",
            ),
            Say("Теодор Рузвельт", "Теодор Рузвельт", "Theodore Roosevelt"),
            Say("Де-Мойндағы сөзі, 1910", "Речь в Де-Мойне, 1910", "Speech in Des Moines, 1910"),
            "gain",
            "muscle",
        ),
        Quote(
            Say(
                "Жеңілісті қабылдай аламын: әркім бірдеңеден сүрінеді. Бірақ әрекет жасамауды " +
                    "қабылдай алмаймын.",
                "Я могу принять неудачу: каждый в чём-то терпит неудачу. Но я не могу принять " +
                    "отказ от попытки.",
                "I can accept failure. Everyone fails at something. But I can't accept not trying.",
            ),
            Say("Майкл Джордан", "Майкл Джордан", "Michael Jordan"),
            Say(
                "I Can't Accept Not Trying кітабы, 1994",
                "Книга I Can't Accept Not Trying, 1994",
                "I Can't Accept Not Trying, 1994",
            ),
            "lose",
            "gain",
            "fit",
        ),
        Quote(
            Say(
                "Өмірде тек тәртіпті адам ғана еркін.",
                "По-настоящему свободны в жизни только дисциплинированные.",
                "Only the disciplined ones are free in life.",
            ),
            kipchoge,
            Say(
                "Оксфорд одағындағы сөзі, 2017",
                "Речь в Оксфордском союзе, 2017",
                "Oxford Union speech, 2017",
            ),
            "lose",
            "fit",
        ),
        Quote(
            Say(
                "Күш жеңістен келмейді. Күшіңді өсіретін сенің күресің.",
                "Сила приходит не от побед. Силу развивает твоя борьба.",
                "Strength does not come from winning. Your struggles develop your strengths.",
            ),
            arnold,
            Say(
                "Boston Globe сұхбаты, 1982",
                "Интервью Boston Globe, 1982",
                "Boston Globe interview, 1982",
            ),
            "gain",
            "muscle",
        ),
        Quote(
            Say(
                "Талап, еңбек, терең ой,\nҚанағат, рақым ойлап қой:\nБес асыл іс, көнсеңіз.",
                "Стремление, труд, глубокая мысль,\nумеренность и милосердие:\n" +
                    "пять благородных дел, если примешь их.",
                "Drive, work, deep thought,\ncontentment and kindness:\n" +
                    "five noble things, if you accept them.",
            ),
            abai,
            Say(
                "«Ғылым таппай мақтанба» өлеңі",
                "Стихотворение «Ғылым таппай мақтанба»",
                "From the poem “Ғылым таппай мақтанба”",
            ),
            "muscle",
            "fit",
        ),
        Quote(
            Say(
                "Қиын болғандықтан батылымыз жетпейді емес, батылымыз жетпегендіктен қиын.",
                "Мы не решаемся не потому, что трудно. Трудно потому, что мы не решаемся.",
                "It is not because things are difficult that we do not dare; it is because we do " +
                    "not dare that they are difficult.",
            ),
            Say("Сенека", "Сенека", "Seneca"),
            Say("«Луцилийге хаттар», 104", "«Письма к Луцилию», 104", "Letters to Lucilius, 104"),
            "lose",
            "gain",
        ),
        Quote(
            Say(
                "Әр дағды өзіне сай іспен сақталады да, нығаяды: жүру жүрумен, жүгіру жүгірумен.",
                "Любой навык сохраняется и растёт от своего дела: ходьба от ходьбы, бег от бега.",
                "Every habit and faculty is preserved and increased by its own actions: walking " +
                    "by walking, running by running.",
            ),
            epictetus,
            Say("«Әңгімелер», II кітап, 18", "«Беседы», книга II, 18", "Discourses, book II, 18"),
            "fit",
        ),
        Quote(
            Say(
                "Денеңнің күші мен сұлулығы қандай болатынын көрмей, немқұрайлықпен қартаю ұят.",
                "Стыдно состариться по небрежности, так и не увидев, каким сильным и красивым " +
                    "может стать твоё тело.",
                "It is a disgrace to grow old through sheer carelessness before seeing what your " +
                    "body can become in strength and beauty.",
            ),
            Say("Сократ", "Сократ", "Socrates"),
            Say(
                "Ксенофонт, «Сократ туралы естеліктер», III, 12",
                "Ксенофонт, «Воспоминания о Сократе», III, 12",
                "Xenophon, Memorabilia, III, 12",
            ),
            "muscle",
            "fit",
        ),
    )

fun quotesFor(goal: String) = quotes.filter { goal in it.goals }.ifEmpty { quotes }
