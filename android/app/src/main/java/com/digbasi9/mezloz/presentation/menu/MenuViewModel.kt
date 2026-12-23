package com.digbasi9.mezloz.presentation.menu

import androidx.lifecycle.ViewModel
import com.digbasi9.mezloz.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val snapshot = progressRepository.snapshot()
        val totalStamps = snapshot.routeBook.sumOf { entry -> entry.count }
        _state.update { current ->
            current.copy(
                bestLane = snapshot.bestLane,
                totalRuns = snapshot.totalRuns,
                stamps = totalStamps
            )
        }
    }
}
