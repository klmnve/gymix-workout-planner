package kz.team.gymplanner.workout

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kz.team.gymplanner.core.*

/** Жаттығу экранының үстінде ашылатын терезелер */
enum class WorkoutSheet {
    TIMER,
    REST, // бір жаттығудың демалысы
    ORDER,
    PAIR, // суперсетке қосылатын екінші жаттығу
    SETTINGS,
    DISCARD,
    EMPTY, // бірде-бір сет белгіленбей «Аяқтау» басылды
}

/** target - мәзірі ашылған жаттығу. onSheet(null) - терезені жабу. */
@Composable
fun WorkoutSheets(
    sheet: WorkoutSheet,
    vm: WorkoutViewModel,
    items: List<WorkoutItem>,
    target: WorkoutItem?,
    name: (Int) -> String,
    awake: Boolean,
    onAwake: (Boolean) -> Unit,
    onDiscarded: () -> Unit,
    onSheet: (WorkoutSheet?) -> Unit,
) {
    val close = { onSheet(null) }
    when (sheet) {
        WorkoutSheet.TIMER -> TimerSheet(vm.timer, close)
        WorkoutSheet.REST ->
            if (target != null)
                RestSheet(
                    name(target.id),
                    target.info.restSeconds,
                    { vm.update(target.info.copy(restSeconds = it)) },
                    close,
                )
        WorkoutSheet.ORDER -> OrderDialog(items, name, { vm.moveUp(items, it) }, close)
        WorkoutSheet.PAIR ->
            if (target != null)
                PairDialog(
                    items.filter { it.id != target.id },
                    name,
                    {
                        vm.pair(target, it, items)
                        close()
                    },
                    close,
                )
        WorkoutSheet.SETTINGS -> SettingsDialog(awake, onAwake, close)
        WorkoutSheet.DISCARD ->
            DiscardDialog(close) {
                vm.discard()
                onDiscarded()
            }
        WorkoutSheet.EMPTY -> NothingDone(close) { onSheet(WorkoutSheet.DISCARD) }
    }
}

@Composable
private fun NothingDone(onClose: () -> Unit, onDiscard: () -> Unit) =
    Popup(
        tr("Бірде-бір сет белгіленбеген", "Нет выполненных сетов", "No sets completed"),
        tr(
            "Кемінде бір сетті белгілеңіз.",
            "Отметьте хотя бы один сет.",
            "Tick at least one set.",
        ),
        onClose,
    ) {
        BrandButton(tr("Жалғастыру", "Продолжить", "Continue"), onClick = onClose)
        SoftButton(
            tr("Жаттығуды жою", "Удалить тренировку", "Discard workout"),
            Modifier.fillMaxWidth(),
            MaterialTheme.colorScheme.error,
            onClick = onDiscard,
        )
    }
