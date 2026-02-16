package com.crm.android.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crm.android.ui.common.UiState
import com.crm.shared.model.Task
import com.crm.shared.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class TaskFilter { ALL, OPEN, COMPLETED }

class TaskListViewModel(private val repo: TaskRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Task>>>(UiState.Loading)
    val state = _state.asStateFlow()
    private val _filter = MutableStateFlow(TaskFilter.ALL)
    val filter = _filter.asStateFlow()

    private var allTasks: List<Task> = emptyList()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                repo.getTasks().collect {
                    allTasks = it
                    applyFilter()
                }
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load tasks")
            }
        }
    }

    fun setFilter(f: TaskFilter) {
        _filter.value = f
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = when (_filter.value) {
            TaskFilter.ALL -> allTasks
            TaskFilter.OPEN -> allTasks.filter { !it.completed }
            TaskFilter.COMPLETED -> allTasks.filter { it.completed }
        }
        _state.value = UiState.Success(filtered)
    }

    fun toggleCompleted(task: Task) {
        viewModelScope.launch {
            try {
                repo.update(task.id, task.copy(completed = !task.completed))
                load()
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to update task")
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
