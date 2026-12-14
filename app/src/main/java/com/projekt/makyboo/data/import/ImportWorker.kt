package com.projekt.makyboo.data.import

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.SystemClock
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.projekt.makyboo.MakybooApp
import kotlinx.coroutines.CancellationException

class ImportWorker(
    appContext : Context,
    params : WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as MakybooApp
        val limit = inputData.getInt(KEY_LIMIT, 0)
        val expected = inputData.getInt(KEY_EXPECTED, 0)

        goForeground(done = 0, total = expected)

        var lastNotificationAt = 0L
        return try {
            CatalogImporter(applicationContext, app.container.database)
                .import(limit = limit) { done, total ->
                    setProgress(workDataOf(KEY_DONE to done, KEY_TOTAL to total))

                    val now = SystemClock.elapsedRealtime()
                    if (now - lastNotificationAt >= NOTIFICATION_INTERVAL_MS) {
                        lastNotificationAt = now
                        goForeground(done, total)
                    }
                }

            val count = app.container.database.bookDao().count().toInt()
            app.container.importManager.markImported(count)
            ImportNotifications.show(
                applicationContext,
                ImportNotifications.finished(applicationContext, count),
                ImportNotifications.RESULT_ID
            )
            Log.i(TAG, "import finished: $count books")
            Result.success(workDataOf(KEY_COUNT to count))
        } catch (cancellation : CancellationException) {
            throw cancellation
        } catch (error : Exception) {
            Log.e(TAG, "import failed", error)
            ImportNotifications.show(
                applicationContext,
                ImportNotifications.failed(applicationContext),
                ImportNotifications.RESULT_ID
            )
            Result.failure(workDataOf(KEY_ERROR to (error.message ?: error::class.java.simpleName)))
        }
    }

    private suspend fun goForeground(done : Int, total : Int) {
        setForeground(
            ForegroundInfo(
                ImportNotifications.PROGRESS_ID,
                ImportNotifications.progress(applicationContext, done, total),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        )
    }

    companion object {
        const val KEY_COUNT = "count"
        const val KEY_ERROR = "error"
        const val KEY_TOTAL = "total"
        const val KEY_DONE = "done"
        const val KEY_LIMIT = "limit"
        const val KEY_EXPECTED = "expected"

        private const val TAG = "MakybooImport"
        private const val NOTIFICATION_INTERVAL_MS = 500L
    }
}