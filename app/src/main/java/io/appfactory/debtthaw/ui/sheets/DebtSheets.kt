package io.appfactory.debtthaw.ui.sheets

import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.R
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
    val context = LocalContext.current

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
                text =
                stringResource(
                    if (existing == null) R.string.sheet_add_debt_title else R.string.sheet_edit_debt_title,
                ),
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
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val input = DebtFormInput(existing, name, category, balanceText, aprText, minPaymentText)
                        validateAndBuildDebt(context, input).onSuccess(onSave).onFailure { errorText = it.message }
                    },
                    modifier = Modifier.weight(1f).testTag("btn_save_debt"),
                ) {
                    Text(stringResource(R.string.action_save_debt))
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
                label = { Text(stringResource(cat.labelRes), maxLines = 1) },
                modifier = Modifier.testTag("chip_category_${cat.name.lowercase()}"),
            )
        }
    }
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.label_account_name_hint)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_debt_name"),
    )
    OutlinedTextField(
        value = balanceText,
        onValueChange = onBalanceChange,
        label = { Text(stringResource(R.string.label_current_balance_dollars)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_debt_balance"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = aprText,
            onValueChange = onAprChange,
            label = { Text(stringResource(R.string.label_apr_percent)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_debt_apr"),
        )
        OutlinedTextField(
            value = minPaymentText,
            onValueChange = onMinPaymentChange,
            label = { Text(stringResource(R.string.label_min_payment_dollars)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_debt_min_payment"),
        )
    }
}

private fun validateAndBuildDebt(context: Context, input: DebtFormInput): Result<DebtItem> {
    val bal = CurrencyFormat.parseDollarsToCents(input.balanceText)
    val apr = CurrencyFormat.parseAprToBasisPoints(input.aprText)
    val min = CurrencyFormat.parseDollarsToCents(input.minPaymentText)
    return when {
        input.name.isBlank() -> Result.failure(IllegalArgumentException(context.getString(R.string.err_debt_name)))
        bal == null || bal <= 0L ->
            Result.failure(IllegalArgumentException(context.getString(R.string.err_debt_balance)))
        apr == null -> Result.failure(IllegalArgumentException(context.getString(R.string.err_debt_apr)))
        min == null || min <= 0L ->
            Result.failure(IllegalArgumentException(context.getString(R.string.err_debt_min_payment)))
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
    val context = LocalContext.current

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
                    errorText = context.getString(R.string.err_payment_amount)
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
        Text(stringResource(R.string.sheet_log_payment_title, debt.name), style = MaterialTheme.typography.titleLarge)
        Text(
            text =
            stringResource(
                R.string.sheet_current_balance_value,
                CurrencyFormat.formatCents(debt.currentBalanceCents),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = amountText,
            onValueChange = onAmountChange,
            label = { Text(stringResource(R.string.label_payment_amount_dollars)) },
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
                text = stringResource(R.string.label_mark_extra_principal),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Switch(
                checked = isExtra,
                onCheckedChange = onExtraChange,
                modifier = Modifier.testTag("switch_payment_extra"),
            )
        }
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(R.string.label_note_optional)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_payment_note"),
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
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).testTag("btn_cancel_payment")) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(onClick = onConfirmClick, modifier = Modifier.weight(1f).testTag("btn_confirm_payment")) {
                Text(stringResource(R.string.action_confirm))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AddWindfallSheet(onDismiss: () -> Unit, onSave: (WindfallEvent) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultLabel = stringResource(R.string.default_windfall_label)
    var label by rememberSaveable { mutableStateOf(defaultLabel) }
    var amountText by rememberSaveable { mutableStateOf("1000") }
    var monthText by rememberSaveable { mutableStateOf("3") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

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
                val month = monthText.trim().toIntOrNull()
                when {
                    label.isBlank() -> errorText = context.getString(R.string.err_windfall_label)
                    cents <= 0L -> errorText = context.getString(R.string.err_windfall_amount)
                    month == null || month !in 1..360 -> errorText = context.getString(R.string.err_windfall_month)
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
        Text(stringResource(R.string.sheet_add_windfall_title), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = label,
            onValueChange = onLabelChange,
            label = { Text(stringResource(R.string.label_windfall_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_windfall_label"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = amountText,
                onValueChange = onAmountChange,
                label = { Text(stringResource(R.string.label_amount_dollars)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_windfall_amount"),
            )
            OutlinedTextField(
                value = monthText,
                onValueChange = onMonthChange,
                label = { Text(stringResource(R.string.label_in_month_num)) },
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
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).testTag("btn_cancel_windfall")) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(onClick = onSaveClick, modifier = Modifier.weight(1f).testTag("btn_save_windfall")) {
                Text(stringResource(R.string.action_add_windfall))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
