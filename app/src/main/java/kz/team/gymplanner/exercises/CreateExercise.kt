package kz.team.gymplanner.exercises

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Тізімде жоқ өз жаттығуын жасау */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateExercise(
    muscles: List<Muscle>,
    tools: List<Equipment>,
    onBack: () -> Unit,
    onSave: (String, Set<Int>, Int?) -> Unit,
) =
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        var name by rememberSaveable { mutableStateOf("") }
        var chosen by rememberSaveable { mutableStateOf(emptyList<Int>()) }
        var gear by rememberSaveable { mutableStateOf<Int?>(null) }
        TopBar(tr("Жаттығу жасау", "Создать упражнение", "Create exercise"), onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                name,
                { name = it.take(60) },
                Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                label = { Text(tr("Атауы", "Название", "Name")) },
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
            )
            HomeCard {
                Text(
                    tr(
                        "Қай бұлшықет жұмыс істейді?",
                        "Какие мышцы работают?",
                        "Which muscles work?",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                BodyPair(
                    chosen,
                    Modifier.align(Alignment.CenterHorizontally)
                        .padding(vertical = 12.dp)
                        .size(190.dp, 200.dp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    muscles.forEach { m ->
                        FilterChip(
                            m.id in chosen,
                            { chosen = if (m.id in chosen) chosen - m.id else chosen + m.id },
                            { Text(muscleName(m.name)) },
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }
            HomeCard {
                Text(
                    tr("Құрал-жабдық", "Оборудование", "Equipment"),
                    Modifier.padding(bottom = 6.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tools.forEach { q ->
                        FilterChip(
                            gear == q.id,
                            { gear = if (gear == q.id) null else q.id },
                            { Text(equipmentName(q.name)) },
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }
        }
        BrandButton(
            tr("Сақтау", "Сохранить", "Save"),
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            name.isNotBlank(),
            R.drawable.ic_check,
        ) {
            onSave(name, chosen.toSet(), gear)
        }
    }
