package kz.team.gymplanner.profile

import android.content.*
import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.content.FileProvider
import java.io.File
import java.time.*
import kotlinx.coroutines.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Картаның өлшемі: 3 есе тығыздықпен 1080 × 1350 сурет шығады, ол кез келген желіге сыяды */
private val CARD = DpSize(360.dp, 450.dp)

private const val DENSITY = 3f

/** Нәтижемен бөлісу: күннің, аптаның, айдың не жылдың картасы сурет болып жіберіледі */
@Composable
fun ShareSheet(g: Gym, go: Guide, first: Span, from: LocalDate, today: LocalDate) =
    FloatSheet(
        tr("Нәтижемен бөлісу", "Поделиться результатом", "Share the result"),
        null,
        go::hide,
    ) {
        var span by rememberSaveable { mutableStateOf(first) }
        var start by rememberSaveable { mutableStateOf(from) }
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val layer = rememberGraphicsLayer()
        var busy by remember { mutableStateOf(false) }
        Segments(spans, span) {
            span = it
            start = g.latest(it, today)
        }
        val back = g.turn(span, start, -1, today)
        val next = g.turn(span, start, 1, today)
        Turner(
            span.title(start),
            back?.let { { start = it } },
            next?.let { { start = it } },
            Modifier.padding(vertical = 10.dp),
        )
        Box(
            Modifier.weight(1f, fill = false)
                .clip(RoundedCornerShape(20.dp))
                .layout { child, space ->
                    // карта толық өлшемінде салынып, экранда сыйғанша кішірейтіліп көрінеді
                    val w = (CARD.width.value * DENSITY).toInt()
                    val h = (CARD.height.value * DENSITY).toInt()
                    val k =
                        minOf(
                            space.maxWidth.toFloat() / w,
                            if (space.hasBoundedHeight) space.maxHeight.toFloat() / h else 1f,
                        )
                    val card = child.measure(Constraints.fixed(w, h))
                    layout(space.maxWidth, (h * k).toInt()) {
                        card.placeWithLayer(((space.maxWidth - w * k) / 2).toInt(), 0) {
                            scaleX = k
                            scaleY = k
                            transformOrigin = TransformOrigin(0f, 0f)
                        }
                    }
                }
                .clearAndSetSemantics {}
        ) {
            CompositionLocalProvider(LocalDensity provides Density(DENSITY, 1f)) {
                ResultCard(
                    g,
                    span,
                    start,
                    today,
                    Modifier.drawWithContent {
                        layer.record { this@drawWithContent.drawContent() }
                        drawLayer(layer)
                    },
                )
            }
        }
        BrandButton(
            tr("Бөлісу", "Поделиться", "Share"),
            Modifier.padding(top = 14.dp),
            !busy,
            R.drawable.ic_share,
        ) {
            busy = true
            scope.launch {
                val sent = runCatching {
                    sendPicture(
                        context,
                        layer.toImageBitmap().asAndroidBitmap(),
                        "gymix-${span.name.lowercase()}-$start.png",
                    )
                }
                    .isSuccess
                busy = false
                if (!sent) {
                    go.hide()
                    go.say(
                        tr(
                            "Сурет дайындалмады, қайталап көріңіз",
                            "Не удалось создать картинку, повторите",
                            "Couldn't make the picture, try again",
                        )
                    )
                }
            }
        }
    }

/** Суретті уақытша папкаға жазып, телефонның «Бөлісу» терезесін ашады */
private suspend fun sendPicture(context: Context, picture: Bitmap, name: String) {
    val uri =
        withContext(Dispatchers.IO) {
            val folder = File(context.cacheDir, "share").apply { mkdirs() }
            folder.listFiles()?.forEach { it.delete() } // бұрынғы суреттер керек емес
            val file = File(folder, name)
            file.outputStream().use {
                picture
                    .copy(Bitmap.Config.ARGB_8888, false)
                    .compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            FileProvider.getUriForFile(context, context.packageName + ".files", file)
        }
    val send =
        Intent(Intent.ACTION_SEND)
            .setType("image/png")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri("GYMIX", uri)
    context.startActivity(Intent.createChooser(send, null))
}

/** Бөлісетін карта: төрт сан, дене картасы және график не жаттығулар */
@Composable
private fun ResultCard(g: Gym, span: Span, start: LocalDate, today: LocalDate, modifier: Modifier) {
    val end = span.plus(start, 1)
    val sum = remember(g, span, start) { g.sum(start, end) }
    val sets = remember(g, span, start) { g.setsIn(start, end) }
    Column(
        modifier
            .size(CARD)
            .background(
                Brush.linearGradient(
                    if (dark) listOf(Color(0xFF3A1A27), Color(0xFF171C30), Color(0xFF12274B))
                    else listOf(Color(0xFFFFE3E6), Color(0xFFF6F5FD), Color(0xFFD9E7FF))
                )
            )
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Wordmark(Modifier.height(17.dp))
            Spacer(Modifier.weight(1f))
            Text(
                span.title(start),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Text(
            when (span) {
                Span.DAY -> tr("Күн қорытындысы", "Итоги дня", "My day")
                Span.WEEK -> tr("Апта қорытындысы", "Итоги недели", "My week")
                Span.MONTH -> tr("Ай қорытындысы", "Итоги месяца", "My month")
                Span.YEAR -> tr("Жыл қорытындысы", "Итоги года", "My year")
            },
            Modifier.padding(top = 14.dp),
            fontSize = 27.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            g.user.name,
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            Modifier.weight(1f).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), Arrangement.spacedBy(9.dp)) {
                @Composable
                fun number(m: Metric, label: String) = Column {
                    FitText(
                        if (m == Metric.DONE || m == Metric.SETS) "${sum.value(m).toInt()}"
                        else m.text(sum.value(m)),
                        style = MaterialTheme.typography.titleLarge.copy(lineHeight = 25.sp),
                        weight = FontWeight.ExtraBold,
                        lines = 1,
                    )
                    Text(
                        label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                number(Metric.DONE, workouts(sum.done).substringAfter(' '))
                number(Metric.KG, tr("көтерілген салмақ", "поднятый вес", "lifted"))
                number(Metric.TIME, tr("уақыт", "время", "time"))
                number(Metric.SETS, setsText(sum.sets).substringAfter(' '))
            }
            val count =
                sets
                    .flatMap { g.links[it.exerciseId].orEmpty().distinct() }
                    .groupingBy { it }
                    .eachCount()
            val most = count.values.maxOrNull() ?: 1
            BodyPair(
                count.keys.toList(),
                Modifier.width(178.dp).fillMaxHeight(),
                if (108 in count) null else count.mapValues { 0.25f + 0.75f * it.value / most },
            )
        }
        if (span == Span.DAY)
            sets
                .groupBy { it.exerciseId }
                .entries
                .take(4)
                .forEach { (id, own) ->
                    Row(Modifier.padding(top = 4.dp)) {
                        Text(
                            g.name(id),
                            Modifier.weight(1f).padding(end = 10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            records(own).firstOrNull()?.let { setText(it) }.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            softWrap = false,
                        )
                    }
                }
        else {
            val bars = span.bars(start)
            val values =
                remember(g, span, start) {
                    bars.map {
                        g.sum(it, if (span == Span.YEAR) it.plusMonths(1) else it.plusDays(1))
                    }
                }
            // салмақсыз жаттығатын адамда көлем нөл болады, сонда сеттері көрсетіледі
            val metric = if (sum.kg > 0) Metric.KG else Metric.SETS
            val top = values.maxOf { it.value(metric) }.coerceAtLeast(1.0)
            Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.Bottom) {
                values.forEach { v ->
                    val part = (v.value(metric) / top).toFloat()
                    Box(
                        Modifier.weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = if (span == Span.MONTH) 1.dp else 5.dp),
                        Alignment.BottomCenter,
                    ) {
                        Box(
                            Modifier.fillMaxWidth()
                                .fillMaxHeight(part.coerceAtLeast(0.05f))
                                .background(
                                    if (part > 0) SolidColor(ChartBlue)
                                    else
                                        SolidColor(
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                alpha = 0.25f
                                            )
                                        ),
                                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
                                )
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                bars.forEachIndexed { i, d ->
                    Text(
                        when (span) {
                            Span.YEAR -> monthName(YearMonth.from(d)).take(1)
                            Span.MONTH -> if (i % 7 == 0) "${i + 1}" else ""
                            else -> dayNames()[i]
                        },
                        Modifier.weight(1f).wrapContentWidth(unbounded = true),
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        11.sp,
                        fontWeight = FontWeight.Medium,
                        softWrap = false,
                    )
                }
            }
        }
    }
}
