package com.crm.android.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.android.ui.common.UiState
import com.crm.shared.model.Contact
import com.crm.shared.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactListViewModel(private val repo: ContactRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Contact>>>(UiState.Loading)
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                repo.getContacts().collect { _state.value = UiState.Success(it) }
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load contacts")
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
