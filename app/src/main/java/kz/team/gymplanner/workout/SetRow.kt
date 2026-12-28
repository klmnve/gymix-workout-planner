package kz.team.gymplanner.workout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** hint - бос өрісте сұр түспен тұратын мән, құсбелгі басылса сол жазылады */
@Composable
fun SetRow(
    number: Int,
    set: WorkoutSet,
    before: WorkoutSet?,
    hint: WorkoutSet?,
    onSave: (WorkoutSet) -> Unit,
    onDelete: () -> Unit,
) {
    var w by
        remember(set.id) { mutableStateOf(if (set.weightKg == 0.0) "" else trimKg(set.weightKg)) }
    var r by remember(set.id) { mutableStateOf(if (set.reps == 0) "" else set.reps.toString()) }
    val weight = if (w.isBlank()) hint?.weightKg ?: 0.0 else parseWeight(w)
    val reps = if (r.isBlank()) hint?.reps else parseReps(r)
    Row(
        Modifier.fillMaxWidth()
            .background(
                if (set.isDone)
                    Brush.horizontalGradient(
                        listOf(
                            BrandRed.copy(alpha = if (dark) 0.30f else 0.12f),
                            BrandBlue.copy(alpha = if (dark) 0.30f else 0.12f),
                        )
                    )
                else SolidColor(Color.Transparent)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        Arrangement.spacedBy(6.dp),
        Alignment.CenterVertically,
    ) {
        SetNumber(number, onDelete)
        FitText(
            before?.let { "${trimKg(it.weightKg)} × ${it.reps}" } ?: "–",
            Modifier.weight(1.1f),
            if (tight()) MaterialTheme.typography.labelMedium
            else MaterialTheme.typography.bodyMedium,
            MaterialTheme.colorScheme.onSurfaceVariant,
            align = TextAlign.Center,
            lines = 1,
        )
        Cell(
            w,
            hint?.let { trimKg(it.weightKg) } ?: "0",
            w.isBlank() || parseWeight(w) != null,
            KeyboardType.Decimal,
            tr("кг", "кг", "kg"),
            Modifier.weight(1f),
        ) {
            w = it
            onSave(set.typed(w, r))
        }
        Cell(
            r,
            hint?.reps?.toString() ?: "0",
            r.isBlank() || parseReps(r) != null,
            KeyboardType.Number,
            tr("рет", "повторения", "reps"),
            Modifier.weight(1f),
        ) {
            r = it
            onSave(set.typed(w, r))
        }
        val can = weight != null && reps != null
        SetCheck(number, set.isDone, can) {
            if (it) {
                w = if (weight == 0.0) w else trimKg(weight!!)
                r = "$reps"
            }
            onSave(set.copy(weightKg = weight ?: 0.0, reps = reps ?: 0, isDone = it))
        }
    }
}

/** Сеттің нөмірі, басылса өшіру мәзірі ашылады */
@Composable
private fun SetNumber(number: Int, onDelete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Box {
        val about = tr("$number-сет, мәзір", "Сет $number, меню", "Set $number, menu")
        Box(
            Modifier.size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { menu = true }
                .semantics { contentDescription = about },
            Alignment.Center,
        ) {
            Text("$number", fontWeight = FontWeight.Bold)
        }
        DropdownMenu(menu, { menu = false }) {
            DropdownMenuItem(
                {
                    Text(
                        tr("Сетті өшіру", "Удалить сет", "Delete set"),
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                {
                    menu = false
                    onDelete()
                },
            )
        }
    }
}

/** Орындалды құсбелгісі. can = false - кг не рет қате жазылған */
@Composable
private fun SetCheck(number: Int, done: Boolean, can: Boolean, onChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val label = tr("$number-сет орындалды", "Сет $number выполнен", "Set $number done")
    Box(
        Modifier.size(48.dp)
            .semantics { contentDescription = label }
            .toggleable(done, can, Role.Checkbox, onChange)
            .padding(4.dp)
            .clip(shape)
            .then(
                if (done) Modifier.background(BrandGradient)
                else
                    Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), shape)
            ),
        Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_check),
            null,
            Modifier.size(22.dp),
            if (done) Color.White
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (can) 1f else 0.4f),
        )
    }
}

@Composable
private fun Cell(
    value: String,
    hint: String,
    ok: Boolean,
    type: KeyboardType,
    label: String,
    modifier: Modifier,
    onChange: (String) -> Unit,
) =
    BasicTextField(
        value,
        { onChange(it.take(6)) },
        modifier.height(44.dp).semantics { contentDescription = label },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = type, imeAction = ImeAction.Next),
        textStyle =
            cellStyle()
                .copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                    .border(
                        1.dp,
                        if (ok) MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.error,
                        RoundedCornerShape(10.dp),
                    ),
                Alignment.Center,
            ) {
                if (value.isEmpty())
                    Text(
                        hint,
                        style = cellStyle(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                inner()
            }
        },
    )

@Composable
private fun cellStyle() =
    if (tight()) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyLarge
