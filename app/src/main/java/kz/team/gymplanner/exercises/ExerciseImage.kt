package kz.team.gymplanner.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import kz.team.gymplanner.core.*

/** Әзірге атауының алғашқы екі әрпі тұрады. Суреттерін 2-адам қосады. */
@Composable
fun ExerciseImage(
    e: Exercise?,
    size: Dp,
    shape: Shape = RoundedCornerShape(size * 0.26f),
    end: Boolean = true,
) =
    Box(
        Modifier.size(size).background(MaterialTheme.colorScheme.surfaceVariant, shape),
        Alignment.Center,
    ) {
        Text(e?.title.orEmpty().take(2).uppercase(), fontWeight = FontWeight.Medium)
    }
