package com.example.vkapp.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vkapp.data.install.AppInstallManager
import com.example.vkapp.domain.model.AppInfo
import com.example.vkapp.domain.repository.AppRepository
import com.example.vkapp.presentation.state.AppDetailsUiState
import com.example.vkapp.presentation.state.InstallState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AppCardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AppRepository,
    private val installManager: AppInstallManager,
) : ViewModel() {

    private val appId = checkNotNull(savedStateHandle.get<String>("appId"))

    val appDetails: StateFlow<AppDetailsUiState> = repository
        .observeAppDetails(appId)
        .map<AppInfo?, AppDetailsUiState> { app ->
            if (app == null) {
                AppDetailsUiState.NotFound
            } else {
                AppDetailsUiState.Content(app)
            }
        }
        .catch { emit(AppDetailsUiState.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppDetailsUiState.Loading,
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val installState: StateFlow<InstallState> = installManager
        .observeProgress(appId)
        .flatMapLatest { progress ->
            if (progress != null) {
                flowOf<InstallState>(InstallState.Installing(progress))
            } else {
                repository.observeAppDetails(appId).map { app ->
                    if (app?.isInstalled == true) {
                        InstallState.Installed
                    } else {
                        InstallState.NotInstalled
                    }
                }
            }
        }
        .catch { emit(InstallState.NotInstalled) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = InstallState.NotInstalled,
        )

    fun onInstallClick() {
        installManager.onInstallClick(appId)
    }

    fun onWishListClick() {
        viewModelScope.launch {
            repository.toggleWishList(appId)
        }
    }
}