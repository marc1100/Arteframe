package com.mark1100.arteframe

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Pure, Android-free constants for the scheduler.
 */
object UpdateSchedulePolicy {
    const val WORK_NAME = "update-check"
    const val INTERVAL_HOURS: Long = 24
}

/**
 * Daily background update check Worker. No notifications, no foreground service.
 * On transient network failures: Result.retry(). On all other outcomes (including
 * permanent API errors): Result.success() and wait for the next period. Never throws.
 */
class UpdateCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val settings = SettingsManager(applicationContext)
            if (!settings.dailyUpdateCheckEnabled) {
                return Result.success()
            }

            val currentVersion = try {
                applicationContext.packageManager
                    .getPackageInfo(applicationContext.packageName, 0)
                    .versionName ?: return Result.success()
            } catch (e: Exception) {
                return Result.success()
            }

            val outcome = UpdateChecker().checkLatestRelease(currentVersion)
            LastKnownReleaseStore(applicationContext).save(
                outcome, System.currentTimeMillis()
            )

            when (outcome) {
                is ReleaseCheckOutcome.Failure -> {
                    if (outcome.retryable) Result.retry() else Result.success()
                }
                else -> Result.success()
            }
        } catch (e: Exception) {
            // Never crash the scheduler.
            Result.retry()
        }
    }
}

/**
 * Enqueues (or cancels) the unique periodic "update-check" work.
 * Scheduling performs no network calls; it only registers the work with WorkManager.
 */
object UpdateCheckScheduler {

    /**
     * Schedules the daily check if enabled; cancels it if disabled.
     * Uses KEEP so re-scheduling never duplicates or resets the existing periodic job.
     */
    fun apply(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(UpdateSchedulePolicy.WORK_NAME)
            return
        }

        val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(
            UpdateSchedulePolicy.INTERVAL_HOURS, TimeUnit.HOURS
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        wm.enqueueUniquePeriodicWork(
            UpdateSchedulePolicy.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
