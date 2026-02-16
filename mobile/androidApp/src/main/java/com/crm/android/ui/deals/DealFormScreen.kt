package com.crm.android.ui.deals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crm.shared.model.DealStages
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealFormScreen(
    id: Long?,
    onBack: () -> Unit,
    viewModel: DealFormViewModel = koinViewModel { parametersOf(id) },
) {
    val title by viewModel.title.collectAsStateWithLifecycle()
    val value by viewModel.value.collectAsStateWithLifecycle()
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val stage by viewModel.stage.collectAsStateWithLifecycle()
    val companyId by viewModel.companyId.collectAsStateWithLifecycle()
    val contactId by viewModel.contactId.collectAsStateWithLifecycle()
    val expectedCloseDate by viewModel.expectedCloseDate.collectAsStateWithLifecycle()
    val companies by viewModel.companies.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    LaunchedEffect(saved) { if (saved) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEdit) "Edit Deal" else "New Deal") },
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

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = value, onValueChange = viewModel::onValueChange,
                    label = { Text("Value") }, modifier = Modifier.weight(1f), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = currency, onValueChange = viewModel::onCurrencyChange,
                    label = { Text("Currency") }, modifier = Modifier.width(100.dp), singleLine = true,
                )
            }

            // Stage dropdown
            var stageExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = stageExpanded, onExpandedChange = { stageExpanded = it }) {
                OutlinedTextField(
                    value = DealStages.label(stage), onValueChange = {}, readOnly = true,
                    label = { Text("Stage") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stageExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = stageExpanded, onDismissRequest = { stageExpanded = false }) {
                    DealStages.all.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(DealStages.label(s)) },
                            onClick = { viewModel.onStageChange(s); stageExpanded = false },
                        )
                    }
                }
            }

            // Company dropdown
            var companyExpanded by remember { mutableStateOf(false) }
            val selectedCompany = companies.find { it.id == companyId }
            ExposedDropdownMenuBox(expanded = companyExpanded, onExpandedChange = { companyExpanded = it }) {
                OutlinedTextField(
                    value = selectedCompany?.name ?: "None", onValueChange = {}, readOnly = true,
                    label = { Text("Company") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(companyExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = companyExpanded, onDismissRequest = { companyExpanded = false }) {
                    DropdownMenuItem(text = { Text("None") }, onClick = { viewModel.onCompanyChange(null); companyExpanded = false })
                    companies.forEach { c ->
                        DropdownMenuItem(text = { Text(c.name) }, onClick = { viewModel.onCompanyChange(c.id); companyExpanded = false })
                    }
                }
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

            OutlinedTextField(
                value = expectedCloseDate, onValueChange = viewModel::onExpectedCloseDateChange,
                label = { Text("Expected Close Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            )

            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth(), enabled = !saving) {
                if (saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (viewModel.isEdit) "Update" else "Create")
            }
        }
    }
}
