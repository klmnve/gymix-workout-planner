package kz.team.gymplanner.profile

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/**
 * Тіркелгеннен кейінгі сауалнама (initial = null). Профильден ашылса, only - тек сол бір сұрақ
 * көрсетіледі. onBack = null болса, артқа қайтуға болмайды.
 */
@Composable
fun SurveyScreen(
    initial: UserProfile?,
    onBack: (() -> Unit)?,
    onDone: () -> Unit = {},
    lastWeight: Double? = null,
    only: SurveyStep? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val steps = SurveyStep.entries
    var step by rememberSaveable { mutableStateOf(only ?: steps.first()) }
    var answers by rememberSaveable {
        mutableStateOf(initial?.toAnswers(lastWeight) ?: Answers())
    }
    var saving by remember { mutableStateOf(false) }

    fun finish() {
        if (saving) return
        saving = true
        val kg = parseBodyWeight(answers.weight)
        scope.launch {
            if (kg != null && kg != lastWeight) saveWeight(context, kg)
            saveProfile(context, answers.toProfile())
            onDone()
        }
    }

    val last = only != null || step == steps.last()
    val back: (() -> Unit)? =
        if (only == null && step != steps.first()) ({ step = steps[step.ordinal - 1] }) else onBack
    if (back != null) BackHandler { back() }

    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp)
    ) {
        SurveyBar(step.takeIf { only == null }, back)
        Column(
            Modifier.weight(1f)
                .verticalScroll(key(step) { rememberScrollState() })
                .padding(vertical = 22.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            when (step) {
                SurveyStep.NAME -> NameStep(answers, only == null) { answers = it }
                SurveyStep.GENDER -> GenderStep(answers) { answers = it }
                SurveyStep.GOAL -> GoalStep(answers) { answers = it }
                SurveyStep.BODY -> BodyStep(answers) { answers = it }
                SurveyStep.ACTIVITY -> ActivityStep(answers) { answers = it }
                SurveyStep.DAYS -> DaysStep(answers) { answers = it }
                SurveyStep.TIME -> TimeStep(answers) { answers = it }
                SurveyStep.PLACE -> PlaceStep(answers) { answers = it }
            }
        }
        BrandButton(
            if (!last) tr("Жалғастыру", "Продолжить", "Continue")
            else if (initial == null) tr("Бастау", "Начать", "Start")
            else tr("Сақтау", "Сохранить", "Save"),
            Modifier.padding(vertical = 14.dp),
            answers.ready(step),
        ) {
            if (last) finish() else step = steps[step.ordinal + 1]
        }
    }
}

private suspend fun saveWeight(context: Context, kg: Double) =
    WorkoutDatabase.get(context)
        .measurementDao()
        .add(BodyMeasurement(date = System.currentTimeMillis(), weightKg = kg, waistCm = null))

/** Жоғарғы жолақ. step = null болса, жалғыз сұрақ ашылған: нөмірі мен жолағы көрсетілмейді */
@Composable
private fun SurveyBar(step: SurveyStep?, back: (() -> Unit)?) {
    val all = SurveyStep.entries.size
    Box(Modifier.fillMaxWidth().height(64.dp), Alignment.Center) {
        if (back != null)
            RoundButton(
                R.drawable.ic_back,
                tr("Артқа", "Назад", "Back"),
                Modifier.align(Alignment.CenterStart),
                color = MaterialTheme.colorScheme.onSurface,
                onClick = back,
            )
        Wordmark(Modifier.height(18.dp))
        if (step != null)
            Soft(
                "${step.ordinal + 1} / $all",
                Modifier.align(Alignment.CenterEnd),
                MaterialTheme.typography.labelLarge,
            )
    }
    if (step != null)
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(5.dp)) {
            repeat(all) { i ->
                Box(
                    Modifier.weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (i <= step.ordinal) lerp(Accent, Sky, i / (all - 1f))
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
}
