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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
) {
    val totals by viewModel.totalsByCurrency.collectAsState()
    val ratesState by viewModel.ratesUiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Resumen") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Gastos por moneda", style = MaterialTheme.typography.titleMedium)
            }
            if (totals.isEmpty()) {
                item { Text("Registra gastos para ver tu resumen aquí.") }
            } else {
                items(totals, key = { it.currencyCode }) { total ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(total.currencyCode, style = MaterialTheme.typography.titleMedium)
                            Text("Total: ${total.total}")
                        }
                    }
                }
            }

            item {
                Text("Tasas de cambio (base USD)", style = MaterialTheme.typography.titleMedium)
            }
            item {
                RatesSection(state = ratesState, onRetry = viewModel::loadRates)
            }
        }
    }
}

@Composable
private fun RatesSection(state: RatesUiState, onRetry: () -> Unit) {
    when (state) {
        is RatesUiState.Loading -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is RatesUiState.Error -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Reintentar") }
            }
        }

        is RatesUiState.Success -> {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.rates.take(10).forEach { (currency, rate) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(currency)
                        Text(rate.toString())
                    }
                }
            }
        }
    }
}
