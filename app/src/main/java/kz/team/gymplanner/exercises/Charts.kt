package kz.team.gymplanner.exercises

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.*
import kz.team.gymplanner.core.*

/** Осьтің ең үлкен саны: жартысы да дөңгелек болатындай */
fun axisTop(max: Double): Double {
    if (max <= 2) return 2.0
    val ten = 10.0.pow(floor(log10(max)))
    return (if (ten < 10) listOf(2.0, 4.0, 6.0, 8.0, 10.0)
        else listOf(1.0, 1.2, 1.6, 2.0, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0))
        .first { it * ten >= max * 0.9999 } * ten
}

/**
 * Сызықты графиктің төменгі және жоғарғы саны: ортасы да дөңгелек. Мәндері бірдей болса, сызық
 * ортада тұрады.
 */
fun axisRange(min: Double, max: Double): Pair<Double, Double> {
    if (max - min < 1e-9)
        return maxOf(axisTop(abs(max) / 10), 1.0).let { (min - it).coerceAtLeast(0.0) to max + it }
    var ten = 10.0.pow(floor(log10((max - min) / 2)))
    while (true) {
        for (k in listOf(1.0, 2.0, 5.0)) {
            val step = k * ten
            val low = floor(min / step) * step
            if (low + 2 * step >= max) return low to low + 2 * step
        }
        ten *= 10
    }
}

private fun axisText(v: Double) =
    if (v >= 10_000) trimKg((v / 100).roundToInt() / 10.0) + tr("\u00A0мың", "\u00A0тыс", "k")
    else trimKg((v * 10).roundToInt() / 10.0)

private fun DrawScope.gridLine(color: Color, y: Float) =
    drawLine(
        color,
        Offset(0f, y),
        Offset(size.width, y),
        1.dp.toPx(),
        pathEffect =
            if (y == size.height) null
            else PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
    )

@Composable
private fun AxisText(text: String) =
    Text(
        text,
        Modifier.height(16.dp),
        MaterialTheme.colorScheme.onSurfaceVariant,
        11.sp,
        softWrap = false,
        lineHeight = 16.sp,
    )

/**
 * Бағанды график. labels - астындағы жазулар, now - қою жазылатыны (бүгін не осы ай), chosen -
 * басылған баған. Ең биігінің не басылғанының мәні үстінде тұрады. about - экран оқығышқа арналған
 * толық сипаттама.
 */
@Composable
fun BarChart(
    values: List<Double>,
    labels: List<String>,
    chosen: Int?,
    now: Int?,
    about: (Int) -> String,
    modifier: Modifier = Modifier,
    unit: String = "",
    show: (Double) -> String = ::axisText,
    onPick: (Int?) -> Unit,
) {
    val top = axisTop(values.maxOrNull() ?: 0.0)
    val grid = MaterialTheme.colorScheme.outlineVariant
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    val high =
        chosen
            ?: values.indices
                .maxByOrNull { values[it] }
                ?.takeIf { values[it] > 0 && values.size <= 13 }
    var grown by rememberSaveable {
        mutableStateOf(false)
    } // бірінші рет шыққанда бағандар төменнен өседі
    LaunchedEffect(Unit) { grown = true }
    Row(modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(top = 16.dp).height(160.dp).widthIn(min = 22.dp),
            Arrangement.SpaceBetween,
            Alignment.End,
        ) {
            listOf(top, top / 2, 0.0).forEachIndexed { i, v ->
                AxisText(axisText(v) + if (i == 0) unit else "")
            }
        }
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Box(Modifier.fillMaxWidth().height(176.dp)) {
                Spacer(
                    Modifier.fillMaxSize().padding(top = 24.dp, bottom = 8.dp).drawBehind {
                        (0..2).forEach { gridLine(grid, size.height * it / 2) }
                    }
                )
                Row(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
                    values.forEachIndexed { i, v ->
                        val part by
                            animateFloatAsState(
                                if (grown) (v / top).toFloat() else 0f,
                                tween(500),
                                label = "bar",
                            )
                        Box(
                            Modifier.weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    remember { MutableInteractionSource() },
                                    null,
                                    role = Role.Button,
                                ) {
                                    onPick(if (chosen == i) null else i)
                                }
                                .semantics {
                                    contentDescription = about(i)
                                    selected = chosen == i
                                },
                            Alignment.BottomCenter,
                        ) {
                            if (v > 0)
                                Box(
                                    Modifier.padding(horizontal = 1.dp)
                                        .widthIn(max = 24.dp)
                                        .fillMaxWidth(if (values.size > 13) 1f else 0.62f)
                                        .height(144.dp * part.coerceAtLeast(0.02f))
                                        .background(
                                            ChartBlue.copy(
                                                alpha =
                                                    if (chosen == null || chosen == i) 1f else 0.35f
                                            ),
                                            RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp),
                                        )
                                )
                        }
                    }
                }
                if (high != null && values[high] > 0)
                    key(high) {
                        val part by
                            animateFloatAsState(
                                if (grown) (values[high] / top).toFloat() else 0f,
                                tween(500),
                                label = "value",
                            )
                        // шеткі бағанның саны графиктен шығып кетпейді
                        Text(
                            show(values[high]),
                            Modifier.align(Alignment.BottomStart)
                                .padding(bottom = 8.dp + 144.dp * part)
                                .clearAndSetSemantics {}
                                .layout { text, space ->
                                    val t = text.measure(Constraints())
                                    layout(space.maxWidth, t.height) {
                                        t.place(
                                            (space.maxWidth * (high + 0.5f) / values.size -
                                                    t.width / 2f)
                                                .toInt()
                                                .coerceIn(0, maxOf(space.maxWidth - t.width, 0)),
                                            0,
                                        )
                                    }
                                },
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Bold,
                            softWrap = false,
                        )
                    }
            }
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
                labels.forEachIndexed { i, t ->
                    Text(
                        t,
                        Modifier.weight(1f).wrapContentWidth(unbounded = true),
                        if (i == now) MaterialTheme.colorScheme.onSurface else soft,
                        11.sp,
                        fontWeight = if (i == now) FontWeight.Bold else FontWeight.Medium,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

/** Сызықты график. points - күн нөмірі мен мәні. Басқан жерге ең жақын нүкте таңдалады. */
@Composable
fun LineChart(
    points: List<Pair<Long, Double>>,
    ends: Pair<String, String>,
    chosen: Int?,
    about: String,
    modifier: Modifier = Modifier,
    onPick: (Int) -> Unit,
) {
    val (low, high) = axisRange(points.minOf { it.second }, points.maxOf { it.second })
    val line = ChartBlue
    val grid = MaterialTheme.colorScheme.outlineVariant
    val back = MaterialTheme.colorScheme.surface
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    val first = points.first().first
    val length = (points.last().first - first).coerceAtLeast(1)
    fun x(i: Int, width: Float) =
        if (points.size == 1) width / 2 else width * (points[i].first - first) / length
    Row(modifier.fillMaxWidth()) {
        Column(
            Modifier.height(160.dp).widthIn(min = 22.dp),
            Arrangement.SpaceBetween,
            Alignment.End,
        ) {
            listOf(high, (high + low) / 2, low).forEach { AxisText(axisText(it)) }
        }
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Canvas(
                Modifier.fillMaxWidth()
                    .height(160.dp)
                    .padding(end = 8.dp, top = 8.dp, bottom = 8.dp)
                    .semantics { contentDescription = about }
                    .pointerInput(points) {
                        detectTapGestures { at ->
                            onPick(points.indices.minBy { abs(x(it, size.width.toFloat()) - at.x) })
                        }
                    }
            ) {
                (0..2).forEach { gridLine(grid, size.height * it / 2) }
                fun at(i: Int) =
                    Offset(
                        x(i, size.width),
                        (size.height * (high - points[i].second) / (high - low)).toFloat(),
                    )
                val path =
                    Path().apply {
                        points.indices.forEach { i ->
                            at(i).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) }
                        }
                    }
                if (points.size > 1) {
                    drawPath(
                        Path().apply {
                            addPath(path)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        },
                        Brush.verticalGradient(
                            listOf(line.copy(alpha = 0.26f), line.copy(alpha = 0.02f))
                        ),
                    )
                    drawPath(
                        path,
                        line,
                        style =
                            Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
                val dot = at(chosen ?: points.lastIndex)
                if (chosen != null)
                    drawLine(
                        soft.copy(alpha = 0.5f),
                        Offset(dot.x, 0f),
                        Offset(dot.x, size.height),
                        1.dp.toPx(),
                    )
                if (points.size <= 14)
                    points.indices.forEach {
                        drawCircle(back, 4.5.dp.toPx(), at(it))
                        drawCircle(line, 3.dp.toPx(), at(it))
                    }
                drawCircle(back, 8.dp.toPx(), dot)
                drawCircle(line, 5.5.dp.toPx(), dot)
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                listOf(ends.first, ends.second).distinct().forEach {
                    Text(it, color = soft, fontSize = 11.sp)
                }
            }
        }
    }
}

/**
 * Радар: әр бұрышы бір бұлшықет тобы. now мен old - 0..1, old берілсе, сұр сызықпен қатар шығады.
 */
@Composable
fun RadarChart(
    labels: List<String>,
    now: List<Float>,
    old: List<Float>?,
    about: String,
    modifier: Modifier = Modifier,
) {
    val grid = MaterialTheme.colorScheme.outlineVariant
    val back = MaterialTheme.colorScheme.surface
    val ring = MaterialTheme.colorScheme.surfaceVariant
    val blue = ChartBlue
    val grey = ChartGrey
    val measurer = rememberTextMeasurer()
    val style =
        MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    var ready by rememberSaveable { mutableStateOf(false) }
    val grow by
        animateFloatAsState(
            if (ready) 1f else 0f,
            tween(700, easing = FastOutSlowInEasing),
            label = "radar",
        )
    LaunchedEffect(Unit) { ready = true }
    Canvas(modifier.semantics { contentDescription = about }) {
        val texts = labels.map { measurer.measure(it, style, softWrap = false) }
        val gap = 9.dp.toPx()
        val r =
            minOf(
                size.width / 2 - texts.maxOf { it.size.width } - gap,
                size.height / 2 - texts[0].size.height - gap,
            )
        fun point(i: Int, part: Float): Offset {
            val a = 2 * PI * i / labels.size - PI / 2
            return center + Offset(cos(a).toFloat(), sin(a).toFloat()) * (r * part)
        }
        fun shape(parts: List<Float>) =
            Path().apply {
                parts.forEachIndexed { i, p ->
                    point(i, p).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) }
                }
                close()
            }
        for (n in 4 downTo 1) shape(labels.map { n / 4f }).let {
            drawPath(it, if (n % 2 == 0) ring.copy(alpha = 0.7f) else back)
            drawPath(it, grid, style = Stroke(1.dp.toPx()))
        }
        labels.indices.forEach { drawLine(grid, center, point(it, 1f), 1.dp.toPx()) }
        if (old != null)
            drawPath(
                shape(old.map { it * grow }),
                grey,
                style =
                    Stroke(
                        2.dp.toPx(),
                        join = StrokeJoin.Round,
                        pathEffect =
                            PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    ),
            )
        shape(now.map { it * grow }).let {
            drawPath(it, blue.copy(alpha = 0.24f))
            drawPath(it, blue, style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))
        }
        now.forEachIndexed { i, p ->
            point(i, p * grow).let {
                drawCircle(back, 5.5.dp.toPx(), it)
                drawCircle(blue, 4.dp.toPx(), it)
            }
        }
        texts.forEachIndexed { i, t ->
            val at = point(i, 1f)
            val a = 2 * PI * i / labels.size - PI / 2
            val side = cos(a)
            val x =
                if (abs(side) < 0.1) at.x - t.size.width / 2f
                else if (side > 0) at.x + gap else at.x - gap - t.size.width
            val y =
                if (abs(side) < 0.1)
                    (if (sin(a) < 0) at.y - gap / 2 - t.size.height else at.y + gap / 2)
                else at.y - t.size.height / 2f
            drawText(t, topLeft = Offset(x, y))
        }
    }
}

/** Графиктің түсіндірмесі: сызықтың түсі мен атауы */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Legend(items: List<Pair<Color, String>>, modifier: Modifier = Modifier) =
    FlowRow(modifier.fillMaxWidth(), Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally)) {
        items.forEach { (color, text) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(16.dp, 4.dp).background(color, CircleShape))
                Soft(text, Modifier.padding(start = 7.dp), MaterialTheme.typography.bodySmall)
            }
        }
    }

/**
 * Өзгеріс белгісі: +12% жасыл, кемісе сұр. Аз жаттығу қате емес, сондықтан қызыл түс қолданылмайды.
 */
@Composable
fun Change(now: Double, old: Double) {
    if (old <= 0) return
    val percent = ((now - old) / old * 100).roundToInt()
    val color = if (percent > 0) Green else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.background(color.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            (if (percent > 0) "↑ " else if (percent < 0) "↓ " else "") + "${abs(percent)}%",
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            softWrap = false,
        )
    }
}
