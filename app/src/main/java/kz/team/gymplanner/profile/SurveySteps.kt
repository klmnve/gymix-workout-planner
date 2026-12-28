package kz.team.gymplanner.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Аты. Алғашқы танысуда сұрақ жылырақ қойылады (first). */
@Composable
fun NameStep(a: Answers, first: Boolean, onChange: (Answers) -> Unit) {
    Question(
        R.drawable.art_clipboard,
        if (first)
            tr(
                "Танысайық! Атыңыз кім?",
                "Давайте знакомиться! Как вас зовут?",
                "Let's get acquainted! What's your name?",
            )
        else tr("Атыңыз кім?", "Как вас зовут?", "What's your name?"),
        tr(
            "Тек осы телефонда сақталады.",
            "Хранится только на этом телефоне.",
            "Stays on this phone only.",
        ),
    )
    OutlinedTextField(
        a.name,
        { onChange(a.copy(name = it.take(30))) },
        Modifier.fillMaxWidth(),
        label = { Text(tr("Аты", "Имя", "Name")) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words, imeAction = ImeAction.Done),
    )
}

@Composable
fun GenderStep(a: Answers, onChange: (Answers) -> Unit) {
    Question(
        null,
        tr("Жынысыңызды таңдаңыз", "Укажите ваш пол", "Choose your gender"),
        tr(
            "Суреттер соған қарай шығады.",
            "От этого зависят картинки.",
            "The pictures depend on it.",
        ),
    )
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        listOf("m", "f").forEach { g ->
            BodyChoice(g == "f", a.gender == g, Modifier.weight(1f)) {
                onChange(a.copy(gender = g))
            }
        }
    }
}

@Composable
fun GoalStep(a: Answers, onChange: (Answers) -> Unit) {
    Question(
        R.drawable.art_trophy,
        tr("Мақсатыңыз қандай?", "Какая у вас цель?", "What is your goal?"),
        tr(
            "Демалыс уақыты осыған қарай қойылады.",
            "От неё зависит время отдыха.",
            "It sets your rest time.",
        ),
    )
    listOf(
            "gain" to R.drawable.ic_up,
            "lose" to R.drawable.ic_down,
            "muscle" to R.drawable.ic_dumbbell,
            "fit" to R.drawable.ic_heart,
        )
        .forEach { (goal, icon) ->
            Option(goalName(goal), null, a.goal == goal, { onChange(a.copy(goal = goal)) }) {
                Icon(painterResource(icon), null)
            }
        }
}

@Composable
fun BodyStep(a: Answers, onChange: (Answers) -> Unit) {
    Question(
        R.drawable.art_scale,
        tr("Бойыңыз бен салмағыңыз?", "Ваш рост и вес?", "Your height and weight?"),
        tr("Бос қалдыруға болады.", "Можно оставить пустым.", "You can leave it blank."),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberField(
            tr("Бойы, см", "Рост, см", "Height, cm"),
            a.height,
            "170",
            a.heightOk,
            KeyboardType.Number,
            "100–250",
            Modifier.weight(1f),
        ) {
            onChange(a.copy(height = it))
        }
        NumberField(
            tr("Салмағы, кг", "Вес, кг", "Weight, kg"),
            a.weight,
            "65",
            a.weightOk,
            KeyboardType.Decimal,
            "25–300",
            Modifier.weight(1f),
        ) {
            onChange(a.copy(weight = it))
        }
    }
}

@Composable
fun ActivityStep(a: Answers, onChange: (Answers) -> Unit) {
    Question(
        R.drawable.art_flame,
        tr("Қаншалықты белсендісіз?", "Насколько вы активны?", "How active are you?"),
        null,
    )
    repeat(4) { i ->
        Option(
            activityName(i),
            activityAbout(i),
            a.activity == i,
            { onChange(a.copy(activity = i)) },
        ) {
            Level(i + 1)
        }
    }
}

@Composable
fun DaysStep(a: Answers, onChange: (Answers) -> Unit) {
    Question(
        R.drawable.art_calendar,
        tr("Қай күндері жаттығасыз?", "По каким дням тренируетесь?", "Which days do you train?"),
        tr(
            "Бағдарлама осы күндерге бөлінеді.",
            "Программа распределится по этим дням.",
            "Your program will fit these days.",
        ),
    )
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
        Arrangement.Center,
        Alignment.CenterVertically,
    ) {
        Text(
            "${a.days.size}",
            fontSize = 64.sp,
            lineHeight = 68.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Soft(
            tr("күн\nаптасына", "дн.\nв неделю", "days\na week"),
            Modifier.padding(start = 12.dp),
            MaterialTheme.typography.titleMedium,
        )
    }
    DayToggles(a.days.toSet()) { onChange(a.copy(days = it.sorted())) }
    Recommended(a.days.size == 3)
}

@Composable
fun TimeStep(a: Answers, onChange: (Answers) -> Unit) {
    Question(
        R.drawable.art_stopwatch,
        tr(
            "Әдетте қашан жаттығасыз?",
            "Во сколько обычно тренируетесь?",
            "When do you usually train?",
        ),
        tr(
            "30 минут бұрын еске саламыз.",
            "Напомним за 30 минут.",
            "We'll remind you 30 minutes before.",
        ),
    )
    TimeOptions(a.time) { onChange(a.copy(time = it)) }
}

@Composable
fun PlaceStep(a: Answers, onChange: (Answers) -> Unit) {
    Question(
        R.drawable.art_dumbbell,
        tr("Қайда жаттығасыз?", "Где вы тренируетесь?", "Where do you train?"),
        tr(
            "Бағдарлама осы жерге сай құрылады.",
            "Программа подстроится под это место.",
            "Your program will fit this place.",
        ),
    )
    Option(
        tr("Залда", "В зале", "Gym"),
        tr(
            "Штанга, гантель, тренажерлер",
            "Штанга, гантели, тренажёры",
            "Barbells, dumbbells, machines",
        ),
        a.place == "gym",
        { onChange(a.copy(place = "gym")) },
    ) {
        Icon(painterResource(R.drawable.ic_dumbbell), null)
    }
    Option(
        tr("Далада", "На улице", "Outdoors"),
        tr("Турник және өз салмағымен", "Турник и свой вес", "Pull-up bar and bodyweight"),
        a.place == "street",
        { onChange(a.copy(place = "street")) },
    ) {
        Icon(painterResource(R.drawable.ic_bar), null)
    }
}

/** Жынысын таңдау картасы: таңдалғанының бұлшықеттері жанады */
@Composable
private fun BodyChoice(female: Boolean, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val light by animateFloatAsState(if (on) 1f else 0f, tween(500), label = "body")
    Column(
        modifier
            .tile(on, 22.dp)
            .selectable(on, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BodyFigure(
            emptyList(),
            Modifier.fillMaxWidth().height(if (narrow()) 210.dp else 270.dp),
            BodyView.WHOLE_FRONT,
            listOf(1, 2, 4, 6, 10, 14).associateWith { light },
            female,
        )
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(if (female) R.drawable.ic_female else R.drawable.ic_male),
                null,
                Modifier.size(24.dp),
                if (on) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FitText(
                genderName(if (female) "f" else "m"),
                Modifier.padding(start = 6.dp),
                MaterialTheme.typography.titleMedium,
                weight = FontWeight.Bold,
                lines = 1,
            )
        }
    }
}

/** Кеңес белгісі: дәл 3 күн таңдалса, құсбелгіге ауысады */
@Composable
private fun Recommended(done: Boolean) =
    Box(Modifier.fillMaxWidth().padding(top = 8.dp), Alignment.Center) {
        Tag(
            tr(
                "Аптасына 3 рет ұсынылады",
                "Рекомендуем 3 раза в неделю",
                "3 times a week is recommended",
            ),
            if (done) Green else MaterialTheme.colorScheme.primary,
            icon = if (done) R.drawable.ic_check else R.drawable.ic_heart,
        )
    }

@Composable
private fun Question(art: Int?, title: String, hint: String?) =
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            if (hint != null) Soft(hint, Modifier.padding(top = 6.dp))
        }
        if (art != null) Art(art, if (narrow()) 64.dp else 92.dp, Modifier.padding(start = 10.dp))
    }

/** Белсенділік деңгейі: 4 бағаннан n-і толы */
@Composable
private fun Level(n: Int) =
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
        repeat(4) { i ->
            Box(
                Modifier.width(4.dp)
                    .height((7 + i * 4).dp)
                    .clip(CircleShape)
                    .background(LocalContentColor.current.copy(alpha = if (i < n) 1f else 0.3f))
            )
        }
    }

@Composable
private fun NumberField(
    label: String,
    value: String,
    example: String,
    ok: Boolean,
    type: KeyboardType,
    range: String,
    modifier: Modifier,
    onChange: (String) -> Unit,
) =
    OutlinedTextField(
        value,
        { onChange(it.take(6)) },
        modifier,
        label = { Text(label) },
        placeholder = { Text(example) },
        isError = !ok,
        supportingText = { if (!ok) Text(range) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.headlineSmall,
        keyboardOptions = KeyboardOptions(keyboardType = type, imeAction = ImeAction.Next),
    )
