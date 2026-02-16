package com.crm.android.ui.companies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.android.ui.common.UiState
import com.crm.shared.model.Company
import com.crm.shared.repository.CompanyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CompanyListViewModel(private val repo: CompanyRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Company>>>(UiState.Loading)
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                repo.getCompanies().collect { _state.value = UiState.Success(it) }
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load companies")
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            try {
                repo.delete(id)
                load()
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to delete company")
            }
        }
    }
}
