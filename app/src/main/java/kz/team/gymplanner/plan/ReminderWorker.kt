package kz.team.gymplanner.plan

import android.app.*
import android.content.*
import androidx.work.*
import java.time.LocalDate
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kz.team.gymplanner.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.profile.Accounts
import kz.team.gymplanner.workout.WorkoutDao

private const val WORK = "workout-reminder"
private const val OLD_WORK = "remind" // бұрынғы нұсқа қойған ескерту, енді тоқтатылады
private const val CHANNEL = "gym"

/** Жаттығу күні 30 минут бұрын еске салады. Қосымша жабық тұрса да WorkManager іске қосады. */
class ReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (Accounts.signedOut(applicationContext)) return Result.success()
        val user = ProfileStore.load(applicationContext) ?: return Result.success()
        val db = WorkoutDatabase.get(applicationContext)
        val dao = db.programDao()
        val today = dateOf(Calendar.getInstance())
        val day = today.dayOfWeek.value
        // тек бүгінге қойылған жаттығу апталық жоспардан жоғары
        val once = dao.dates().first().firstOrNull { it.date == today.toEpochDay() }?.programId
        val rest = once == null && day !in user.days
        if (rest || trained(db.workoutDao(), today)) return Result.success()
        val planned = once ?: dao.plan().first().firstOrNull { it.day == day }?.programId
        show(user, dao.programs().first().firstOrNull { it.id == planned })
        return Result.success()
    }

    private suspend fun trained(dao: WorkoutDao, day: LocalDate): Boolean {
        val withSets = dao.doneSets().first().map { it.sessionId }.toSet()
        return dao.history().first().any { it.id in withSets && dayOf(it.startedAt) == day }
    }

    private fun show(user: UserProfile, program: WorkoutProgram?) {
        loadLanguage(applicationContext)
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                tr("Еске салу", "Напоминания", "Reminders"),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        )
        val open =
            PendingIntent.getActivity(
                applicationContext,
                0,
                Intent(applicationContext, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE,
            )
        manager.notify(
            1,
            Notification.Builder(applicationContext, CHANNEL)
                .setSmallIcon(R.drawable.ic_dumbbell)
                .setColor(0xFFE0142A.toInt())
                .setContentTitle(
                    tr(
                        "${user.name}, жаттығу уақыты жақындады",
                        "${user.name}, скоро тренировка",
                        "${user.name}, workout time is near",
                    )
                )
                .setContentText(
                    program?.let { tr("Бүгін", "Сегодня", "Today") + ": " + planName(it.name) }
                )
                .setContentIntent(open)
                .setAutoCancel(true)
                .build(),
        )
    }

    companion object {
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK)
        }

        /** replace = true: сауалнамада күн не уақыт өзгерді */
        fun schedule(context: Context, user: UserProfile, replace: Boolean) {
            val manager = WorkManager.getInstance(context)
            manager.cancelUniqueWork(OLD_WORK)
            val time = user.timeMinutes ?: return cancel(context)
            manager.enqueueUniquePeriodicWork(
                WORK,
                if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE
                else ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                    .setInitialDelay(
                        reminderDelay(Calendar.getInstance(), time),
                        TimeUnit.MILLISECONDS,
                    )
                    .build(),
            )
        }
    }
}

const val REMIND_BEFORE = 30

/** Келесі ескертуге дейінгі миллисекунд: жаттығудан 30 минут бұрын */
fun reminderDelay(now: Calendar, timeMinutes: Int): Long {
    val at = (timeMinutes - REMIND_BEFORE + 1440) % 1440
    val next =
        (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, at / 60)
            set(Calendar.MINUTE, at % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_MONTH, 1)
        }
    return next.timeInMillis - now.timeInMillis
}
