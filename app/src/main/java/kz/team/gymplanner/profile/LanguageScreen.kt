package kz.team.gymplanner.profile

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Ашылу экранынан кейінгі алғашқы экран. Тіл әлі белгісіз, сондықтан тақырып үш тілде. */
@Composable
fun LanguageScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app", 0)
    var chosen by rememberSaveable { mutableStateOf(prefs.getString("lang", null)) }
    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(64.dp), Alignment.Center) {
            DayNight(Modifier.align(Alignment.CenterStart))
            Wordmark(Modifier.height(18.dp))
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            Arrangement.spacedBy(12.dp, BiasAlignment.Vertical(-0.4f)),
            Alignment.CenterHorizontally,
        ) {
            Art(R.drawable.art_dumbbell, if (narrow()) 110.dp else 150.dp)
            Text(
                "Тілді таңдаңыз",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                "Выберите язык · Choose a language",
                Modifier.padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            languages.forEach { (code, title) ->
                Option(
                    title,
                    null,
                    chosen == code,
                    {
                        chosen = code
                        lang = code
                    },
                ) {
                    Text(
                        title.take(3),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        BrandButton(
            tr("Жалғастыру", "Продолжить", "Continue"),
            Modifier.padding(vertical = 14.dp),
            chosen != null,
        ) {
            saveLanguage(context, chosen!!)
            onDone()
        }
    }
}

fun saveLanguage(context: Context, code: String) {
    lang = code
    context.getSharedPreferences("app", 0).edit().putString("lang", code).apply()
}

val languages = listOf("kk" to "Қазақша", "ru" to "Русский", "en" to "English")

/** Күн мен түнді ауыстыратын қосқыш: дөңгелек батырма солдан оңға сырғиды, күн айға ауысады */
@Composable
fun DayNight(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val part by animateFloatAsState(if (dark) 1f else 0f, spring(0.72f, 260f), label = "day")
    val sky = lerp(Color(0xFF8CC8FF), Color(0xFF26315C), part.coerceIn(0f, 1f))
    val edge = lerp(Color(0xFF5FAAF2), Color(0xFF46548C), part.coerceIn(0f, 1f))
    val name = tr("Түнгі режим", "Ночной режим", "Dark mode")
    Box(
        modifier
            .size(78.dp, 42.dp)
            .clip(CircleShape)
            .background(sky)
            .border(1.dp, edge, CircleShape)
            .toggleable(dark, role = Role.Switch) { switchDark(context, it) }
            .semantics { contentDescription = name }
            .drawBehind {
                val day = (1f - part).coerceIn(0f, 1f)
                val night = part.coerceIn(0f, 1f)
                // оң жақта бұлт, сол жақта жұлдыздар
                listOf(Triple(0.64f, 0.62f, 6f), Triple(0.74f, 0.52f, 8f), Triple(0.84f, 0.62f, 6f))
                    .forEach { (x, y, r) ->
                        drawCircle(
                            Color.White.copy(alpha = 0.85f * day),
                            r.dp.toPx(),
                            Offset(size.width * x, size.height * y),
                        )
                    }
                listOf(
                        Triple(0.18f, 0.34f, 1.6f),
                        Triple(0.34f, 0.62f, 1.3f),
                        Triple(0.42f, 0.28f, 1.1f),
                        Triple(0.2f, 0.72f, 1f),
                    )
                    .forEach { (x, y, r) ->
                        drawCircle(
                            Color.White.copy(alpha = 0.9f * night),
                            r.dp.toPx(),
                            Offset(size.width * x, size.height * y),
                        )
                    }
            }
    ) {
        Box(
            Modifier.offset { IntOffset(((4 + 36 * part).dp).roundToPx(), 4.dp.roundToPx()) }
                .size(34.dp)
                .shadow(4.dp, CircleShape)
                .background(if (dark) Color(0xFFE8ECF8) else Color(0xFFFFC53D), CircleShape),
            Alignment.Center,
        ) {
            Icon(
                painterResource(if (dark) R.drawable.ic_moon else R.drawable.ic_sun),
                null,
                Modifier.size(22.dp),
                if (dark) Color(0xFF3B4674) else Color.White,
            )
        }
    }
}
