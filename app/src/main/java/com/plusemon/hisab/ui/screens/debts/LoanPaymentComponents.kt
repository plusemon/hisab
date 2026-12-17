package com.plusemon.hisab.ui.screens.debts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.plusemon.hisab.data.model.DebtType
import com.plusemon.hisab.data.model.LoanDebt
import com.plusemon.hisab.data.model.LoanRepayment
import com.plusemon.hisab.domain.util.Formatters
import com.plusemon.hisab.domain.util.Localization
import com.plusemon.hisab.ui.components.CurrencyAmountText
import com.plusemon.hisab.ui.theme.ExpenseRed
import com.plusemon.hisab.ui.theme.IncomeGreen
import com.plusemon.hisab.ui.viewmodel.AccountWithBalance
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanDateTimeSelector(
    timestamp: Long,
    onTimestampChange: (Long) -> Unit,
    accentColor: Color,
    isBangla: Boolean,
    label: String,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "loan_datetime"
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = timestamp)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtcMillis ->
                            val prevCal = Calendar.getInstance().apply { timeInMillis = timestamp }
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = selectedUtcMillis
                            }
                            val localCal = Calendar.getInstance().apply {
                                set(
                                    utcCal.get(Calendar.YEAR),
                                    utcCal.get(Calendar.MONTH),
                                    utcCal.get(Calendar.DAY_OF_MONTH),
                                    prevCal.get(Calendar.HOUR_OF_DAY),
                                    prevCal.get(Calendar.MINUTE),
                                    0
                                )
                                set(Calendar.MILLISECOND, 0)
                            }
                            onTimestampChange(localCal.timeInMillis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(if (isBangla) "ঠিক আছে" else "OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(Localization.getString(Localization.Key.CANCEL, isBangla))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val initCal = remember(timestamp) {
            Calendar.getInstance().apply { timeInMillis = timestamp }
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initCal.get(Calendar.HOUR_OF_DAY),
            initialMinute = initCal.get(Calendar.MINUTE),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = {
                Text(
                    text = if (isBangla) "সময় নির্বাচন করুন" else "Select Time",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updatedCal = Calendar.getInstance().apply {
                            timeInMillis = timestamp
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onTimestampChange(updatedCal.timeInMillis)
                        showTimePicker = false
                    }
                ) {
                    Text(if (isBangla) "ঠিক আছে" else "OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(Localization.getString(Localization.Key.CANCEL, isBangla))
                }
            }
        )
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_date_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = if (isBangla) "তারিখ নির্বাচন" else "Select Date",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = Formatters.formatDate(timestamp, isBangla),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedButton(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_time_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = if (isBangla) "সময় নির্বাচন" else "Select Time",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = Formatters.formatTime(timestamp, isBangla),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun RecordOnlyPaymentToggleCard(
    isRecordOnly: Boolean,
    onToggle: (Boolean) -> Unit,
    accentColor: Color,
    isBangla: Boolean,
    subtitle: String,
    infoText: String,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "payment_record_only"
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            onClick = { onToggle(!isRecordOnly) },
            shape = RoundedCornerShape(12.dp),
            color = if (isRecordOnly) {
                accentColor.copy(alpha = 0.08f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isRecordOnly) {
                    accentColor.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = if (isRecordOnly) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isBangla) "শুধু রেকর্ড (কোনো লেনদেন ছাড়া)" else "Record Only (No Transaction)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isRecordOnly) accentColor else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = isRecordOnly,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accentColor
                    ),
                    modifier = Modifier.testTag("${testTagPrefix}_switch")
                )
            }
        }

        AnimatedVisibility(
            visible = isRecordOnly,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = infoText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPaymentBottomSheet(
    debt: LoanDebt,
    accounts: List<AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String = "৳",
    onDismiss: () -> Unit,
    onConfirm: (accountId: Long, amount: Double, note: String, dateTimestamp: Long, isRecordOnly: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf(Formatters.formatNumber(debt.remainingAmount, false).replace(",", "")) }
    var selectedAccountId by remember {
        mutableStateOf(
            debt.accountId.takeIf { id -> accounts.any { it.account.id == id } }
                ?: accounts.firstOrNull()?.account?.id ?: 1L
        )
    }
    var dateTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var isRecordOnly by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    val isOwedToMe = debt.type == DebtType.OWED_TO_ME
    val accentColor = if (isOwedToMe) IncomeGreen else ExpenseRed

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .imePadding()
            .testTag("record_payment_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Localization.getString(Localization.Key.RECORD_PAYMENT, isBangla),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${debt.personName} • ${if (isOwedToMe) (if (isBangla) "পাওনা আদায়" else "Collection") else (if (isBangla) "দেনা পরিশোধ" else "Repayment")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("record_payment_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = if (isBangla) "বন্ধ করুন" else "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            RecordOnlyPaymentToggleCard(
                isRecordOnly = isRecordOnly,
                onToggle = { isRecordOnly = it },
                accentColor = accentColor,
                isBangla = isBangla,
                subtitle = if (isBangla) "অ্যাকাউন্ট ব্যালেন্স পরিবর্তন না করে পরিশোধ লিখুন" else "Save payment without creating a transaction",
                infoText = if (isBangla) "কোনো অ্যাকাউন্ট ব্যালেন্স বা লেনদেন তালিকায় পরিবর্তন হবে না।" else "No account balance or transaction ledger entry will be modified.",
                testTagPrefix = "record_payment_ro"
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(
                visible = !isRecordOnly && accounts.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isOwedToMe)
                            (if (isBangla) "কোন অ্যাকাউন্টে টাকা জমা হলো?" else "Deposit Account")
                        else
                            (if (isBangla) "কোন অ্যাকাউন্ট থেকে পরিশোধ করলেন?" else "Payment Account"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accounts, key = { it.account.id }) { accWithBal ->
                            val acc = accWithBal.account
                            FilterChip(
                                selected = selectedAccountId == acc.id,
                                onClick = { selectedAccountId = acc.id },
                                label = { Text("${acc.name} (${currencySymbol}${accWithBal.balance.toInt()})", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = accentColor
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            LoanDateTimeSelector(
                timestamp = dateTimestamp,
                onTimestampChange = { dateTimestamp = it },
                accentColor = accentColor,
                isBangla = isBangla,
                label = if (isBangla) "পরিশোধের তারিখ ও সময়" else "Payment Date & Time",
                testTagPrefix = "record_payment_dt"
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(Localization.getString(Localization.Key.AMOUNT, isBangla)) },
                prefix = {
                    Text(
                        text = "$currencySymbol ",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("record_payment_amount_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(Localization.getString(Localization.Key.NOTE, isBangla)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("record_payment_note_input")
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(Localization.getString(Localization.Key.CANCEL, isBangla))
                }

                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            val fallbackAccountId = if (selectedAccountId > 0L) {
                                selectedAccountId
                            } else {
                                accounts.firstOrNull()?.account?.id ?: debt.accountId
                            }
                            onConfirm(fallbackAccountId, amt, note.trim(), dateTimestamp, isRecordOnly)
                        }
                    },
                    enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IncomeGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("record_payment_save_btn")
                ) {
                    Text(
                        text = Localization.getString(Localization.Key.SAVE, isBangla),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun RecordPaymentDialog(
    debt: LoanDebt,
    accounts: List<AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (accountId: Long, amount: Double, note: String, dateTimestamp: Long, isRecordOnly: Boolean) -> Unit
) {
    RecordPaymentBottomSheet(
        debt = debt,
        accounts = accounts,
        isBangla = isBangla,
        currencySymbol = currencySymbol,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettleFullDebtDialog(
    debt: LoanDebt,
    accounts: List<AccountWithBalance>,
    currencySymbol: String,
    isBangla: Boolean,
    useBnDigits: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (accountId: Long, note: String, dateTimestamp: Long, isRecordOnly: Boolean) -> Unit
) {
    var selectedAccountId by remember {
        mutableStateOf(
            debt.accountId.takeIf { id -> accounts.any { it.account.id == id } }
                ?: accounts.firstOrNull()?.account?.id ?: 1L
        )
    }
    var dateTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var isRecordOnly by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf(if (isBangla) "সম্পূর্ণ পরিশোধ" else "Full settlement") }
    var isAccountDropdownExpanded by remember { mutableStateOf(false) }
    val accentColor = if (debt.type == DebtType.OWED_TO_ME) IncomeGreen else ExpenseRed

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("settle_full_debt_dialog"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(21.dp),
                        color = Color(0xFFDCFCE7),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBangla) "ধার সম্পূর্ণ শোধ করবেন?" else "Mark Debt as Settled?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = debt.personName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBangla) "পরিশোধের বাকি পরিমাণ:" else "Remaining Amount:",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        CurrencyAmountText(
                            amount = debt.remainingAmount,
                            currencySymbol = currencySymbol,
                            useBanglaDigits = useBnDigits,
                            hideBalances = false,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                RecordOnlyPaymentToggleCard(
                    isRecordOnly = isRecordOnly,
                    onToggle = { isRecordOnly = it },
                    accentColor = Color(0xFF15803D),
                    isBangla = isBangla,
                    subtitle = if (isBangla) "অ্যাকাউন্টে কোনো লেনদেন ছাড়াই শোধ করুন" else "Settle without creating an account transaction",
                    infoText = if (isBangla) "শুধু ধারের হিসাব পরিশোধ হিসেবে সেভ হবে, অ্যাকাউন্ট ব্যালেন্স অপরিবর্তিত থাকবে।" else "Marks debt settled without affecting account balances.",
                    testTagPrefix = "settle_full_ro"
                )

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedVisibility(
                    visible = !isRecordOnly && accounts.isNotEmpty(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (debt.type == DebtType.OWED_TO_ME) {
                                if (isBangla) "টাকা গ্রহণের অ্যাকাউন্ট" else "Deposit Account"
                            } else {
                                if (isBangla) "টাকা প্রদানের অ্যাকাউন্ট" else "Payment From Account"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val selectedAcc = accounts.find { it.account.id == selectedAccountId }?.account ?: accounts.first().account
                        ExposedDropdownMenuBox(
                            expanded = isAccountDropdownExpanded,
                            onExpandedChange = { isAccountDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = "${selectedAcc.name} (${Formatters.formatAmount(accounts.find { it.account.id == selectedAcc.id }?.balance ?: 0.0, currencySymbol, useBnDigits)})",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isAccountDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                shape = RoundedCornerShape(10.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = isAccountDropdownExpanded,
                                onDismissRequest = { isAccountDropdownExpanded = false }
                            ) {
                                accounts.forEach { accWithBal ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${accWithBal.account.name} • ${Formatters.formatAmount(accWithBal.balance, currencySymbol, useBnDigits)}")
                                        },
                                        onClick = {
                                            selectedAccountId = accWithBal.account.id
                                            isAccountDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                LoanDateTimeSelector(
                    timestamp = dateTimestamp,
                    onTimestampChange = { dateTimestamp = it },
                    accentColor = Color(0xFF15803D),
                    isBangla = isBangla,
                    label = if (isBangla) "পরিশোধের তারিখ ও সময়" else "Settlement Date & Time",
                    testTagPrefix = "settle_full_dt"
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isBangla) "মন্তব্য / বিবরণ" else "Note") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (isBangla) "বাতিল" else "Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val fallbackAccountId = if (selectedAccountId > 0L) {
                                selectedAccountId
                            } else {
                                accounts.firstOrNull()?.account?.id ?: debt.accountId
                            }
                            onConfirm(fallbackAccountId, note.trim(), dateTimestamp, isRecordOnly)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF15803D),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("confirm_settle_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBangla) "পরিশোধ নিশ্চিত করুন" else "Confirm Settle")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLoanRepaymentBottomSheet(
    debt: LoanDebt,
    repayment: LoanRepayment,
    accounts: List<AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (newAccountId: Long, newAmount: Double, newDateTimestamp: Long, newNote: String, newIsRecordOnly: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember(repayment.id) {
        mutableStateOf(Formatters.formatNumber(repayment.amount, false).replace(",", ""))
    }
    var selectedAccountId by remember(repayment.id) {
        mutableStateOf(
            repayment.accountId.takeIf { id -> accounts.any { it.account.id == id } }
                ?: accounts.firstOrNull()?.account?.id ?: repayment.accountId
        )
    }
    var dateTimestamp by remember(repayment.id) { mutableStateOf(repayment.dateTimestamp) }
    var isRecordOnly by remember(repayment.id) { mutableStateOf(repayment.isRecordOnly) }
    var note by remember(repayment.id) { mutableStateOf(repayment.note) }

    val isOwedToMe = debt.type == DebtType.OWED_TO_ME
    val accentColor = if (isOwedToMe) IncomeGreen else ExpenseRed
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    val wasLinked = !repayment.isRecordOnly && repayment.transactionId != null
    val reconciliationMessage = remember(
        parsedAmount,
        isRecordOnly,
        selectedAccountId,
        repayment.amount,
        repayment.accountId,
        wasLinked,
        isBangla,
        currencySymbol
    ) {
        if (parsedAmount <= 0.0) return@remember null
        val oldAccName = accounts.find { it.account.id == repayment.accountId }?.account?.name
            ?: (if (isBangla) "অ্যাকাউন্ট" else "account")
        val newAccName = accounts.find { it.account.id == selectedAccountId }?.account?.name
            ?: (if (isBangla) "অ্যাকাউন্ট" else "account")

        when {
            !wasLinked && isRecordOnly -> {
                if (isBangla) "শুধু রেকর্ড হিসেবে আপডেট হবে; কোনো অ্যাকাউন্ট ব্যালেন্স পরিবর্তন হবে না।"
                else "Updates as Record-Only; no account balance will change."
            }
            !wasLinked && !isRecordOnly -> {
                val amtFmt = Formatters.formatAmount(parsedAmount, currencySymbol, false)
                if (isBangla) "$newAccName অ্যাকাউন্টে $amtFmt এর নতুন লেনদেন যুক্ত করে ব্যালেন্স সমন্বয় হবে।"
                else "Creates a transaction of $amtFmt on $newAccName and adjusts its balance."
            }
            wasLinked && isRecordOnly -> {
                val oldFmt = Formatters.formatAmount(repayment.amount, currencySymbol, false)
                if (isBangla) "পূর্বের $oldFmt লেনদেনটি মুছে $oldAccName অ্যাকাউন্ট ব্যালেন্স সমন্বয় করা হবে।"
                else "Removes the previous $oldFmt transaction and restores $oldAccName balance."
            }
            selectedAccountId != repayment.accountId -> {
                val oldFmt = Formatters.formatAmount(repayment.amount, currencySymbol, false)
                val newFmt = Formatters.formatAmount(parsedAmount, currencySymbol, false)
                if (isBangla) "$oldAccName থেকে $oldFmt সমন্বয় করে $newAccName-এ $newFmt যুক্ত হবে।"
                else "Reverts $oldFmt on $oldAccName and applies $newFmt to $newAccName."
            }
            else -> {
                val diff = parsedAmount - repayment.amount
                if (abs(diff) < 0.001) {
                    if (isBangla) "অ্যাকাউন্ট ব্যালেন্স অপরিবর্তিত থাকবে; তারিখ বা নোট আপডেট হবে।"
                    else "Account balance remains unchanged; date or note will update."
                } else {
                    val diffFmt = Formatters.formatAmount(abs(diff), currencySymbol, false)
                    val effectBn = if (isOwedToMe) {
                        if (diff > 0) "$newAccName অ্যাকাউন্টে আরও $diffFmt যোগ হবে"
                        else "$newAccName অ্যাকাউন্ট থেকে $diffFmt কমে সমন্বয় হবে"
                    } else {
                        if (diff > 0) "$newAccName অ্যাকাউন্ট থেকে আরও $diffFmt কমে সমন্বয় হবে"
                        else "$newAccName অ্যাকাউন্টে $diffFmt ফেরত যোগ হবে"
                    }
                    val effectEn = if (isOwedToMe) {
                        if (diff > 0) "$newAccName increases by $diffFmt"
                        else "$newAccName adjusts down by $diffFmt"
                    } else {
                        if (diff > 0) "$newAccName adjusts down by $diffFmt"
                        else "$newAccName restores $diffFmt"
                    }
                    if (isBangla) effectBn else effectEn
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .imePadding()
            .testTag("edit_repayment_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) "কিস্তির ইতিহাস এডিট করুন" else "Edit Payment Record",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = debt.personName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("edit_repayment_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = if (isBangla) "বন্ধ করুন" else "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            RecordOnlyPaymentToggleCard(
                isRecordOnly = isRecordOnly,
                onToggle = { isRecordOnly = it },
                accentColor = accentColor,
                isBangla = isBangla,
                subtitle = if (isBangla) "কোনো অ্যাকাউন্ট লেনদেন ছাড়া শুধু রেকর্ড রাখুন" else "Keep as record without an account transaction",
                infoText = if (isBangla) "চালু করলে অ্যাকাউন্টের সাথে সংযুক্ত লেনদেন না রেখেই কিস্তি সেভ হবে।" else "Saves installment without affecting any account balance.",
                testTagPrefix = "edit_repayment_ro"
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(
                visible = !isRecordOnly && accounts.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isOwedToMe)
                            (if (isBangla) "টাকা গ্রহণের অ্যাকাউন্ট" else "Deposit Account")
                        else
                            (if (isBangla) "টাকা প্রদানের অ্যাকাউন্ট" else "Payment Account"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accounts, key = { it.account.id }) { accWithBal ->
                            val acc = accWithBal.account
                            FilterChip(
                                selected = selectedAccountId == acc.id,
                                onClick = { selectedAccountId = acc.id },
                                label = { Text("${acc.name} (${currencySymbol}${accWithBal.balance.toInt()})", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = accentColor
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            LoanDateTimeSelector(
                timestamp = dateTimestamp,
                onTimestampChange = { dateTimestamp = it },
                accentColor = accentColor,
                isBangla = isBangla,
                label = if (isBangla) "কিস্তির তারিখ ও সময়" else "Installment Date & Time",
                testTagPrefix = "edit_repayment_dt"
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(Localization.getString(Localization.Key.AMOUNT, isBangla)) },
                prefix = {
                    Text(
                        text = "$currencySymbol ",
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_repayment_amount_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(Localization.getString(Localization.Key.NOTE, isBangla)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_repayment_note_input")
            )

            if (!reconciliationMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reconciliationMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(Localization.getString(Localization.Key.CANCEL, isBangla))
                }

                Button(
                    onClick = {
                        if (parsedAmount > 0.0) {
                            val fallbackAccountId = if (selectedAccountId > 0L) {
                                selectedAccountId
                            } else {
                                accounts.firstOrNull()?.account?.id ?: repayment.accountId
                            }
                            onSave(fallbackAccountId, parsedAmount, dateTimestamp, note.trim(), isRecordOnly)
                        }
                    },
                    enabled = parsedAmount > 0.0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("edit_repayment_save_btn")
                ) {
                    Text(
                        text = Localization.getString(Localization.Key.SAVE, isBangla),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLoanEntryBottomSheet(
    debt: LoanDebt,
    accounts: List<AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (personName: String, phone: String, accountId: Long, amount: Double, type: DebtType, dueDate: Long?, note: String, createdAt: Long, isRecordOnly: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var personName by remember(debt.id) { mutableStateOf(debt.personName) }
    var phone by remember(debt.id) { mutableStateOf(debt.phone) }
    var amountText by remember(debt.id) {
        mutableStateOf(Formatters.formatNumber(debt.amount, false).replace(",", ""))
    }
    var selectedAccountId by remember(debt.id) {
        mutableStateOf(
            debt.accountId.takeIf { id -> accounts.any { it.account.id == id } }
                ?: accounts.firstOrNull()?.account?.id ?: debt.accountId
        )
    }
    var createdAt by remember(debt.id) { mutableStateOf(debt.createdAt) }
    var isRecordOnly by remember(debt.id) { mutableStateOf(debt.isRecordOnly) }
    var note by remember(debt.id) { mutableStateOf(debt.note) }

    val isOwedToMe = debt.type == DebtType.OWED_TO_ME
    val accentColor = if (isOwedToMe) IncomeGreen else ExpenseRed
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .imePadding()
            .testTag("edit_loan_entry_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) "মূল ধারের তথ্য এডিট করুন" else "Edit Loan Entry",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isOwedToMe) (if (isBangla) "দিলাম (পাওনা)" else "Gave Money") else (if (isBangla) "নিলাম (দেনা)" else "Took Money"),
                        style = MaterialTheme.typography.bodySmall,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("edit_loan_entry_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = if (isBangla) "বন্ধ করুন" else "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = personName,
                onValueChange = { personName = it },
                label = { Text(Localization.getString(Localization.Key.PERSON_NAME, isBangla)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(if (isBangla) "মোবাইল নম্বর" else "Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            RecordOnlyPaymentToggleCard(
                isRecordOnly = isRecordOnly,
                onToggle = { isRecordOnly = it },
                accentColor = accentColor,
                isBangla = isBangla,
                subtitle = if (isBangla) "কোনো লেনদেন ছাড়া শুধু ধারের হিসাব রাখুন" else "Save record without creating a transaction",
                infoText = if (isBangla) "কোনো অ্যাকাউন্ট ব্যালেন্স পরিবর্তন হবে না।" else "No account balance will be modified.",
                testTagPrefix = "edit_loan_ro"
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(
                visible = !isRecordOnly && accounts.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isOwedToMe)
                            (if (isBangla) "কোন অ্যাকাউন্ট থেকে টাকা দিয়েছেন?" else "Account Given From")
                        else
                            (if (isBangla) "কোন অ্যাকাউন্টে টাকা জমা হয়েছে?" else "Account Received In"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accounts, key = { it.account.id }) { accWithBal ->
                            val acc = accWithBal.account
                            FilterChip(
                                selected = selectedAccountId == acc.id,
                                onClick = { selectedAccountId = acc.id },
                                label = { Text("${acc.name} (${currencySymbol}${accWithBal.balance.toInt()})", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = accentColor
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            LoanDateTimeSelector(
                timestamp = createdAt,
                onTimestampChange = { createdAt = it },
                accentColor = accentColor,
                isBangla = isBangla,
                label = if (isBangla) "ধারের তারিখ ও সময়" else "Loan Date & Time",
                testTagPrefix = "edit_loan_dt"
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(Localization.getString(Localization.Key.AMOUNT, isBangla)) },
                prefix = {
                    Text(
                        text = "$currencySymbol ",
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_loan_amount_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(Localization.getString(Localization.Key.NOTE, isBangla)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(Localization.getString(Localization.Key.CANCEL, isBangla))
                }

                Button(
                    onClick = {
                        if (personName.isNotBlank() && parsedAmount > 0.0) {
                            val fallbackAccountId = if (selectedAccountId > 0L) {
                                selectedAccountId
                            } else {
                                accounts.firstOrNull()?.account?.id ?: debt.accountId
                            }
                            onSave(
                                personName.trim(),
                                phone.trim(),
                                fallbackAccountId,
                                parsedAmount,
                                debt.type,
                                debt.dueDate,
                                note.trim(),
                                createdAt,
                                isRecordOnly
                            )
                        }
                    },
                    enabled = personName.isNotBlank() && parsedAmount > 0.0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("edit_loan_save_btn")
                ) {
                    Text(
                        text = Localization.getString(Localization.Key.SAVE, isBangla),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
