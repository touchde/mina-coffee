package com.minacoffee.counter

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

const val SEND_PENDING = "send-pending"
const val DAILY_BACKUP = "daily-backup"

// One-time work: send pending orders once there is a network.
fun scheduleSendPending(workManager: WorkManager) {
    val request = OneTimeWorkRequestBuilder<SendPendingWorker>()
        .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS) // 30 s, 60 s, 120 s…
        // Expedited: start as soon as possible, because the customer is waiting.
        .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
        .build()
    // Unique work: one "send-pending" at a time; a second request while one waits is dropped.
    workManager.enqueueUniqueWork(SEND_PENDING, ExistingWorkPolicy.KEEP, request)
}

// Periodic work: a backup once a day, while charging and with enough battery.
fun scheduleDailyBackup(workManager: WorkManager) {
    val request = PeriodicWorkRequestBuilder<BackupWorker>(1, TimeUnit.DAYS)
        .setConstraints(Constraints(requiresCharging = true, requiresBatteryNotLow = true))
        .build()
    workManager.enqueueUniquePeriodicWork(DAILY_BACKUP, ExistingPeriodicWorkPolicy.KEEP, request)
}
