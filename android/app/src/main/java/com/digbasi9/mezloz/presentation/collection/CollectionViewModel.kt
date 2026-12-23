package com.digbasi9.mezloz.presentation.collection

import androidx.lifecycle.ViewModel
import com.digbasi9.mezloz.domain.model.RouteBookEntry
import com.digbasi9.mezloz.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CollectionUiState(
    val entries: List<RouteBookEntry> = emptyList(),
    val total: Int = 0
)

class CollectionViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val book = progressRepository.snapshot().routeBook
        val total = book.sumOf { entry -> entry.count }
        _state.update { current -> current.copy(entries = book, total = total) }
    }
}
