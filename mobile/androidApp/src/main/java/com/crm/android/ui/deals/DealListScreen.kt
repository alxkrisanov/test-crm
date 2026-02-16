package com.crm.android.ui.deals

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crm.android.ui.common.*
import com.crm.shared.model.Deal
import com.crm.shared.model.DealStages
import org.koin.androidx.compose.koinViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealListScreen(
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: DealListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<Deal?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Deals Pipeline") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, "Add deal") }
        },
    ) { padding ->
        when (val s = state) {
            is UiState.Loading -> LoadingIndicator(Modifier.padding(padding))
            is UiState.Error -> ErrorView(s.message, onRetry = { viewModel.load() }, modifier = Modifier.padding(padding))
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    EmptyState("No deals yet", Modifier.padding(padding))
                } else {
                    PipelineView(
                        deals = s.data,
                        onEdit = onEdit,
                        onDelete = { deleteTarget = it },
                        modifier = Modifier.padding(padding),
                    )
                }
            }
        }
    }

    deleteTarget?.let { deal ->
        ConfirmDeleteDialog(
            title = deal.title,
            onConfirm = { viewModel.delete(deal.id); deleteTarget = null },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun PipelineView(
    deals: List<Deal>,
    onEdit: (Long) -> Unit,
    onDelete: (Deal) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dealsByStage = deals.groupBy { it.stage }
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    Row(
        modifier = modifier.fillMaxSize().horizontalScroll(rememberScrollState()).padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DealStages.all.forEach { stage ->
            val stageDeals = dealsByStage[stage] ?: emptyList()
            Column(modifier = Modifier.width(280.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(DealStages.label(stage), fontWeight = FontWeight.Bold)
                        Text("${stageDeals.size}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(stageDeals, key = { it.id }) { deal ->
                        DealCard(deal, currencyFormat, onClick = { onEdit(deal.id) }, onDelete = { onDelete(deal) })
                    }
                }
            }
        }
    }
}

@Composable
private fun DealCard(deal: Deal, currencyFormat: NumberFormat, onClick: () -> Unit, onDelete: () -> Unit) {
    ElevatedCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(deal.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                currencyFormat.format(deal.value),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
            deal.company?.let {
                Text(it.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
