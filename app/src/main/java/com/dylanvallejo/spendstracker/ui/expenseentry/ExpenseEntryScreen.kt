package com.dylanvallejo.spendstracker.ui.expenseentry

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dylanvallejo.spendstracker.domain.model.Currencies
import com.dylanvallejo.spendstracker.domain.model.ExpenseCategories
import com.dylanvallejo.spendstracker.ui.common.CurrencyFlag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEntryScreen(
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: ExpenseEntryViewModel = viewModel(factory = ExpenseEntryViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.captureLocation()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (state.id == null) "Nuevo gasto" else "Editar gasto") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.amount,
                onValueChange = viewModel::onAmountChange,
                label = { Text("Monto") },
                modifier = Modifier.fillMaxWidth()
            )

            CurrencyDropdown(
                selected = state.currencyCode,
                onSelected = viewModel::onCurrencyChange
            )

            Text("Categoría")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExpenseCategories.ALL) { category ->
                    FilterChip(
                        selected = category == state.category,
                        onClick = { viewModel.onCategoryChange(category) },
                        label = { Text(category) }
                    )
                }
            }

            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Descripción (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            LocationSection(
                state = state,
                onRequestLocation = {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                },
                onClearLocation = viewModel::clearLocation
            )

            Button(onClick = viewModel::save, enabled = state.isValid) {
                Text("Guardar")
            }
        }
    }
}

@Composable
private fun LocationSection(
    state: ExpenseEntryUiState,
    onRequestLocation: () -> Unit,
    onClearLocation: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Ubicación (opcional)", style = MaterialTheme.typography.titleMedium)

        if (state.latitude != null && state.longitude != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null)
                Text("%.4f, %.4f".format(state.latitude, state.longitude))
            }
            TextButton(onClick = onClearLocation) { Text("Quitar ubicación") }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onRequestLocation, enabled = !state.isLocating) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null)
                    Text("Usar mi ubicación")
                }
                if (state.isLocating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                }
            }
        }

        state.locationMessage?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyDropdown(selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("Moneda") },
            leadingIcon = { CurrencyFlag(currencyCode = selected) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Currencies.SUPPORTED.forEach { code ->
                DropdownMenuItem(
                    text = { Text(code) },
                    leadingIcon = { CurrencyFlag(currencyCode = code) },
                    onClick = {
                        onSelected(code)
                        expanded = false
                    }
                )
            }
        }
    }
}
