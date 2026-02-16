package com.crm.android.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.android.ui.common.UiState
import com.crm.shared.model.DashboardStats
import com.crm.shared.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(private val repo: DashboardRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<DashboardStats>>(UiState.Loading)
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                _state.value = UiState.Success(repo.getStats())
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load dashboard")
            }
        }
    }
}
