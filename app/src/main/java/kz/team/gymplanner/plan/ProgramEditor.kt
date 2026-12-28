package kz.team.gymplanner.plan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

private enum class EditorAsk {
    LEAVE, // сақталмаған өзгеріс бар
    WHERE, // бағдарлама бірнеше күнде тұр
}

/**
 * Бағдарламаны құру (id = 0) не өзгерту: атауы, дене бөлігі, жаттығулары және күндері бір бетте.
 * date берілсе, белгілі бір күн үшін ашылған: once болса тек сол күнге, әйтпесе сол апта күніне
 * қойылады.
 */
@Composable
fun ProgramEditor(
    g: Gym,
    go: Guide,
    id: Long,
    date: LocalDate?,
    once: Boolean,
    vm: PlanViewModel = viewModel(),
) {
    val old = g.program(id)
    var draft by rememberSaveable {
        mutableStateOf(old?.let { g.draftOf(it) } ?: newDraft(date.takeIf { !once }))
    }
    var picking by rememberSaveable { mutableStateOf(false) }
    var ask by remember { mutableStateOf<EditorAsk?>(null) }
    /** Бұл бағдарлама басқа күндерде де тұр: өзгеріс қайсысына қатысты екенін сұраймыз */
    val shared =
        old != null &&
            date != null &&
            g.weekdays(old).size + g.dates.count { it.value == old.id } > 1

    fun save(copy: Boolean) {
        val title = draft.title()
        val onDate = date.takeIf { once && (old == null || copy) }
        val week =
            when {
                !copy -> draft.days.toSet()
                once -> emptySet()
                else -> setOf(date!!.dayOfWeek.value)
            }
        vm.save(old.takeIf { !copy }, title, draft.chosen, week, onDate) { undo ->
            if (old == null && date == null) go.showMine() else go.back()
            val done =
                if (old == null) tr("Бағдарлама құрылды", "Программа создана", "Routine created")
                else tr("Өзгеріс сақталды", "Изменения сохранены", "Changes saved")
            go.say("$done: $title", undo)
        }
    }
    fun submit() {
        if (shared) ask = EditorAsk.WHERE else save(false)
    }
    fun leave() {
        if (draft.changed) ask = EditorAsk.LEAVE else go.back()
    }

    if (picking) {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            ExercisePicker(
                { draft = draft.toggle(it.id) },
                { picking = false },
                musclesIn(draft.parts),
                draft.chosen,
            )
        }
        return
    }
    BackHandler { leave() }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
    ) {
        TopBar(
            if (old == null) tr("Бағдарлама құру", "Создание программы", "New routine")
            else tr("Бағдарламаны өзгерту", "Изменить программу", "Edit routine"),
            ::leave,
        )
        Column(
            Modifier.weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            Arrangement.spacedBy(14.dp),
        ) {
            NameField(draft.name) { draft = draft.rename(it) }
            PartsCard(g, draft) { draft = draft.togglePart(it) }
            ExercisesCard(g, draft, { draft = it }) { picking = true }
            if (once) OnlyFor(date!!)
            else if (old == null || date == null) DaysCard(draft) { draft = draft.onDays(it) }
        }
        BrandButton(
            tr("Сақтау", "Сохранить", "Save"),
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            draft.chosen.isNotEmpty(),
            R.drawable.ic_check,
            onClick = ::submit,
        )
    }
    when (ask) {
        EditorAsk.LEAVE ->
            LeavePopup(draft.chosen.isNotEmpty(), { ask = null }, go::back) {
                ask = null
                submit()
            }
        EditorAsk.WHERE ->
            WherePopup(date!!, once, { ask = null }) { copy ->
                ask = null
                save(copy)
            }
        null -> {}
    }
}
