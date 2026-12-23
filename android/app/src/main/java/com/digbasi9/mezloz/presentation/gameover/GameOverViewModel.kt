package com.digbasi9.mezloz.presentation.gameover

import androidx.lifecycle.ViewModel
import com.digbasi9.mezloz.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GameOverUiState(
    val bestLane: Int = 0
)

class GameOverViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val best = progressRepository.bestLane()
        _state.update { current -> current.copy(bestLane = best) }
    }
}
