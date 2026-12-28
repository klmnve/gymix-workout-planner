package kz.team.gymplanner.core

import android.content.Context
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R

/** Логотип түстері: сол жағы қызыл, оң жағы көк. */
val BrandRed = Color(0xFFE0142A)

val BrandBlue = Color(0xFF0B66E4)

val BrandGradient = Brush.horizontalGradient(listOf(BrandRed, BrandBlue))

/** Жолақ пен жиекке арналған ашығырақ түрі: қараңғы фонда жарқырап тұрады */
val Accent = Color(0xFFF0444F)

val Sky = Color(0xFF3B82F6)

val GlowGradient = Brush.linearGradient(listOf(Accent, Sky))

/** 0 - қызыл, 1 - көк */
fun brandAt(t: Float) = lerp(BrandRed, BrandBlue, t.coerceIn(0f, 1f))

/**
 * background - бет, surface - карта, surfaceVariant - карта ішіндегі тақта, outlineVariant - карта
 * жиегі, outline - тақта жиегі
 */
val LightColors =
    lightColorScheme(
        primary = BrandBlue,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE3EDFF),
        onPrimaryContainer = Color(0xFF00295F),
        secondary = BrandRed,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE3E6),
        onSecondaryContainer = Color(0xFF6B0011),
        tertiary = Color(0xFF007FB0),
        error = Color(0xFFB3001B),
        background = Color(0xFFF7F8FC),
        onBackground = Color(0xFF10131A),
        surface = Color.White,
        onSurface = Color(0xFF10131A),
        surfaceVariant = Color(0xFFF0F2F8),
        onSurfaceVariant = Color(0xFF566073),
        outline = Color(0xFFC9D0DD),
        outlineVariant = Color(0xFFE2E6EF),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color.White,
        surfaceContainer = Color.White,
        surfaceContainerHigh = Color.White,
        surfaceContainerHighest = Color(0xFFF0F2F8),
    )

private val Panel = Color(0xFF1D202D)

val DarkColors =
    darkColorScheme(
        primary = Color(0xFF6AABFF),
        onPrimary = Color(0xFF00234F),
        primaryContainer = Color(0xFF0B3F85),
        onPrimaryContainer = Color(0xFFDDEAFF),
        secondary = Color(0xFFFF5A69),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF5A101B),
        onSecondaryContainer = Color(0xFFFFDADD),
        tertiary = Color(0xFF4CC9F5),
        error = Color(0xFFFF8A94),
        background = Color(0xFF0C1015),
        onBackground = Color(0xFFF3F5FA),
        surface = Color(0xFF181A25),
        onSurface = Color(0xFFF3F5FA),
        surfaceVariant = Color(0xFF242D3C),
        onSurfaceVariant = Color(0xFF9AA4B8),
        outline = Color(0xFF465268),
        outlineVariant = Color(0xFF2D3345),
        surfaceContainerLowest = Color(0xFF0C1015),
        surfaceContainerLow = Panel,
        surfaceContainer = Panel,
        surfaceContainerHigh = Panel,
        surfaceContainerHighest = Color(0xFF242D3C),
    )

val Green
    get() = if (dark) Color(0xFF4ADE80) else Color(0xFF15803D)

val Amber
    get() = if (dark) Color(0xFFFBBF24) else Color(0xFF9A4B06)

/** Графиктің негізгі түсі. Алдыңғы аралық сұр сызықпен беріледі. */
val ChartBlue
    get() = if (dark) Sky else BrandBlue

val ChartGrey
    get() = if (dark) Color(0xFF9AA4B8) else Color(0xFF6B7486)

/** Қосымшаның қарпі: Onest, қазақ әріптері толық. Лицензиясы assets/onest_license.txt */
val Onest =
    FontFamily(
        Font(R.font.onest_regular),
        Font(R.font.onest_medium, FontWeight.Medium),
        Font(R.font.onest_semibold, FontWeight.SemiBold),
        Font(R.font.onest_bold, FontWeight.Bold),
        Font(R.font.onest_extrabold, FontWeight.ExtraBold),
    )

val AppType =
    Typography().run {
        fun TextStyle.own() = copy(fontFamily = Onest, letterSpacing = 0.sp)
        Typography(
            displayLarge.own(),
            displayMedium.own(),
            displaySmall.own(),
            headlineLarge.own(),
            headlineMedium.own(),
            headlineSmall.own(),
            titleLarge.own(),
            titleMedium.own(),
            titleSmall.own(),
            bodyLarge.own(),
            bodyMedium.own(),
            bodySmall.own(),
            labelLarge.own(),
            labelMedium.own(),
            labelSmall.own(),
        )
    }

/** Цифрлардың ені бірдей: сағат жүргенде сан секірмейді */
const val EVEN_DIGITS = "tnum"

/**
 * Күн/түн режимі. Қолданушы өзгерткенше сақталып тұрады, телефонның жүйелік режиміне тәуелді емес.
 */
var dark by mutableStateOf(false)
    private set

fun loadDark(context: Context) {
    dark = context.getSharedPreferences("app", 0).getBoolean("dark", false)
}

fun switchDark(context: Context, on: Boolean) {
    dark = on
    context.getSharedPreferences("app", 0).edit().putBoolean("dark", on).apply()
}
