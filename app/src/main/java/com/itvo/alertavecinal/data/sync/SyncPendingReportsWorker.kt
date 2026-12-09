package com.itvo.alertavecinal.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.itvo.alertavecinal.domain.usecase.incident.SyncPendingReportsUseCase
import com.itvo.alertavecinal.domain.util.DomainResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Trabajo en segundo plano que sube los reportes creados sin conexión. */
@HiltWorker
class SyncPendingReportsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val syncPendingReports: SyncPendingReportsUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result =
        when (syncPendingReports()) {
            is DomainResult.Success -> Result.success()
            is DomainResult.Error -> if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }

    companion object {
        private const val MAX_ATTEMPTS = 5
    }
}