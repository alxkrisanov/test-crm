package com.crm.android.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(
    id: Long?,
    onBack: () -> Unit,
    viewModel: TaskFormViewModel = koinViewModel { parametersOf(id) },
) {
    val title by viewModel.title.collectAsStateWithLifecycle()
    val description by viewModel.description.collectAsStateWithLifecycle()
    val dueDate by viewModel.dueDate.collectAsStateWithLifecycle()
    val completed by viewModel.completed.collectAsStateWithLifecycle()
    val contactId by viewModel.contactId.collectAsStateWithLifecycle()
    val dealId by viewModel.dealId.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val deals by viewModel.deals.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    LaunchedEffect(saved) { if (saved) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEdit) "Edit Task" else "New Task") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            )
        },
    ) { padding ->
        if (loading) {
            com.crm.android.ui.common.LoadingIndicator(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(value = title, onValueChange = viewModel::onTitleChange, label = { Text("Title *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = description, onValueChange = viewModel::onDescriptionChange, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            OutlinedTextField(value = dueDate, onValueChange = viewModel::onDueDateChange, label = { Text("Due Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = completed, onCheckedChange = viewModel::onCompletedChange)
                Text("Completed")
            }

            // Contact dropdown
            var contactExpanded by remember { mutableStateOf(false) }
            val selectedContact = contacts.find { it.id == contactId }
            ExposedDropdownMenuBox(expanded = contactExpanded, onExpandedChange = { contactExpanded = it }) {
                OutlinedTextField(
                    value = selectedContact?.name ?: "None", onValueChange = {}, readOnly = true,
                    label = { Text("Contact") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(contactExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = contactExpanded, onDismissRequest = { contactExpanded = false }) {
                    DropdownMenuItem(text = { Text("None") }, onClick = { viewModel.onContactChange(null); contactExpanded = false })
                    contacts.forEach { c ->
                        DropdownMenuItem(text = { Text(c.name) }, onClick = { viewModel.onContactChange(c.id); contactExpanded = false })
                    }
                }
            }

            // Deal dropdown
            var dealExpanded by remember { mutableStateOf(false) }
            val selectedDeal = deals.find { it.id == dealId }
            ExposedDropdownMenuBox(expanded = dealExpanded, onExpandedChange = { dealExpanded = it }) {
                OutlinedTextField(
                    value = selectedDeal?.title ?: "None", onValueChange = {}, readOnly = true,
                    label = { Text("Deal") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dealExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = dealExpanded, onDismissRequest = { dealExpanded = false }) {
                    DropdownMenuItem(text = { Text("None") }, onClick = { viewModel.onDealChange(null); dealExpanded = false })
                    deals.forEach { d ->
                        DropdownMenuItem(text = { Text(d.title) }, onClick = { viewModel.onDealChange(d.id); dealExpanded = false })
                    }
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth(), enabled = !saving) {
                if (saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (viewModel.isEdit) "Update" else "Create")
            }
        }
    }
}
