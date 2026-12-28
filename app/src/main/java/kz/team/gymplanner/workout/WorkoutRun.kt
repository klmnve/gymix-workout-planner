package kz.team.gymplanner.workout

import androidx.compose.runtime.*
import kz.team.gymplanner.core.*

/** Жүріп жатқан жаттығу. Әзірге «Бастау» басылса, хабарлама ғана шығады: оны 3-адам жазады. */
class WorkoutRun {
    val open = false
}

@Composable
fun rememberWorkoutRun(g: Gym?, go: Guide): WorkoutRun {
    val soon =
        tr(
            "Белсенді жаттығуды 3-адам қосады",
            "Активную тренировку добавит участник 3",
            "Member 3 will add the workout screen",
        )
    go.start = { go.say(soon) }
    go.repeat = { go.say(soon) }
    return remember { WorkoutRun() }
}

@Composable fun WorkoutFull(run: WorkoutRun, g: Gym, go: Guide) {}

@Composable fun WorkoutBar(run: WorkoutRun) {}
