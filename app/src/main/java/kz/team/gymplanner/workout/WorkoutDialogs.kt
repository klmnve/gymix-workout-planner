package kz.team.gymplanner.workout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

@Composable
fun OrderDialog(
    items: List<WorkoutItem>,
    name: (Int) -> String,
    onUp: (Int) -> Unit,
    onClose: () -> Unit,
) =
    FloatSheet(tr("Жаттығулар реті", "Порядок упражнений", "Exercise order"), null, onClose) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(8.dp),
        ) {
            items.forEachIndexed { i, e ->
                Row(
                    Modifier.fillMaxWidth().tile().padding(start = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${i + 1}",
                        Modifier.width(26.dp),
                        MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        name(e.id),
                        Modifier.weight(1f).padding(vertical = 10.dp),
                        fontWeight = FontWeight.Medium,
                    )
                    IconButton({ onUp(i) }, enabled = i > 0) {
                        Icon(
                            painterResource(R.drawable.ic_chevron_down),
                            tr("Жоғары", "Выше", "Up"),
                            Modifier.rotate(180f),
                        )
                    }
                    IconButton({ onUp(i + 1) }, enabled = i < items.lastIndex) {
                        Icon(
                            painterResource(R.drawable.ic_chevron_down),
                            tr("Төмен", "Ниже", "Down"),
                        )
                    }
                }
            }
        }
        BrandButton(tr("Дайын", "Готово", "Done"), Modifier.padding(top = 14.dp), onClick = onClose)
    }

@Composable
fun PairDialog(
    others: List<WorkoutItem>,
    name: (Int) -> String,
    onPick: (WorkoutItem) -> Unit,
    onClose: () -> Unit,
) =
    FloatSheet(
        tr("Қай жаттығумен бірге?", "С каким упражнением?", "Pair with which exercise?"),
        null,
        onClose,
    ) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(8.dp),
        ) {
            if (others.isEmpty())
                Soft(
                    tr(
                        "Алдымен тағы бір жаттығу қосыңыз.",
                        "Сначала добавьте ещё одно упражнение.",
                        "Add another exercise first.",
                    )
                )
            others.forEach { e ->
                Text(
                    name(e.id),
                    Modifier.fillMaxWidth()
                        .tile()
                        .clickable(role = Role.Button) { onPick(e) }
                        .padding(14.dp),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }

@Composable
fun SettingsDialog(awake: Boolean, onAwake: (Boolean) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var signal by remember { mutableStateOf(option(context, "timerSignal")) }
    FloatSheet(tr("Баптау", "Настройки", "Settings"), null, onClose) {
        Group {
            Line(
                R.drawable.ic_phone,
                tr("Экран сөнбесін", "Не гасить экран", "Keep the screen on"),
                on = awake,
            ) {
                onAwake(!awake)
            }
            Line(
                R.drawable.ic_sound,
                tr("Демалыс дыбысы", "Звук после отдыха", "Rest timer sound"),
                last = true,
                on = signal,
            ) {
                signal = !signal
                saveOption(context, "timerSignal", signal)
            }
        }
        BrandButton(tr("Дайын", "Готово", "Done"), Modifier.padding(top = 14.dp), onClick = onClose)
    }
}

@Composable
fun DiscardDialog(onClose: () -> Unit, onYes: () -> Unit) =
    Ask(
        tr("Жаттығуды жоясыз ба?", "Удалить тренировку?", "Discard this workout?"),
        tr(
            "Жазылған сеттер қайтарылмайды.",
            "Записанные сеты нельзя будет вернуть.",
            "Logged sets can't be recovered.",
        ),
        tr("Жою", "Удалить", "Discard"),
        onClose,
        onYes,
    )
