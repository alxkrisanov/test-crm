package com.crm.android.ui.deals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.shared.model.Company
import com.crm.shared.model.Contact
import com.crm.shared.model.Deal
import com.crm.shared.repository.CompanyRepository
import com.crm.shared.repository.ContactRepository
import com.crm.shared.repository.DealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DealFormViewModel(
    private val dealRepo: DealRepository,
    private val companyRepo: CompanyRepository,
    private val contactRepo: ContactRepository,
    private val editId: Long?,
) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()
    private val _value = MutableStateFlow("")
    val value = _value.asStateFlow()
    private val _currency = MutableStateFlow("USD")
    val currency = _currency.asStateFlow()
    private val _stage = MutableStateFlow("lead")
    val stage = _stage.asStateFlow()
    private val _companyId = MutableStateFlow<Long?>(null)
    val companyId = _companyId.asStateFlow()
    private val _contactId = MutableStateFlow<Long?>(null)
    val contactId = _contactId.asStateFlow()
    private val _expectedCloseDate = MutableStateFlow("")
    val expectedCloseDate = _expectedCloseDate.asStateFlow()

    private val _companies = MutableStateFlow<List<Company>>(emptyList())
    val companies = _companies.asStateFlow()
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()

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
            try { companyRepo.getCompanies().collect { _companies.value = it } } catch (_: Exception) {}
        }
        viewModelScope.launch {
            try { contactRepo.getContacts().collect { _contacts.value = it } } catch (_: Exception) {}
        }
        viewModelScope.launch {
            try {
                if (editId != null) {
                    val d = dealRepo.getDeal(editId)
                    _title.value = d.title
                    _value.value = if (d.value > 0) d.value.toString() else ""
                    _currency.value = d.currency
                    _stage.value = d.stage
                    _companyId.value = d.companyId
                    _contactId.value = d.contactId
                    _expectedCloseDate.value = d.expectedCloseDate ?: ""
                }
            } catch (e: Exception) { _error.value = e.message }
            finally { _loading.value = false }
        }
    }

    fun onTitleChange(v: String) { _title.value = v }
    fun onValueChange(v: String) { _value.value = v }
    fun onCurrencyChange(v: String) { _currency.value = v }
    fun onStageChange(v: String) { _stage.value = v }
    fun onCompanyChange(id: Long?) { _companyId.value = id }
    fun onContactChange(id: Long?) { _contactId.value = id }
    fun onExpectedCloseDateChange(v: String) { _expectedCloseDate.value = v }

    fun save() {
        if (_title.value.isBlank()) { _error.value = "Title is required"; return }
        viewModelScope.launch {
            _saving.value = true; _error.value = null
            try {
                val deal = Deal(
                    title = _title.value.trim(),
                    value = _value.value.toDoubleOrNull() ?: 0.0,
                    currency = _currency.value.trim().ifBlank { "USD" },
                    stage = _stage.value,
                    companyId = _companyId.value,
                    contactId = _contactId.value,
                    expectedCloseDate = _expectedCloseDate.value.trim().ifBlank { null },
                )
                if (editId != null) dealRepo.update(editId, deal) else dealRepo.create(deal)
                _saved.value = true
            } catch (e: Exception) { _error.value = e.message ?: "Failed to save" }
            finally { _saving.value = false }
        }
    }
}
