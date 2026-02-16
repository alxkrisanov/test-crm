package com.crm.android.ui.companies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.shared.model.Company
import com.crm.shared.repository.CompanyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CompanyFormViewModel(
    private val repo: CompanyRepository,
    private val editId: Long?,
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()
    private val _domain = MutableStateFlow("")
    val domain = _domain.asStateFlow()
    private val _industry = MutableStateFlow("")
    val industry = _industry.asStateFlow()
    private val _address = MutableStateFlow("")
    val address = _address.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()
    private val _loading = MutableStateFlow(editId != null)
    val loading = _loading.asStateFlow()

    val isEdit get() = editId != null

    init {
        if (editId != null) loadExisting(editId)
    }

    private fun loadExisting(id: Long) {
        viewModelScope.launch {
            try {
                val c = repo.getCompany(id)
                _name.value = c.name
                _domain.value = c.domain
                _industry.value = c.industry
                _address.value = c.address
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun onNameChange(v: String) { _name.value = v }
    fun onDomainChange(v: String) { _domain.value = v }
    fun onIndustryChange(v: String) { _industry.value = v }
    fun onAddressChange(v: String) { _address.value = v }

    fun save() {
        if (_name.value.isBlank()) { _error.value = "Name is required"; return }
        viewModelScope.launch {
            _saving.value = true
            _error.value = null
            try {
                val company = Company(
                    name = _name.value.trim(),
                    domain = _domain.value.trim(),
                    industry = _industry.value.trim(),
                    address = _address.value.trim(),
                )
                if (editId != null) repo.update(editId, company) else repo.create(company)
                _saved.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to save"
            } finally {
                _saving.value = false
            }
        }
    }
}
