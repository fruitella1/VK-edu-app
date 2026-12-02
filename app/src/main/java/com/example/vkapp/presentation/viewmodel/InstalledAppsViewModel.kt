package com.example.vkapp.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vkapp.domain.model.AppInfo
import com.example.vkapp.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class InstalledAppsViewModel @Inject constructor(
    private val repository: AppRepository,
) : ViewModel() {

    val apps: StateFlow<List<AppInfo>> = repository.observeInstalledApps()
        .catch { error ->
            Log.e("InstalledAppsViewModel", "Could not read installed apps", error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun onUninstallClick(appId: String) {
        viewModelScope.launch {
            try {
                repository.setInstalled(appId, false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("InstalledAppsViewModel", "Could not uninstall app $appId", error)
            }
        }
    }
}