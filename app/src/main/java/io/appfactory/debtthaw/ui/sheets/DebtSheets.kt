package io.appfactory.debtthaw.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.WindfallEvent
import java.util.Locale

private data class DebtFormInput(
    val existing: DebtItem?,
    val name: String,
    val category: DebtCategory,
    val balanceText: String,
    val aprText: String,
    val minPaymentText: String,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AddEditDebtSheet(existing: DebtItem?, onDismiss: () -> Unit, onSave: (DebtItem) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var category by rememberSaveable(existing?.id) { mutableStateOf(existing?.category ?: DebtCategory.CREDIT_CARD) }
    var balanceText by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.let { "%.2f".format(Locale.US, it.currentBalanceCents / 100.0) }.orEmpty())
    }
    var aprText by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.let { "%.2f".format(Locale.US, it.aprBasisPoints / 100.0) }.orEmpty())
    }
    var minPaymentText by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.let { "%.2f".format(Locale.US, it.minimumPaymentCents / 100.0) }.orEmpty())
    }
    var errorText by rememberSaveable(existing?.id) { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (existing == null) "Add Debt Account" else "Edit Debt Account",
                style = MaterialTheme.typography.titleLarge,
            )
            DebtFormFields(
                name = name,
                category = category,
                balanceText = balanceText,
                aprText = aprText,
                minPaymentText = minPaymentText,
                onNameChange = { name = it },
                onCategoryChange = { category = it },
                onBalanceChange = { balanceText = it },
                onAprChange = { aprText = it },
                onMinPaymentChange = { minPaymentText = it },
            )
            if (errorText != null) {
                Text(
                    text = errorText.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.testTag("txt_debt_error"),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).testTag("btn_cancel_debt")) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val input = DebtFormInput(existing, name, category, balanceText, aprText, minPaymentText)
                        validateAndBuildDebt(input).onSuccess(onSave).onFailure { errorText = it.message }
                    },
                    modifier = Modifier.weight(1f).testTag("btn_save_debt"),
                ) {
                    Text("Save Debt")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DebtFormFields(
    name: String,
    category: DebtCategory,
    balanceText: String,
    aprText: String,
    minPaymentText: String,
    onNameChange: (String) -> Unit,
    onCategoryChange: (DebtCategory) -> Unit,
    onBalanceChange: (String) -> Unit,
    onAprChange: (String) -> Unit,
    onMinPaymentChange: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(DebtCategory.entries) { cat ->
            FilterChip(
                selected = category == cat,
                onClick = { onCategoryChange(cat) },
                label = { Text(cat.displayName, maxLines = 1) },
            )
        }
    }
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text("Account Name (e.g. Visa Platinum)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_debt_name"),
    )
    OutlinedTextField(
        value = balanceText,
        onValueChange = onBalanceChange,
        label = { Text("Current Balance ($)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_debt_balance"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = aprText,
            onValueChange = onAprChange,
            label = { Text("APR (%)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_debt_apr"),
        )
        OutlinedTextField(
            value = minPaymentText,
            onValueChange = onMinPaymentChange,
            label = { Text("Min Payment ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_debt_min_payment"),
        )
    }
}

private fun validateAndBuildDebt(input: DebtFormInput): Result<DebtItem> {
    val bal = CurrencyFormat.parseDollarsToCents(input.balanceText)
    val apr = CurrencyFormat.parseAprToBasisPoints(input.aprText)
    val min = CurrencyFormat.parseDollarsToCents(input.minPaymentText)
    return when {
        input.name.isBlank() -> Result.failure(IllegalArgumentException("Enter an account name."))
        bal == null || bal <= 0L -> Result.failure(IllegalArgumentException("Enter a valid positive balance."))
        apr == null -> Result.failure(IllegalArgumentException("Enter APR between 0% and 100%."))
        min == null || min <= 0L ->
            Result.failure(IllegalArgumentException("Enter a valid minimum monthly payment."))
        else -> {
            val existing = input.existing
            Result.success(
                DebtItem(
                    id = existing?.id ?: 0L,
                    name = input.name.trim(),
                    category = input.category,
                    originalBalanceCents = maxOf(existing?.originalBalanceCents ?: bal, bal),
                    currentBalanceCents = bal,
                    aprBasisPoints = apr,
                    minimumPaymentCents = min,
                    dueDayOfMonth = existing?.dueDayOfMonth ?: 15,
                    customOrder = existing?.customOrder ?: 0,
                    biweeklyEnabled = existing?.biweeklyEnabled ?: input.category.supportsBiweeklyDefault,
                    notes = existing?.notes.orEmpty(),
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun LogPaymentSheet(
    debt: DebtItem,
    onDismiss: () -> Unit,
    onConfirm: (amountCents: Long, isExtra: Boolean, note: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by rememberSaveable(debt.id) {
        mutableStateOf("%.2f".format(Locale.US, minOf(debt.minimumPaymentCents, debt.currentBalanceCents) / 100.0))
    }
    var isExtra by rememberSaveable(debt.id) { mutableStateOf(false) }
    var note by rememberSaveable(debt.id) { mutableStateOf("") }
    var errorText by rememberSaveable(debt.id) { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        LogPaymentSheetContent(
            debt = debt,
            amountText = amountText,
            isExtra = isExtra,
            note = note,
            errorText = errorText,
            onAmountChange = {
                amountText = it
                errorText = null
            },
            onExtraChange = { isExtra = it },
            onNoteChange = { note = it },
            onDismiss = onDismiss,
            onConfirmClick = {
                val cents = CurrencyFormat.parseDollarsToCents(amountText)
                if (cents != null && cents > 0L) {
                    onConfirm(cents, isExtra, note)
                } else {
                    errorText = "Enter a valid positive payment amount."
                }
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LogPaymentSheetContent(
    debt: DebtItem,
    amountText: String,
    isExtra: Boolean,
    note: String,
    errorText: String?,
    onAmountChange: (String) -> Unit,
    onExtraChange: (Boolean) -> Unit,
    onNoteChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .semantics { testTagsAsResourceId = true }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Log Payment — ${debt.name}", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Current Balance: ${CurrencyFormat.formatCents(debt.currentBalanceCents)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = amountText,
            onValueChange = onAmountChange,
            label = { Text("Payment Amount ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_payment_amount"),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Mark as Extra Principal Payment",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Switch(checked = isExtra, onCheckedChange = onExtraChange)
        }
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text("Note (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.testTag("txt_payment_error"),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = onConfirmClick, modifier = Modifier.weight(1f).testTag("btn_confirm_payment")) {
                Text("Confirm")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AddWindfallSheet(onDismiss: () -> Unit, onSave: (WindfallEvent) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var label by rememberSaveable { mutableStateOf("Tax Refund") }
    var amountText by rememberSaveable { mutableStateOf("1000") }
    var monthText by rememberSaveable { mutableStateOf("3") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        AddWindfallSheetContent(
            label = label,
            amountText = amountText,
            monthText = monthText,
            errorText = errorText,
            onLabelChange = {
                label = it
                errorText = null
            },
            onAmountChange = {
                amountText = it
                errorText = null
            },
            onMonthChange = {
                monthText = it
                errorText = null
            },
            onDismiss = onDismiss,
            onSaveClick = {
                val cents = CurrencyFormat.parseDollarsToCents(amountText) ?: 0L
                val month = monthText.trim().toIntOrNull()?.coerceIn(1, 360) ?: 0
                when {
                    label.isBlank() -> errorText = "Enter a label for this windfall."
                    cents <= 0L -> errorText = "Enter a valid positive windfall amount."
                    month <= 0 -> errorText = "Enter a target month between 1 and 360."
                    else -> {
                        val wf = WindfallEvent(label = label.trim(), amountCents = cents, monthOffset = month)
                        onSave(wf)
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AddWindfallSheetContent(
    label: String,
    amountText: String,
    monthText: String,
    errorText: String?,
    onLabelChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onMonthChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSaveClick: () -> Unit,
) {
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .semantics { testTagsAsResourceId = true }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Schedule Lump-Sum Windfall", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = label,
            onValueChange = onLabelChange,
            label = { Text("Label (e.g. Tax Refund, Bonus)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_windfall_label"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = amountText,
                onValueChange = onAmountChange,
                label = { Text("Amount ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_windfall_amount"),
            )
            OutlinedTextField(
                value = monthText,
                onValueChange = onMonthChange,
                label = { Text("In Month #") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_windfall_month"),
            )
        }
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.testTag("txt_windfall_error"),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = onSaveClick, modifier = Modifier.weight(1f).testTag("btn_save_windfall")) {
                Text("Add Windfall")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
