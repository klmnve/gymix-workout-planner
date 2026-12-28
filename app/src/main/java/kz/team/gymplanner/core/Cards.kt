package kz.team.gymplanner.core

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import java.io.File
import kz.team.gymplanner.R

/** Картаның фоны мен жиегі */
@Composable
fun Modifier.card(radius: Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    val soft = Color(0xFF8792AD).copy(alpha = 0.45f)
    return then(
            if (dark) Modifier
            else Modifier.shadow(5.dp, shape, ambientColor = soft, spotColor = soft)
        )
        .clip(shape)
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
}

/**
 * Айналасына тарайтын жұмсақ жарық. Телефонның өз көлеңкесі ескі Android-та сұр шығады, сондықтан
 * қолдан салынады.
 */
fun Modifier.glow(radius: Dp, spread: Dp = 9.dp, brush: Brush = GlowGradient) = drawBehind {
    for (i in 8 downTo 1) {
        val s = spread.toPx() * i / 8 // сыртқы қабаттары әлсіздеу, сонда шеті байқалмайды
        drawRoundRect(
            brush,
            Offset(-s, -s),
            Size(size.width + 2 * s, size.height + 2 * s),
            CornerRadius(radius.toPx() + s),
            alpha = (9 - i) * if (dark) 0.012f else 0.008f,
        )
    }
}

/**
 * Карта ішіндегі тақта. glow - таңдалған не бүгінгі: қызылдан көкке өтетін жиегі жарқырап тұрады
 */
@Composable
fun Modifier.tile(glow: Boolean = false, radius: Dp = 14.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return if (glow)
        glow(radius)
            .clip(shape)
            .background(if (dark) Color(0xFF2B2C3B) else Color.White)
            .border(2.dp, GlowGradient, shape)
    else
        clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = if (dark) 0.8f else 0.45f),
                shape,
            )
}

@Composable
fun HomeCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth().card().then(modifier).padding(16.dp), content = content)

@Composable
fun CardTitle(icon: Int, text: String, color: Color = Accent) =
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, color, 38.dp)
        Text(
            text,
            Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }

/** Картаның қалың тақырыбы, оң жағында батырма тұруы мүмкін */
@Composable
fun CardHead(text: String, end: @Composable () -> Unit = {}) =
    Ends(end) {
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }

/** Түсті тақтадағы иконка */
@Composable
fun IconTile(icon: Int, color: Color, size: Dp = 44.dp) =
    Box(
        Modifier.size(size).background(color.copy(alpha = 0.14f), RoundedCornerShape(size * 0.3f)),
        Alignment.Center,
    ) {
        Icon(painterResource(icon), null, Modifier.size(size * 0.56f), color)
    }

/** Ашық фонда түсті жазу сәл қоюырақ болады, сонда анық оқылады */
val Color.ink
    get() = if (dark) this else lerp(this, Color.Black, 0.18f)

/** Түсті жазуы бар шағын белгі */
@Composable
fun Tag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    back: Color = color.copy(alpha = 0.14f),
) =
    Row(
        modifier
            .background(back, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null)
            Icon(painterResource(icon), null, Modifier.padding(end = 4.dp).size(14.dp), color.ink)
        FitText(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = color.ink,
            weight = FontWeight.Bold,
            lines = 1,
        )
    }

/** Мақсат: басты бетте бір жол */
@Composable
fun GoalChip(goal: String) =
    Row(
        Modifier.tile(radius = 12.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_target),
            null,
            Modifier.size(18.dp),
            MaterialTheme.colorScheme.secondary,
        )
        Text(
            buildAnnotatedString {
                append(tr("Мақсат", "Цель", "Goal") + ": ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(goalName(goal)) }
            },
            Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }

@Composable
fun Chevron(modifier: Modifier = Modifier) =
    Icon(
        painterResource(R.drawable.ic_chevron_down),
        null,
        modifier.size(20.dp).rotate(-90f),
        MaterialTheme.colorScheme.onSurfaceVariant,
    )

/** Иконкасы, саны және атауы бар шағын тақта */
@Composable
fun NumberTile(
    icon: Int,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    end: @Composable () -> Unit = {},
) =
    Column(modifier.card(16.dp).padding(horizontal = 12.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(icon),
                null,
                Modifier.size(20.dp),
                MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.weight(1f))
            end()
        }
        FitText(
            value,
            Modifier.padding(top = 6.dp),
            MaterialTheme.typography.titleMedium,
            weight = FontWeight.Bold,
            lines = if (narrow()) 2 else 1,
        )
        FitText(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

/** Орындалу жолағы, part - 0..1 */
@Composable
fun Bar(part: Float, modifier: Modifier = Modifier) =
    Box(
        modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(CircleShape)
            .background(if (dark) Color(0xFF2F3749) else Color(0xFFE6EAF2))
    ) {
        if (part > 0)
            Box(
                Modifier.fillMaxWidth(part.coerceIn(0.04f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(Accent, Sky)))
            )
    }

/** Қосымшаның көлемді суреті: res/drawable-nodpi/art_*.webp */
@Composable
fun Art(id: Int, size: Dp, modifier: Modifier = Modifier) =
    Image(painterResource(id), null, modifier.size(size))

/** Бос тұрған жердің суреті, түсініктемесі және қаласаңыз батырмасы */
@Composable
fun Empty(art: Int, title: String, about: String? = null, button: @Composable () -> Unit = {}) =
    Column(
        Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Art(art, 112.dp)
        Text(
            title,
            Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        if (about != null)
            Text(
                about,
                Modifier.padding(top = 4.dp, bottom = 4.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        button()
    }

@Composable
fun Wordmark(modifier: Modifier = Modifier) =
    Image(painterResource(R.drawable.gymix_logo), "GYMIX", modifier)

@Composable
fun Title(text: String) =
    Text(
        text,
        Modifier.padding(vertical = 8.dp).semantics { heading() },
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
    )

@Composable
fun Soft(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    lines: Int = Int.MAX_VALUE,
) =
    Text(
        text,
        modifier,
        MaterialTheme.colorScheme.onSurfaceVariant,
        style = style,
        maxLines = lines,
        overflow = TextOverflow.Ellipsis,
    )

/** Бөлімнің сұр бас әріпті атауы, оң жағында батырма тұруы мүмкін */
@Composable
fun Section(text: String, end: @Composable () -> Unit = {}) =
    Ends(end, Modifier.padding(top = 18.dp, bottom = 6.dp)) {
        Box(Modifier.heightIn(min = 40.dp), Alignment.CenterStart) {
            Text(
                text.uppercase(),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleSmall,
                letterSpacing = 0.4.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

/** Сол жақта жазу, оң жақта батырма. Екеуі бір қатарға сыймаса, батырма астына түседі. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Ends(
    end: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    start: @Composable ColumnScope.() -> Unit,
) =
    FlowRow(modifier.fillMaxWidth(), Arrangement.SpaceBetween, Arrangement.spacedBy(4.dp)) {
        Column(Modifier.align(Alignment.CenterVertically).padding(end = 8.dp), content = start)
        Box(Modifier.align(Alignment.CenterVertically)) { end() }
    }

/** Экран тар не қаріп үлкен: жазу мен батырма бір қатарға сыймайды */
@Composable fun narrow() = LocalConfiguration.current.let { it.screenWidthDp / it.fontScale < 350 }

/** Көлденең телефон не планшет: қатар қоюға орын жетеді */
@Composable fun wide() = LocalConfiguration.current.screenWidthDp >= 600

/** Одан да тар: сеттер кестесі мен күнтізбе сыюы үшін жазу кішірейеді */
@Composable fun tight() = LocalConfiguration.current.let { it.screenWidthDp / it.fontScale < 320 }

/** Баптау мен тізім жолдарының ортақ картасы */
@Composable
fun Group(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier.fillMaxWidth().card(), content = content)

/**
 * Тізімнің бір жолы: иконкасы, атауы, оң жағында мәні. on берілсе, көрсеткінің орнында қосқыш
 * тұрады.
 */
@Composable
fun Line(
    icon: Int,
    text: String,
    value: String? = null,
    last: Boolean = false,
    on: Boolean? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) = Column {
    val press =
        if (on == null) Modifier.clickable(role = Role.Button, onClick = onClick)
        else Modifier.toggleable(on, role = Role.Switch) { onClick() }
    Row(
        Modifier.fillMaxWidth()
            .then(press)
            .heightIn(min = 58.dp)
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(icon, color, 36.dp)
        Ends(
            { if (value != null) Soft(value) },
            Modifier.weight(1f).padding(start = 12.dp, end = 6.dp),
        ) {
            Text(text, fontWeight = FontWeight.Medium)
        }
        if (on == null) Chevron() else Switch(on, null)
    }
    if (!last) HorizontalDivider(Modifier.padding(start = 60.dp, end = 12.dp))
}

/** Бөлек беттің жоғарғы жолағы */
@Composable
fun TopBar(title: String, onBack: () -> Unit, end: @Composable RowScope.() -> Unit = {}) =
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundButton(
            R.drawable.ic_back,
            tr("Артқа", "Назад", "Back"),
            color = MaterialTheme.colorScheme.onSurface,
            onClick = onBack,
        )
        FitText(
            title,
            Modifier.weight(1f).padding(horizontal = 14.dp).semantics { heading() },
            MaterialTheme.typography.titleLarge,
            weight = FontWeight.Bold,
            lines = 2,
        )
        end()
    }

/**
 * Сөз қатарға сыймай екіге бөлініп кетсе не қатары lines-тан асса, қаріп біртіндеп кішірейеді. Тар
 * экран мен үлкен қаріпке керек.
 */
@Composable
fun FitText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    weight: FontWeight? = null,
    align: TextAlign? = null,
    lines: Int = Int.MAX_VALUE,
) {
    var k by remember(text) { mutableFloatStateOf(1f) }
    Text(
        text,
        modifier,
        color,
        style.fontSize * k,
        fontWeight = weight,
        textAlign = align,
        lineHeight = style.lineHeight * k,
        overflow = TextOverflow.Ellipsis,
        maxLines = lines,
        style = style,
        onTextLayout = { r ->
            val torn =
                (0 until r.lineCount - 1).any { i ->
                    r.getLineEnd(i).let {
                        it in 1 until text.length && text[it - 1] !in " \u00A0-/" && text[it] != ' '
                    }
                }
            if (k > 0.7f && (torn || r.hasVisualOverflow)) k -= 0.05f
        },
    )
}

/** Жұмыс істеген бұлшықеттер. Жаттығудың атауымен бірдей болса, қайталанбайды. */
@Composable
fun PartsLine(title: String, muscles: List<Int>, modifier: Modifier = Modifier) =
    partsTitleOf(muscles).let { if (!it.equals(title, ignoreCase = true)) Soft(it, modifier) }

/** Профиль суреті. Суреті жоқ болса, логиннің бірінші әрпі. */
@Composable
fun Avatar(login: String, photo: String?, size: Dp, modifier: Modifier = Modifier) =
    Box(modifier.size(size).clip(CircleShape).background(BrandGradient), Alignment.Center) {
        Text(
            login.take(1).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
        )
        if (photo != null)
            AsyncImage(
                File(photo),
                tr("Профиль суреті", "Фото профиля", "Profile photo"),
                Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
    }
