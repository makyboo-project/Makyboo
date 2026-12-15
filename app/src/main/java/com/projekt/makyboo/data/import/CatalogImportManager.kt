package com.projekt.makyboo.data.import

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import androidx.core.content.edit

class CatalogImportManager(
    context : Context,
    scope : CoroutineScope
) {
    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _status = MutableStateFlow(initialStatus())
    val status : StateFlow<ImportStatus> = _status.asStateFlow()

    init {
        scope.launch {
            workManager.getWorkInfosForUniqueWorkFlow(WORK_NAME)
                .map { infos -> infos.firstOrNull().toStatus() }
                .distinctUntilChanged()
                .collect { _status.value = it }
        }
    }

    val isImported : Boolean
        get() = prefs.getBoolean(KEY_FINISHED, false)

    val importedCount : Int
        get() = prefs.getInt(KEY_COUNT, 0)

    fun start(tier : ImportTier) {
        val request = OneTimeWorkRequestBuilder<ImportWorker>()
            .setInputData(
                workDataOf(
                    ImportWorker.KEY_LIMIT to tier.limit,
                    ImportWorker.KEY_EXPECTED to tier.expected
                )
            )
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()

        workManager.enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    fun cancel() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    internal fun markImported(count : Int) {
        prefs.edit {
            putBoolean(KEY_FINISHED, true)
                .putInt(KEY_COUNT, count)
        }
        _status.value = ImportStatus.Completed(count)
    }

    private fun initialStatus() : ImportStatus =
        if (isImported) ImportStatus.Completed(importedCount) else ImportStatus.Idle

    private fun WorkInfo?.toStatus() : ImportStatus = when (this?.state) {
        null -> initialStatus()

        WorkInfo.State.ENQUEUED,
        WorkInfo.State.BLOCKED,
        WorkInfo.State.RUNNING -> ImportStatus.Running(
            done = progress.getInt(ImportWorker.KEY_DONE, 0),
            total = progress.getInt(ImportWorker.KEY_TOTAL, 0)
        )

        WorkInfo.State.SUCCEEDED -> ImportStatus.Completed(
            outputData.getInt(ImportWorker.KEY_COUNT, 0)
        )

        WorkInfo.State.FAILED -> ImportStatus.Failed(
            outputData.getString(ImportWorker.KEY_ERROR)
        )

        WorkInfo.State.CANCELLED -> initialStatus()
    }

    private companion object {
        const val WORK_NAME = "catalog_import"
        const val KEY_COUNT = "count"
        const val KEY_FINISHED = "finished"
        const val PREFS_NAME = "catalog_import"
    }
}