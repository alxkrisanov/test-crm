package com.crm.android.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.shared.model.Company
import com.crm.shared.model.Contact
import com.crm.shared.repository.CompanyRepository
import com.crm.shared.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactFormViewModel(
    private val contactRepo: ContactRepository,
    private val companyRepo: CompanyRepository,
    private val editId: Long?,
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()
    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()
    private val _phone = MutableStateFlow("")
    val phone = _phone.asStateFlow()
    private val _notes = MutableStateFlow("")
    val notes = _notes.asStateFlow()
    private val _companyId = MutableStateFlow<Long?>(null)
    val companyId = _companyId.asStateFlow()
    private val _companies = MutableStateFlow<List<Company>>(emptyList())
    val companies = _companies.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()
    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    val isEdit get() = editId != null

    init { loadData() }

    private fun loadData() {
        viewModelScope.launch {
            try {
                companyRepo.getCompanies().collect { _companies.value = it }
            } catch (_: Exception) {}
        }
        viewModelScope.launch {
            try {
                if (editId != null) {
                    val c = contactRepo.getContact(editId)
                    _name.value = c.name
                    _email.value = c.email
                    _phone.value = c.phone
                    _notes.value = c.notes
                    _companyId.value = c.companyId
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun onNameChange(v: String) { _name.value = v }
    fun onEmailChange(v: String) { _email.value = v }
    fun onPhoneChange(v: String) { _phone.value = v }
    fun onNotesChange(v: String) { _notes.value = v }
    fun onCompanyChange(id: Long?) { _companyId.value = id }

    fun save() {
        if (_name.value.isBlank()) { _error.value = "Name is required"; return }
        viewModelScope.launch {
            _saving.value = true; _error.value = null
            try {
                val contact = Contact(
                    name = _name.value.trim(), email = _email.value.trim(),
                    phone = _phone.value.trim(), notes = _notes.value.trim(),
                    companyId = _companyId.value,
                )
                if (editId != null) contactRepo.update(editId, contact) else contactRepo.create(contact)
                _saved.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to save"
            } finally { _saving.value = false }
        }
    }
}
