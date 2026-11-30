package com.nadinee.vkapp.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadinee.vkapp.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val repository: AppRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val appId: String = savedStateHandle.get<String>("appId") ?: ""

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state

    private var installJob: Job? = null

    init {
        observeAppDetails()
    }

    // Подписка на Flow из БД — стейт обновляется автоматически
    private fun observeAppDetails() {
        viewModelScope.launch {
            repository.observeAppDetails(appId)
                .catch {
                    _state.value = AppDetailsState.Error
                }
                .collect { appDetails ->
                    if (appDetails != null) {
                        // Сохраняем текущий installState, чтобы не сбрасывать установку
                        val currentInstallState = (_state.value as? AppDetailsState.Content)?.installState
                            ?: InstallState.NotInstalled
                        _state.value = AppDetailsState.Content(
                            appDetails = appDetails,
                            installState = currentInstallState,
                            descriptionCollapsed = false
                        )
                    } else {
                        _state.value = AppDetailsState.Loading
                    }
                }
        }
    }

    // Первичная загрузка из сети и сохранение в БД
    fun loadDetailsById(id: String) {
        viewModelScope.launch {
            try {
                // Загружаем все приложения из сети и ищем нужное по ID
                val allApps = repository.getApps()
                val app = allApps.find { it.id == id }
                app?.let {
                    repository.saveAppDetailsToDb(it)
                    // Стейт обновится автоматически через Flow, здесь ничего не делаем
                } ?: run {
                    _state.value = AppDetailsState.Error
                }
            } catch (_: Exception) {
                _state.value = AppDetailsState.Error
            }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            repository.toggleWishlist(appId)
            // Стейт обновится АВТОМАТИЧЕСКИ благодаря Flow
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
            _state.update {
                (it as AppDetailsState.Content).copy(installState = InstallState.NotInstalled)
            }
        } else if (current.installState is InstallState.NotInstalled) {
            installJob = viewModelScope.launch {
                emulateInstall()
            }
        }
    }

    private suspend fun emulateInstall() {
        try {
            _state.update {
                (it as AppDetailsState.Content).copy(installState = InstallState.Installing(0))
            }

            for (progress in 5..100 step 5) {
                delay(150)
                _state.update {
                    (it as AppDetailsState.Content).copy(installState = InstallState.Installing(progress))
                }
            }

            _state.update {
                (it as AppDetailsState.Content).copy(installState = InstallState.Installed)
            }
        } catch (_: Exception) {
            // CancellationException при отмене
        }
    }
}
