package kz.team.gymplanner.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Calendar
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** «+» мәзіріндегі салмақ пен өлшем жазу. Толтырылмағандары сақталмайды. */
@Composable
fun WeightSheet(g: Gym, go: Guide, vm: BodyViewModel = viewModel()) =
    FloatSheet(
        tr("Салмақ пен өлшем", "Вес и замеры", "Weight and measurements"),
        dateText(Calendar.getInstance()),
        go::hide,
        R.drawable.art_scale,
    ) {
        val last = g.body.firstOrNull { it.weightKg != null }
        var weight by rememberSaveable { mutableStateOf("") }
        var sizes by rememberSaveable { mutableStateOf(List(4) { "" }) }
        val weightOk = weight.isBlank() || parseBodyWeight(weight) != null
        val sizesOk = sizes.all { it.isBlank() || parseSize(it) != null }
        val filled = weight.isNotBlank() || sizes.any { it.isNotBlank() }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            WeightRow(weight, last?.weightKg, weightOk) { weight = it }
            if (last != null)
                Soft(
                    tr("Соңғы рет", "В прошлый раз", "Last time") +
                        ": ${trimKg(last.weightKg!!)} " +
                        tr("кг", "кг", "kg") +
                        ", " +
                        shortDate(dayOf(last.date)),
                    Modifier.padding(top = 8.dp, start = 4.dp),
                )
            Text(
                tr(
                    "Дене өлшемдері, см (міндетті емес)",
                    "Замеры тела, см (по желанию)",
                    "Body sizes, cm (optional)",
                ),
                Modifier.padding(top = 16.dp, bottom = 4.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            SizeFields(g, sizes) { sizes = it }
        }
        BrandButton(
            tr("Сақтау", "Сохранить", "Save"),
            Modifier.padding(top = 16.dp),
            filled && weightOk && sizesOk,
            R.drawable.ic_check,
        ) {
            val kg = parseBodyWeight(weight)
            val (waist, chest, hips, arm) = sizes.map { parseSize(it) }
            go.hide()
            vm.save(
                BodyMeasurement(
                    date = System.currentTimeMillis(),
                    weightKg = kg,
                    waistCm = waist,
                    chestCm = chest,
                    hipsCm = hips,
                    armCm = arm,
                )
            ) { undo ->
                val about = kg?.let { ": ${trimKg(it)} " + tr("кг", "кг", "kg") }.orEmpty()
                go.say(tr("Жазылды", "Записано", "Saved") + about, undo)
            }
        }
    }

/** Үлкен салмақ өрісі, екі жағында 0,1 кг батырмалары */
@Composable
private fun WeightRow(weight: String, last: Double?, ok: Boolean, onChange: (String) -> Unit) =
    Row(
        Modifier.fillMaxWidth().tile(radius = 20.dp).padding(horizontal = 12.dp, vertical = 14.dp),
        Arrangement.spacedBy(8.dp),
        Alignment.CenterVertically,
    ) {
        val back = MaterialTheme.colorScheme.surface
        val label = tr("Салмақ, кг", "Вес, кг", "Weight, kg")
        SoftButton("−0.1", Modifier.width(62.dp), back = back) {
            onChange(stepWeight(weight, last, -0.1))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            WeightField(weight, last?.let { trimKg(it) } ?: "65", label, onChange)
            Text(
                if (ok) label else "25–300 " + tr("кг", "кг", "kg"),
                color =
                    if (ok) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        SoftButton("+0.1", Modifier.width(62.dp), back = back) {
            onChange(stepWeight(weight, last, 0.1))
        }
    }

@Composable
private fun WeightField(value: String, hint: String, label: String, onChange: (String) -> Unit) {
    val style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
    BasicTextField(
        value,
        { onChange(it.take(6)) },
        Modifier.fillMaxWidth().semantics { contentDescription = label },
        singleLine = true,
        textStyle = style.copy(MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.Center) {
                if (value.isEmpty())
                    Text(
                        hint,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        style = style,
                    )
                inner()
            }
        },
    )
}

/** Төрт өлшем екі қатарда. Сұр түспен соңғы жазылған мән тұрады. */
@Composable
private fun SizeFields(g: Gym, sizes: List<String>, onChange: (List<String>) -> Unit) {
    val names = BodyMeasurement(date = 0, weightKg = null, waistCm = null).sizes.map { it.first }
    names.indices.chunked(2).forEach { line ->
        Row(Modifier.padding(top = 4.dp), Arrangement.spacedBy(10.dp)) {
            line.forEach { i ->
                val old = g.body.firstNotNullOfOrNull { it.sizes[i].second }
                OutlinedTextField(
                    sizes[i],
                    { text ->
                        onChange(sizes.mapIndexed { n, s -> if (n == i) text.take(6) else s })
                    },
                    Modifier.weight(1f),
                    label = { Text(names[i]) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    isError = sizes[i].isNotBlank() && parseSize(sizes[i]) == null,
                    placeholder = { if (old != null) Text(trimKg(old)) },
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = if (i < names.lastIndex) ImeAction.Next else ImeAction.Done,
                        ),
                )
            }
        }
    }
}
