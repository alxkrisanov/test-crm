package com.crm.android.ui.contacts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormScreen(
    id: Long?,
    onBack: () -> Unit,
    viewModel: ContactFormViewModel = koinViewModel { parametersOf(id) },
) {
    val name by viewModel.name.collectAsStateWithLifecycle()
    val email by viewModel.email.collectAsStateWithLifecycle()
    val phone by viewModel.phone.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val companyId by viewModel.companyId.collectAsStateWithLifecycle()
    val companies by viewModel.companies.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    LaunchedEffect(saved) { if (saved) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEdit) "Edit Contact" else "New Contact") },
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
            OutlinedTextField(value = name, onValueChange = viewModel::onNameChange, label = { Text("Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = email, onValueChange = viewModel::onEmailChange, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = phone, onValueChange = viewModel::onPhoneChange, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

            // Company dropdown
            var companyExpanded by remember { mutableStateOf(false) }
            val selectedCompany = companies.find { it.id == companyId }
            ExposedDropdownMenuBox(expanded = companyExpanded, onExpandedChange = { companyExpanded = it }) {
                OutlinedTextField(
                    value = selectedCompany?.name ?: "None",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Company") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(companyExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = companyExpanded, onDismissRequest = { companyExpanded = false }) {
                    DropdownMenuItem(text = { Text("None") }, onClick = { viewModel.onCompanyChange(null); companyExpanded = false })
                    companies.forEach { company ->
                        DropdownMenuItem(
                            text = { Text(company.name) },
                            onClick = { viewModel.onCompanyChange(company.id); companyExpanded = false },
                        )
                    }
                }
            }

            OutlinedTextField(value = notes, onValueChange = viewModel::onNotesChange, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth(), enabled = !saving) {
                if (saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (viewModel.isEdit) "Update" else "Create")
            }
        }
    }
}
