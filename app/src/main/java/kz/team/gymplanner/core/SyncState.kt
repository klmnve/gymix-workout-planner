package kz.team.gymplanner.core

/** Wger тізімін жүктеудің барысы. Экран осыған қарап белгіні не қатені көрсетеді. */
sealed interface SyncState {
    /** total - серверде барлығы қанша жаттығу бар, null - әлі белгісіз */
    data class Loading(val done: Int = 0, val total: Int? = null) : SyncState

    data object Done : SyncState

    data class Failed(val reason: SyncError) : SyncState
}

enum class SyncError {
    NO_INTERNET,
    TIMEOUT,
    SERVER,
    EMPTY,
}

/** Әр қатенің өз мәтіні. saved - экранда бұрын сақталған жаттығулар тұр */
fun SyncError.text(saved: Boolean): String {
    val reason =
        when (this) {
            SyncError.NO_INTERNET -> tr("Интернет жоқ", "Нет интернета", "No internet")
            SyncError.TIMEOUT ->
                tr(
                    "Сервер ұзақ жауап бермеді",
                    "Сервер долго не отвечает",
                    "The server took too long",
                )
            SyncError.SERVER ->
                tr("Wger серверінде қате шықты", "Ошибка на сервере Wger", "Wger server error")
            SyncError.EMPTY ->
                tr(
                    "Wger бос тізім қайтарды",
                    "Wger вернул пустой список",
                    "Wger returned an empty list",
                )
        }
    if (!saved) return reason
    return reason +
        tr(
            ". Сақталған жаттығулар көрініп тұр",
            ". Показаны сохранённые упражнения",
            ". Showing saved exercises",
        )
}

/** Жүктелген жаттығулар осы арқылы базаға жазылады. Тестте оның орнына жай тізім қойылады. */
interface ExerciseStore {
    suspend fun saveChanged(
        exercises: List<Exercise>,
        muscles: List<Muscle>,
        tools: List<Equipment>,
        muscleLinks: List<ExerciseMuscle>,
        toolLinks: List<ExerciseEquipment>,
    )
}
