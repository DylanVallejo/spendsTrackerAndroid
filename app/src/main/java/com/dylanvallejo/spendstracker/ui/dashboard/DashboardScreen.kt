package com.dylanvallejo.spendstracker.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dylanvallejo.spendstracker.ui.common.CurrencyFlag
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Resumen") }) }
    ) { padding ->
        when (state) {
            is DashboardUiState.Loading -> LoadingContent(Modifier.padding(padding))
            is DashboardUiState.Error -> ErrorContent(
                message = (state as DashboardUiState.Error).message,
                onRetry = viewModel::retry,
                modifier = Modifier.padding(padding)
            )

            is DashboardUiState.Success -> SuccessContent(
                state = state as DashboardUiState.Success,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text("Cargando tasas de cambio...")
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun SuccessContent(state: DashboardUiState.Success, modifier: Modifier = Modifier) {
    if (state.byCurrency.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Registra gastos para ver tu resumen aquí.")
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total en ${state.reportCurrency}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "%.2f %s".format(state.totalConverted, state.reportCurrency),
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (state.isStale) {
                        Text(
                            text = "Tasa desactualizada, mostrando la última guardada (${formatDate(state.lastUpdated)})",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "Actualizado: ${formatDate(state.lastUpdated)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        item { Text("Gastos por moneda", style = MaterialTheme.typography.titleMedium) }

        items(state.byCurrency, key = { it.currencyCode }) { currencyTotal ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CurrencyFlag(currencyCode = currencyTotal.currencyCode)
                        Text(currencyTotal.currencyCode)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${currencyTotal.total} ${currencyTotal.currencyCode}")
                        currencyTotal.convertedTotal?.let {
                            Text(
                                "%.2f %s".format(it, state.reportCurrency),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatDate(epochMillis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}
