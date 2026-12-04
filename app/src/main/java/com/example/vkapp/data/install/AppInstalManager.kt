package com.example.vkapp.data.install

import android.util.Log
import androidx.annotation.MainThread
import com.example.vkapp.domain.repository.AppRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppInstallManager @Inject constructor(
    private val repository: AppRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val jobs = mutableMapOf<String, Job>()
    private val progressByApp = MutableStateFlow<Map<String, Int>>(emptyMap())

    val installationProgress = progressByApp.asStateFlow()

    fun observeProgress(appId: String): Flow<Int?> =
        installationProgress
            .map { it[appId] }
            .distinctUntilChanged()

    @MainThread
    fun onInstallClick(appId: String) {
        val activeJob = jobs[appId]
        if (activeJob != null) {
            if (progressByApp.value[appId] != 100) {
                activeJob.cancel()
            }
            return
        }

        val job = scope.launch(start = CoroutineStart.LAZY) {
            try {
                val app = repository.observeAppDetails(appId).first()
                if (app == null || app.isInstalled) return@launch

                progressByApp.value = progressByApp.value + (appId to 0)

                for (progress in 5..100 step 5) {
                    delay(150)
                    progressByApp.value = progressByApp.value + (appId to progress)
                }

                repository.setInstalled(appId, true)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("AppInstallManager", "Could not install app $appId", error)
            } finally {
                jobs.remove(appId)
                progressByApp.value = progressByApp.value - appId
            }
        }

        jobs[appId] = job
        job.start()
    }
}