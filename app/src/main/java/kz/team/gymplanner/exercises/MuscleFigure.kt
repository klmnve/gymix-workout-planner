package kz.team.gymplanner.exercises

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import kz.team.gymplanner.core.*

/**
 * Дененің қай жағы (back) мен қай бөлігі көрінеді: from..to - бойының үлесі, wide - ортасынан қанша
 * ені алынады (аяқ көрсетілгенде қолдың басы жарты кесіліп тұрмауы үшін). muscles - сол жақта жақсы
 * көрінетін бұлшықеттер (Wger нөмірлері, 100-ден жоғарысы Catalog.kt ішінде).
 */
enum class BodyView(
    val back: Boolean,
    val from: Float,
    val to: Float,
    val wide: Float,
    val muscles: Set<Int>,
) {
    FRONT(false, 0f, 0.52f, 1f, setOf(1, 2, 3, 4, 6, 13, 14, 103, 104)),
    BACK(true, 0f, 0.52f, 1f, setOf(5, 9, 12, 101, 102)),
    LEGS_FRONT(false, 0.42f, 1f, 0.52f, setOf(7, 10, 105, 106)),
    LEGS_BACK(true, 0.42f, 1f, 0.52f, setOf(7, 8, 11, 15, 105)),
    WHOLE_FRONT(false, 0f, 1f, 1f, emptySet()),
    WHOLE_BACK(true, 0f, 1f, 1f, emptySet()),
}

/** Бүгінгі бұлшықеттердің көбі көрінетін жақ. Тең болса, алдыңғысы алынады. */
fun bodyViewFor(muscles: List<Int>): BodyView =
    BodyView.entries.maxBy { v -> muscles.count { it in v.muscles } }

/**
 * Дененің бір бөлшегі: key - "o" сұлбасы, "h" шашы, "0" бас пен қол-аяқ ұшы, қалғаны бұлшықет
 * нөмірлері
 */
private class Part(val key: String, val path: Path) {
    val ids = key.split(",").mapNotNull { it.toIntOrNull() }.filter { it > 0 }
    val box = path.getBounds()
}

private class Body(val width: Float, val height: Float, val parts: List<Part>)

private val bodies = mutableMapOf<String, Body>()

/**
 * Экрандағы өлшеміне келтірілген дене. Сызған кезде кішірейтсек, ескі Android-та (8) шеттері тегіс
 * шықпайды.
 */
private class Fitted(val size: Size, body: Body, view: BodyView) {
    private val tall = body.height * (view.to - view.from)
    val k = minOf(size.width / (body.width * view.wide), size.height / tall)
    val area =
        Rect(
            Offset(
                (size.width - body.width * k) / 2,
                (size.height - tall * k) / 2 - body.height * view.from * k,
            ),
            Size(body.width * k, body.height * k),
        )
    val parts =
        Matrix()
            .apply {
                translate(area.left, area.top)
                scale(k, k)
            }
            .let { m ->
                body.parts.map {
                    Part(
                        it.key,
                        Path().apply {
                            addPath(it.path)
                            transform(m)
                        },
                    )
                }
            }
}

/**
 * Сызба assets/body.txt ішінде: "@male front 633 1257" - атауы, ені, бойы, астындағы әр жол бір
 * бөлшек. Лицензиясы body_license.txt
 */
private fun body(context: Context, female: Boolean, back: Boolean): Body {
    val name = (if (female) "@female " else "@male ") + if (back) "back " else "front "
    return bodies.getOrPut(name) {
        context.assets.open("body.txt").bufferedReader().useLines { all ->
            val lines = all.dropWhile { !it.startsWith(name) }.iterator()
            val (w, h) = lines.next().removePrefix(name).split(" ").map { it.toFloat() }
            val parts = mutableListOf<Part>()
            for (line in lines) {
                if (line.startsWith("@")) break
                val (key, d) = line.split(" ", limit = 2)
                parts += Part(key, PathParser().parsePathString(d).toPath())
            }
            Body(w, h, parts)
        }
    }
}

/**
 * Дене суреті: ерге ердің, әйелге әйелдің денесі шығады. muscles ішіндегі бұлшықеттер қызыл болып
 * жанады. heat берілсе (бұлшықет -> 0..1), көп жұмыс істегені қоюырақ боялады.
 */
@Composable
fun BodyFigure(
    muscles: List<Int>,
    modifier: Modifier = Modifier,
    view: BodyView = bodyViewFor(muscles),
    heat: Map<Int, Float>? = null,
    female: Boolean = ProfileStore.profile.collectAsState().value?.female == true,
) {
    val context = LocalContext.current
    val body = remember(female, view.back) { body(context, female, view.back) }
    val worked = partsTitleOf(heat?.keys ?: muscles)
    val label =
        tr("Жұмыс істейтін бұлшықеттер", "Работающие мышцы", "Muscles worked") +
            if (worked.isEmpty()) "" else ": $worked"
    val under = if (dark) Color(0xFF0E121B) else Color(0xFFF4F6FB)
    val hair = if (dark) Color(0xFF36425A) else Color(0xFF2B3448)
    val skin =
        if (dark) listOf(Color(0xFF66779A), Color(0xFF3A475F))
        else listOf(Color(0xFFD3DAE7), Color(0xFFB3BDD0))
    fun level(p: Part) =
        if (p.ids.isEmpty()) 0f
        else if (heat != null) p.ids.maxOf { heat[it] ?: 0f }
        else if (108 in muscles || p.ids.any { it in muscles }) 1f else 0f
    val ready = remember(body, view) { arrayOfNulls<Fitted>(1) }
    Canvas(modifier.clipToBounds().semantics { contentDescription = label }) {
        val f =
            ready[0]?.takeIf { it.size == size } ?: Fitted(size, body, view).also { ready[0] = it }
        drawContext.canvas.saveLayer(
            Rect(Offset.Zero, size),
            Paint(),
        ) // бөлек қабат: шетін біртіндеп жоғалту тек осы суретке әсер етеді
        f.parts.forEach { p -> // жанған бұлшықеттің айналасындағы жарық
            val on = level(p)
            if (on == 0f) return@forEach
            val r = p.box.maxDimension * 0.6f + 34f * f.k
            drawCircle(
                Brush.radialGradient(
                    listOf(
                        Accent.copy(alpha = (if (dark) 0.42f else 0.3f) * on),
                        Color.Transparent,
                    ),
                    p.box.center,
                    r,
                ),
                r,
                p.box.center,
            )
        }
        val fill = Brush.verticalGradient(skin, f.area.top, f.area.bottom)
        val edge = f.area.width * (1f - view.wide) / 2
        clipRect(f.area.left + edge, f.area.top, f.area.right - edge, f.area.bottom) {
            f.parts.forEach { p ->
                val on = level(p)
                if (p.key == "o") {
                    drawPath(p.path, under)
                    drawPath(
                        p.path,
                        Brush.horizontalGradient(
                            listOf(Accent.copy(alpha = 0.75f), Sky.copy(alpha = 0.75f)),
                            f.area.left,
                            f.area.right,
                        ),
                        style = Stroke(maxOf(5f * f.k, 1f)),
                    )
                } else if (p.key == "h") drawPath(p.path, hair)
                else {
                    drawPath(p.path, fill)
                    if (on > 0f)
                        drawPath(
                            p.path,
                            Brush.linearGradient(
                                listOf(Color(0xFFFF8073), Color(0xFFE3202F)),
                                p.box.topLeft,
                                p.box.bottomRight,
                            ),
                            alpha = 0.3f + 0.7f * on,
                        )
                }
            }
        }
        // қиылған жері бірден үзілмей, біртіндеп жоғалады
        val fade = size.height * 0.22f
        if (view.to < 1f)
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.Black, Color.Transparent),
                    size.height - fade,
                    size.height,
                ),
                blendMode = BlendMode.DstIn,
            )
        if (view.from > 0f)
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, Color.Black), 0f, fade),
                blendMode = BlendMode.DstIn,
            )
        drawContext.canvas.restore()
    }
}

/** Алды мен арты қатар */
@Composable
fun BodyPair(
    muscles: List<Int>,
    modifier: Modifier = Modifier,
    heat: Map<Int, Float>? = null,
    female: Boolean = ProfileStore.profile.collectAsState().value?.female == true,
) =
    Row(modifier, Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
        BodyFigure(muscles, Modifier.weight(1f).fillMaxHeight(), BodyView.WHOLE_FRONT, heat, female)
        BodyFigure(muscles, Modifier.weight(1f).fillMaxHeight(), BodyView.WHOLE_BACK, heat, female)
    }
