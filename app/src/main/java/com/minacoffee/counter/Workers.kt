package com.minacoffee.counter

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.minacoffee.core.data.OrderRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

// Sends orders changed offline. WorkManager runs it when its constraints are met,
// even if the app was closed or the device restarted.
@HiltWorker
class SendPendingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: OrderRepository
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val left = repository.sendPending() // safe to run twice: sent orders are not sent again
        return if (left == 0) {
            Result.success(workDataOf("left" to 0))
        } else {
            Result.retry() // WorkManager tries again later, with backoff
        }
    }
}

// Writes the day's orders to a file: the shop's daily backup.
@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: OrderRepository
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val orders = repository.orders.first()
        val file = applicationContext.filesDir.resolve("backup.txt")
        file.writeText(
            orders.joinToString("\n") {
                "${it.id},${it.drink},${it.customer},${it.ready}"
            }
        )
        return Result.success(workDataOf("orders" to orders.size))
    }
}
