package com.digbasi9.mezloz.presentation.settings

import androidx.lifecycle.ViewModel
import com.digbasi9.mezloz.domain.model.SweepSpeed
import com.digbasi9.mezloz.domain.repository.ProgressRepository
import com.digbasi9.mezloz.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val sweepSpeed: SweepSpeed = SweepSpeed.NORMAL,
    val aimGuide: Boolean = true,
    val confirmReset: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val settings = settingsRepository.settings()
        _state.update { current ->
            current.copy(sweepSpeed = settings.sweepSpeed, aimGuide = settings.aimGuide)
        }
    }

    fun selectSpeed(speed: SweepSpeed) {
        settingsRepository.setSweepSpeed(speed)
        _state.update { current -> current.copy(sweepSpeed = speed) }
    }

    fun toggleAimGuide(enabled: Boolean) {
        settingsRepository.setAimGuide(enabled)
        _state.update { current -> current.copy(aimGuide = enabled) }
    }

    fun askReset() {
        _state.update { current -> current.copy(confirmReset = true) }
    }

    fun dismissReset() {
        _state.update { current -> current.copy(confirmReset = false) }
    }

    fun confirmReset() {
        progressRepository.resetRouteBook()
        _state.update { current -> current.copy(confirmReset = false) }
    }
}
