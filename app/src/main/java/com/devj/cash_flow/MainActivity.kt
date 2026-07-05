package com.devj.cash_flow

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.devj.cash_flow.model.CashFloViewModel
import com.devj.cash_flow.ui.theme.CashflowTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: CashFloViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = CashFloViewModel()
        viewModel.setupDatabase(applicationContext)

        setContent {
            CashflowTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            CashFlow(
                                viewModel = viewModel,
                                onViewEntries = {
                                    navController.navigate("details")
                                }
                            )
                        }
                        composable("details") {
                            LaunchDetailsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CashFlow(
    viewModel: CashFloViewModel,
    modifier: Modifier = Modifier,
    onViewEntries: () -> Unit = {}
) {
    val context = LocalContext.current
    val insertSuccessMessage = stringResource(R.string.insert_success)

    Column(modifier = modifier) {
        Text(
            modifier = Modifier.padding(8.dp),
            text = stringResource(R.string.label_type)
        )

        MovementType(
            selectedType = viewModel.type,
            onTypeChange = { viewModel.onTypeChange(it) }
        )

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            value = viewModel.valueText,
            onValueChange = { viewModel.onValueChange(it) },
            label = { Text(stringResource(R.string.label_amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        DateField(
            selectedDate = viewModel.dateSelected,
            onDateChange = { viewModel.onDateSelectedChange(it) }
        )

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            value = viewModel.descriptionText,
            onValueChange = { viewModel.onDescriptionTextChange(it) },
            label = { Text(stringResource(R.string.label_description)) },
            placeholder = { Text(stringResource(R.string.placeholder_description)) },
            minLines = 3,
            maxLines = 5
        )

        Footer(
            onViewEntries = onViewEntries,
            onInsert = {
                viewModel.insertEntry()
                Toast.makeText(
                    context,
                    insertSuccessMessage,
                    Toast.LENGTH_LONG
                ).show()
            },
            isInsertEnabled = viewModel.isFormValid
        )
    }
}

@Composable
fun MovementType(
    selectedType: String,
    onTypeChange: (String) -> Unit
) {
    val income = stringResource(R.string.income)
    val expense = stringResource(R.string.expense)
    val options = listOf(income, expense)
    Row {
        options.forEach { option ->
            Column(
                modifier = Modifier
                    .selectable(
                        selected = selectedType == option,
                        onClick = { onTypeChange(option) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 4.dp)
            ) {
                RadioButton(
                    selected = selectedType == option,
                    onClick = { onTypeChange(option) }
                )
                Text(
                    text = option,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    selectedDate: String,
    onDateChange: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { showDatePicker = true }
    ) {
        OutlinedTextField(
            value = selectedDate,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            label = { Text(stringResource(R.string.label_date)) },
            placeholder = { Text(stringResource(R.string.placeholder_select_date)) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            onDateChange(formatDate(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.btn_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

fun formatDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
    return formatter.format(Date(millis))
}

@Composable
fun Footer(
    onViewEntries: () -> Unit = {},
    onInsert: () -> Unit = {},
    isInsertEnabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            modifier = Modifier.weight(1f),
            enabled = isInsertEnabled,
            onClick = onInsert
        ) {
            Text(stringResource(R.string.btn_save))
        }
        Button(
            modifier = Modifier.weight(1f),
            onClick = onViewEntries
        ) {
            Text(stringResource(R.string.btn_view_entries))
        }
    }
}

data class Entry(
    val type: String,
    val amount: String,
    val date: String,
    val description: String
)

@Composable
fun LaunchDetailsScreen(
    viewModel: CashFloViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    val entries = remember { viewModel.getAllEntries() }
    val cashBalance = viewModel.calculateCashBalance(entries)
    val formattedBalance = NumberFormat
        .getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        .format(cashBalance)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.entries_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.cash_balance, formattedBalance),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (entries.isEmpty()) {
            Text(
                text = stringResource(R.string.no_entries),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            entries.forEach { entry ->
                EntryCard(entry = entry)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}

@Composable
fun EntryCard(entry: Entry) {
    val income = stringResource(R.string.income)
    val amountColor = if (entry.type == income) {
        Color(0xFF2E7D32)
    } else {
        Color(0xFFC62828)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = entry.type,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.entry_amount, entry.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.entry_date, entry.date),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.entry_description, entry.description),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CashFlowPreview() {
    CashflowTheme {
        CashFlow(viewModel = CashFloViewModel())
    }
}

@Preview(showBackground = true)
@Composable
fun LaunchDetailsScreenPreview() {
    CashflowTheme {
        LaunchDetailsScreen(viewModel = CashFloViewModel())
    }
}
