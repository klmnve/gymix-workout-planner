package kz.team.gymplanner.exercises

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import kz.team.gymplanner.core.*

/** Жаттығу суретінің фоны */
@Composable
fun pictureBack() =
    Brush.verticalGradient(
        if (dark) listOf(Color(0xFF263149), Color(0xFF1A2133))
        else listOf(Color(0xFFF3F6FC), Color(0xFFE1E8F4))
    )

/**
 * Жаттығудың суреті: еркекке еркек, әйелге әйел жасап тұр. end - қозғалыстың соңы. Суреті жоқ
 * жаттығуда жұмыс істейтін бұлшықеттері көрінеді, олар да белгісіз болса, атауының алғашқы екі
 * әрпі.
 */
@Composable
fun ExerciseImage(
    e: Exercise?,
    size: Dp,
    shape: Shape = RoundedCornerShape(size * 0.26f),
    end: Boolean = true,
) {
    val female = ProfileStore.profile.collectAsState().value?.female == true
    val context = LocalContext.current
    val path =
        remember(e?.id, female, end) { e?.let { Manual.picture(context, it.id, female, end) } }
    val muscles = LocalGym.current?.links?.get(e?.id).orEmpty()
    Box(
        Modifier.size(size)
            .clip(shape)
            .background(pictureBack())
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        Alignment.Center,
    ) {
        if (path != null) AsyncImage(path, null, Modifier.fillMaxSize().padding(1.dp))
        else if (muscles.isNotEmpty())
            BodyFigure(muscles, Modifier.fillMaxSize().padding(size * 0.05f))
        else
            Text(
                e?.title.orEmpty().take(2).uppercase(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
    }
}
