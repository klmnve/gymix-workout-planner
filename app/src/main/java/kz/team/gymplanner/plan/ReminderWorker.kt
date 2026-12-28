package kz.team.gymplanner.plan

import android.content.Context
import kz.team.gymplanner.core.UserProfile

/** Еске салғыш. Әзірге ештеңе істемейді, оны 1-адам WorkManager арқылы жазады. */
object ReminderWorker {
    fun schedule(context: Context, user: UserProfile, replace: Boolean) {}

    fun cancel(context: Context) {}
}
