package com.crm.android.ui.deals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.android.ui.common.UiState
import com.crm.shared.model.Deal
import com.crm.shared.repository.DealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DealListViewModel(private val repo: DealRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Deal>>>(UiState.Loading)
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                repo.getDeals().collect { _state.value = UiState.Success(it) }
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load deals")
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            try { repo.delete(id); load() }
            catch (e: Exception) { _state.value = UiState.Error(e.message ?: "Failed to delete") }
        }
    }
}
