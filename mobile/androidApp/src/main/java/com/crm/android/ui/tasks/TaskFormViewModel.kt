package com.crm.android.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.shared.model.Contact
import com.crm.shared.model.Deal
import com.crm.shared.model.Task
import com.crm.shared.repository.ContactRepository
import com.crm.shared.repository.DealRepository
import com.crm.shared.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskFormViewModel(
    private val taskRepo: TaskRepository,
    private val contactRepo: ContactRepository,
    private val dealRepo: DealRepository,
    private val editId: Long?,
) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()
    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()
    private val _dueDate = MutableStateFlow("")
    val dueDate = _dueDate.asStateFlow()
    private val _completed = MutableStateFlow(false)
    val completed = _completed.asStateFlow()
    private val _contactId = MutableStateFlow<Long?>(null)
    val contactId = _contactId.asStateFlow()
    private val _dealId = MutableStateFlow<Long?>(null)
    val dealId = _dealId.asStateFlow()

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()
    private val _deals = MutableStateFlow<List<Deal>>(emptyList())
    val deals = _deals.asStateFlow()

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
            try { contactRepo.getContacts().collect { _contacts.value = it } } catch (_: Exception) {}
        }
        viewModelScope.launch {
            try { dealRepo.getDeals().collect { _deals.value = it } } catch (_: Exception) {}
        }
        viewModelScope.launch {
            try {
                if (editId != null) {
                    val t = taskRepo.getTask(editId)
                    _title.value = t.title
                    _description.value = t.description
                    _dueDate.value = t.dueDate ?: ""
                    _completed.value = t.completed
                    _contactId.value = t.contactId
                    _dealId.value = t.dealId
                }
            } catch (e: Exception) { _error.value = e.message }
            finally { _loading.value = false }
        }
    }

    fun onTitleChange(v: String) { _title.value = v }
    fun onDescriptionChange(v: String) { _description.value = v }
    fun onDueDateChange(v: String) { _dueDate.value = v }
    fun onCompletedChange(v: Boolean) { _completed.value = v }
    fun onContactChange(id: Long?) { _contactId.value = id }
    fun onDealChange(id: Long?) { _dealId.value = id }

    fun save() {
        if (_title.value.isBlank()) { _error.value = "Title is required"; return }
        viewModelScope.launch {
            _saving.value = true; _error.value = null
            try {
                val task = Task(
                    title = _title.value.trim(),
                    description = _description.value.trim(),
                    dueDate = _dueDate.value.trim().ifBlank { null },
                    completed = _completed.value,
                    contactId = _contactId.value,
                    dealId = _dealId.value,
                )
                if (editId != null) taskRepo.update(editId, task) else taskRepo.create(task)
                _saved.value = true
            } catch (e: Exception) { _error.value = e.message ?: "Failed to save" }
            finally { _saving.value = false }
        }
    }
}
