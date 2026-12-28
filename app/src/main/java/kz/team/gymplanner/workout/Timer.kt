package kz.team.gymplanner.workout

import android.content.Context
import android.media.*
import android.os.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/**
 * Демалыс таймері мен секундомер. Уақыт сағатпен есептеледі, сондықтан экран ауысса да дұрыс
 * жүреді.
 */
class WorkoutTimer(private val context: Context, private val scope: CoroutineScope) {
    var end by mutableLongStateOf(0L)
        private set // 0 - таймер тұр

    var total by mutableIntStateOf(60)
        private set // жүріп тұрған таймердің толық ұзақтығы

    var chosen by mutableIntStateOf(60)
        private set // қолмен қойылатын ұзақтық

    private var job: Job? = null

    fun left(now: Long) = secondsLeft(end, now)

    fun start(seconds: Int) {
        total = seconds
        runUntil(System.currentTimeMillis() + seconds * 1000L)
    }

    fun stop() {
        job?.cancel()
        end = 0
    }

    fun shift(by: Int) {
        if (end == 0L) {
            chosen = (chosen + by).coerceIn(15, 3600)
            return
        }
        val left = left(System.currentTimeMillis()) + by
        if (left <= 0) stop()
        else {
            total = maxOf(total, left)
            runUntil(end + by * 1000L)
        }
    }

    private fun runUntil(time: Long) {
        job?.cancel()
        end = time
        job = scope.launch {
            delay((time - System.currentTimeMillis()).coerceAtLeast(0))
            end = 0
            signal()
        }
    }

    private fun signal() {
        if (!context.getSharedPreferences("app", 0).getBoolean("timerSignal", true)) return
        runCatching {
            context
                .getSystemService(Vibrator::class.java)
                .vibrate(VibrationEffect.createOneShot(600, VibrationEffect.DEFAULT_AMPLITUDE))
        }
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 500)
            scope.launch {
                delay(800)
                tone.release()
            }
        }
    }

    // секундомер
    private var before by mutableLongStateOf(0L)
    private var since by mutableLongStateOf(0L)
    val running
        get() = since != 0L

    fun elapsed(now: Long) = before + if (running) (now - since).coerceAtLeast(0) else 0

    fun startWatch() {
        if (!running) since = System.currentTimeMillis()
    }

    fun stopWatch() {
        before = elapsed(System.currentTimeMillis())
        since = 0
    }

    fun resetWatch() {
        before = 0
        since = 0
    }
}

@Composable
fun TimerSheet(timer: WorkoutTimer, onClose: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    FloatSheet(
        if (tab == 0) tr("Таймер", "Таймер", "Timer")
        else tr("Секундомер", "Секундомер", "Stopwatch"),
        null,
        onClose,
        R.drawable.art_stopwatch,
    ) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Segments(
                listOf(
                    0 to tr("Таймер", "Таймер", "Timer"),
                    1 to tr("Секундомер", "Секундомер", "Stopwatch"),
                ),
                tab,
            ) {
                tab = it
            }
            if (tab == 0) Countdown(timer) else Stopwatch(timer)
        }
    }
}

@Composable
private fun Countdown(timer: WorkoutTimer) {
    val now = rememberNow(250)
    val on = timer.end != 0L
    val left = if (on) timer.left(now) else timer.chosen
    Dial(if (on) left.toFloat() / timer.total else 1f, clock(left.toLong()))
    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), Arrangement.spacedBy(12.dp)) {
        SoftButton(tr("−15 с", "−15 сек", "−15 s"), Modifier.weight(1f)) { timer.shift(-15) }
        SoftButton(tr("+15 с", "+15 сек", "+15 s"), Modifier.weight(1f)) { timer.shift(15) }
    }
    if (on) SoftButton(tr("Тоқтату", "Стоп", "Stop"), Modifier.fillMaxWidth()) { timer.stop() }
    else
        BrandButton(tr("Бастау", "Начать", "Start"), icon = R.drawable.ic_play) {
            timer.start(timer.chosen)
        }
}

@Composable
private fun Stopwatch(timer: WorkoutTimer) {
    val now = rememberNow(50)
    val ms = timer.elapsed(if (timer.running) maxOf(now, System.currentTimeMillis()) else now)
    Dial(
        if (ms == 0L) 1f else (ms % 60_000) / 60_000f,
        clock(ms / 1000),
        ".%02d".format(ms % 1000 / 10),
    )
    if (timer.running)
        SoftButton(tr("Тоқтату", "Стоп", "Stop"), Modifier.fillMaxWidth()) { timer.stopWatch() }
    else if (ms == 0L)
        BrandButton(tr("Бастау", "Начать", "Start"), icon = R.drawable.ic_play) {
            timer.startWatch()
        }
    else
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftButton(
                tr("Нөлдеу", "Сбросить", "Reset"),
                Modifier.weight(1f).heightIn(min = 54.dp),
            ) {
                timer.resetWatch()
            }
            BrandButton(tr("Бастау", "Начать", "Start"), Modifier.weight(1f)) { timer.startWatch() }
        }
}

@Composable
private fun Dial(part: Float, text: String, small: String = "") {
    val track = MaterialTheme.colorScheme.outlineVariant
    Box(
        Modifier.padding(vertical = 24.dp).size(230.dp).drawBehind {
            val w = 10.dp.toPx()
            val area = androidx.compose.ui.geometry.Size(size.width - w, size.height - w)
            val at = androidx.compose.ui.geometry.Offset(w / 2, w / 2)
            drawArc(track, 0f, 360f, false, at, area, style = Stroke(w))
            drawArc(
                Brush.linearGradient(listOf(Accent, Sky)),
                -90f,
                360f * part.coerceIn(0f, 1f),
                false,
                at,
                area,
                style = Stroke(w, cap = StrokeCap.Round),
            )
        },
        Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                softWrap = false,
                style = LocalTextStyle.current.copy(fontFeatureSettings = EVEN_DIGITS),
            )
            if (small.isNotEmpty())
                Text(
                    small,
                    Modifier.padding(bottom = 7.dp),
                    fontSize = 22.sp,
                    softWrap = false,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = LocalTextStyle.current.copy(fontFeatureSettings = EVEN_DIGITS),
                )
        }
    }
}

/** Демалыс ұзақтығы: 5 секундтық қадаммен айналатын тізім */
@Composable
fun RestSheet(exercise: String, seconds: Int, onPick: (Int) -> Unit, onClose: () -> Unit) {
    val values = remember { (0..600 step 5).toList() }
    val state = rememberLazyListState((seconds / 5).coerceIn(values.indices))
    val scope = rememberCoroutineScope()
    val row = 48.dp
    val half = with(androidx.compose.ui.platform.LocalDensity.current) { row.toPx() / 2 }
    val center by remember {
        derivedStateOf {
            (state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset > half) 1 else 0)
                .coerceIn(values.indices)
        }
    }
    FloatSheet(
        tr("Демалыс таймері", "Таймер отдыха", "Rest timer"),
        exercise,
        onClose,
        R.drawable.art_stopwatch,
    ) {
        Box(Modifier.fillMaxWidth().height(row * 5), Alignment.Center) {
            Box(Modifier.fillMaxWidth().height(row).tile(true, 14.dp))
            LazyColumn(
                Modifier.fillMaxSize(),
                state,
                PaddingValues(vertical = row * 2),
                flingBehavior = rememberSnapFlingBehavior(state),
            ) {
                items(values.size) { i ->
                    val far = kotlin.math.abs(i - center)
                    Box(
                        Modifier.fillMaxWidth().height(row).clickable {
                            scope.launch { state.animateScrollToItem(i) }
                        },
                        Alignment.Center,
                    ) {
                        Text(
                            restText(values[i]),
                            Modifier.alpha(if (far == 0) 1f else if (far == 1) 0.6f else 0.3f),
                            fontSize = if (far == 0) 20.sp else 17.sp,
                            fontWeight = if (far == 0) FontWeight.Bold else null,
                        )
                    }
                }
            }
        }
        BrandButton(
            tr("Дайын", "Готово", "Done"),
            Modifier.padding(top = 16.dp),
            icon = R.drawable.ic_check,
        ) {
            onPick(values[center])
            onClose()
        }
    }
}

fun restText(s: Int) = if (s == 0) tr("Өшірулі", "Выключен", "Off") else spell(s.toLong())
