package kz.team.gymplanner.core

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kz.team.gymplanner.R

/** Ашылу экраны: тек GYMIX жазуы. Жүйелік ашылу экранындағы жазу дәл осы өлшемнен басталады. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    val p by
        animateFloatAsState(
            if (shown) 1f else 0f,
            tween(700, easing = FastOutSlowInEasing),
            label = "splash",
        )
    LaunchedEffect(Unit) {
        shown = true
        delay(1500)
        onDone()
    }
    Box(
        Modifier.fillMaxSize()
            .background(if (dark) MaterialTheme.colorScheme.background else Color.White)
            .graphicsLayer {
                val s = 0.72f + 0.28f * p
                scaleX = s
                scaleY = s
            },
        Alignment.Center,
    ) {
        // қараңғыда жазу айналасына жарық қосылады, әріптердің өлшемі бірдей
        if (dark)
            Image(
                painterResource(R.drawable.gymix_wordmark),
                null,
                Modifier.width(291.dp).graphicsLayer { alpha = p },
            )
        Image(
            painterResource(R.drawable.gymix_logo),
            "GYMIX",
            Modifier.width(250.dp).graphicsLayer { alpha = if (dark) 1f - p else 1f },
        )
    }
}
