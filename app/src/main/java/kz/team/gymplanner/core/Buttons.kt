package kz.team.gymplanner.core

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kz.team.gymplanner.R

/** Негізгі батырма: GYMIX жазуындағыдай қызылдан көкке өтеді. */
@Composable
fun BrandButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Int? = null,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val fill =
        if (enabled) Modifier.background(BrandGradient, shape)
        else Modifier.background(MaterialTheme.colorScheme.surfaceVariant, shape)
    Button(
        onClick,
        modifier.fillMaxWidth().heightIn(min = 54.dp).then(fill),
        enabled,
        shape,
        ButtonDefaults.buttonColors(
            Color.Transparent,
            Color.White,
            Color.Transparent,
            MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(if (narrow()) 10.dp else 20.dp, 8.dp),
    ) {
        if (icon != null)
            Icon(painterResource(icon), null, Modifier.padding(end = 8.dp).size(22.dp))
        FitText(
            text,
            Modifier.weight(1f, fill = false),
            MaterialTheme.typography.titleMedium,
            weight = FontWeight.Bold,
            align = TextAlign.Center,
        )
    }
}

/** Қосымша батырма: жұмсақ сұр фон */
@Composable
fun SoftButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    icon: Int? = null,
    back: Color = MaterialTheme.colorScheme.surfaceVariant,
    onClick: () -> Unit,
) =
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(back)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (narrow()) 6.dp else 14.dp, vertical = 10.dp),
        Arrangement.Center,
        Alignment.CenterVertically,
    ) {
        val tint = if (color == Color.Unspecified) MaterialTheme.colorScheme.onSurface else color
        if (icon != null)
            Icon(painterResource(icon), null, Modifier.padding(end = 8.dp).size(20.dp), tint)
        FitText(
            text,
            style =
                if (narrow()) MaterialTheme.typography.labelLarge
                else MaterialTheme.typography.bodyLarge,
            color = tint,
            weight = FontWeight.Medium,
            align = TextAlign.Center,
            lines = 2,
        )
    }

/**
 * Жиегі бар шағын батырма: «Тарих ›», «Желтоқсан 2026 ▾». turn - бағыттауыштың бұрылуы, null болса
 * бағыттауыш жоқ
 */
@Composable
fun Pill(
    text: String,
    icon: Int? = null,
    turn: Float? = -90f,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        Arrangement.Center,
        Alignment.CenterVertically,
    ) {
        if (icon != null)
            Icon(painterResource(icon), null, Modifier.padding(end = 7.dp).size(19.dp), soft)
        FitText(
            text,
            Modifier.weight(1f, fill = false),
            MaterialTheme.typography.labelLarge,
            soft,
            lines = 1,
        )
        if (turn != null)
            Icon(
                painterResource(R.drawable.ic_chevron_down),
                null,
                Modifier.padding(start = 3.dp).size(19.dp).rotate(turn),
                soft,
            )
    }
}

/** Түсті шағын батырма */
@Composable
fun SmallButton(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    icon: Int? = null,
    onClick: () -> Unit,
) =
    Row(
        Modifier.heightIn(min = 40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null)
            Icon(painterResource(icon), null, Modifier.padding(end = 6.dp).size(18.dp), color.ink)
        Text(
            text,
            color = color.ink,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }

/** Дөңгелек батырма: тек иконка */
@Composable
fun RoundButton(
    icon: Int,
    label: String,
    modifier: Modifier = Modifier,
    turn: Float = 0f,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit,
) =
    Box(
        modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(role = Role.Button, onClick = onClick),
        Alignment.Center,
    ) {
        Icon(painterResource(icon), label, Modifier.size(22.dp).rotate(turn), color)
    }

/** Бірнеше нұсқаның бірін таңдайтын жолақ */
@Composable
fun <T> Segments(
    options: List<Pair<T, String>>,
    chosen: T?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onPick: (T) -> Unit,
) =
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
            .height(IntrinsicSize.Min)
    ) {
        options.forEach { (value, text) ->
            val on = value == chosen
            val shape = RoundedCornerShape(12.dp)
            Box(
                Modifier.weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 42.dp)
                    .clip(shape)
                    .then(
                        if (on)
                            Modifier.background(MaterialTheme.colorScheme.surface)
                                .border(1.5.dp, GlowGradient, shape)
                        else Modifier
                    )
                    .selectable(on, enabled, Role.Tab) { onPick(value) }
                    .padding(horizontal = 3.dp, vertical = 8.dp),
                Alignment.Center,
            ) {
                FitText(
                    text,
                    style =
                        if (narrow()) MaterialTheme.typography.labelMedium
                        else MaterialTheme.typography.labelLarge,
                    color =
                        if (on) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    weight = if (on) FontWeight.Bold else FontWeight.Medium,
                    align = TextAlign.Center,
                )
            }
        }
    }

/** Аралықты ауыстыратын жол: ‹ 21 – 27 дек ›. null - ол жаққа жылжуға болмайды */
@Composable
fun Turner(
    text: String,
    onBack: (() -> Unit)?,
    onNext: (() -> Unit)?,
    modifier: Modifier = Modifier,
) =
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RoundButton(
            R.drawable.ic_chevron_down,
            tr("Алдыңғы", "Назад", "Previous"),
            Modifier.alpha(if (onBack == null) 0.35f else 1f),
            90f,
        ) {
            onBack?.invoke()
        }
        FitText(
            text,
            Modifier.weight(1f).padding(horizontal = 6.dp),
            MaterialTheme.typography.titleMedium,
            weight = FontWeight.Bold,
            align = TextAlign.Center,
            lines = 1,
        )
        RoundButton(
            R.drawable.ic_chevron_down,
            tr("Келесі", "Вперёд", "Next"),
            Modifier.alpha(if (onNext == null) 0.35f else 1f),
            -90f,
        ) {
            onNext?.invoke()
        }
    }

/** Аптаның жеті күні, бірнешеуін белгілеуге болады */
@Composable
fun DayToggles(days: Set<Int>, onChange: (Set<Int>) -> Unit) =
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(5.dp)) {
        dayNames().forEachIndexed { i, text ->
            val d = i + 1
            val on = d in days
            Column(
                Modifier.weight(1f)
                    .height(56.dp)
                    .tile(on, 12.dp)
                    .toggleable(on, role = Role.Checkbox) {
                        onChange(if (it) days + d else days - d)
                    }
                    .semantics { contentDescription = fullDay(d) },
                Arrangement.Center,
                Alignment.CenterHorizontally,
            ) {
                Text(
                    text,
                    Modifier.clearAndSetSemantics {},
                    softWrap = false,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color =
                        if (on) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (on)
                    Icon(
                        painterResource(R.drawable.ic_check),
                        null,
                        Modifier.padding(top = 2.dp).size(16.dp),
                        Green,
                    )
            }
        }
    }

@Composable
fun Option(
    title: String,
    hint: String?,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) =
    Row(
        Modifier.fillMaxWidth()
            .heightIn(min = 72.dp)
            .tile(selected, 18.dp)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .then(
                    if (selected) Modifier.background(GlowGradient)
                    else Modifier.background(MaterialTheme.colorScheme.surface)
                ),
            Alignment.Center,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides
                    if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                content = icon,
            )
        }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (hint != null) Soft(hint)
        }
        if (selected)
            Icon(painterResource(R.drawable.ic_check_circle), null, Modifier.size(24.dp), Green)
    }

/** Жаттығу уақыты: сауалнамада және басты беттегі еске салғышта */
@Composable
fun TimeOptions(time: Int?, onPick: (Int) -> Unit) {
    listOf(
            420 to tr("Таңертең", "Утром", "Morning"),
            750 to tr("Түсте", "Днём", "Midday"),
            1080 to tr("Кешке қарай", "Ближе к вечеру", "Late afternoon"),
            1200 to tr("Кешке", "Вечером", "Evening"),
        )
        .forEach { (m, t) ->
            Option(t, null, time == m, { onPick(m) }) {
                Text(
                    "%d:%02d".format(m / 60, m % 60),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    softWrap = false,
                )
            }
        }
    Option(
        tr("Әр уақытта", "По-разному", "It varies"),
        tr("Ескерту жіберілмейді", "Без напоминаний", "No reminders"),
        time == VARIES,
        { onPick(VARIES) },
    ) {
        Text("?", fontWeight = FontWeight.Bold)
    }
}

const val VARIES = -1
