package com.plusemon.hisab.ui.screens.debts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plusemon.hisab.data.model.DebtType
import com.plusemon.hisab.data.model.LoanDebt
import com.plusemon.hisab.data.model.LoanRepayment
import com.plusemon.hisab.domain.util.ContactUtils
import com.plusemon.hisab.domain.util.Formatters
import com.plusemon.hisab.ui.components.CurrencyAmountText
import com.plusemon.hisab.ui.components.DeleteConfirmationDialog
import com.plusemon.hisab.ui.components.DetailTopAppBar
import com.plusemon.hisab.ui.theme.ExpenseRed
import com.plusemon.hisab.ui.theme.IncomeGreen
import com.plusemon.hisab.ui.viewmodel.AccountWithBalance
import com.plusemon.hisab.ui.viewmodel.HisabViewModel

@Composable
fun LoanDetailScreen(
    viewModel: HisabViewModel,
    loanId: Long,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isBn = settings.language == "bn"
    val useBnDigits = false
    val hideBalances = settings.hideBalances
    val currSymbol = settings.currencySymbol
    val context = LocalContext.current
    val isNetworkConnected by viewModel.isNetworkConnected.collectAsState()

    val allDebts by viewModel.loansDebts.collectAsState()
    val loanRepayments by viewModel.loanRepayments.collectAsState()
    val accounts by viewModel.accountsWithBalances.collectAsState()

    val debt = remember(allDebts, loanId) { allDebts.find { it.id == loanId } }
    val repayments = remember(loanRepayments, loanId) {
        loanRepayments.filter { it.loanId == loanId }
    }

    // Navigate back cleanly if debt was deleted or missing
    LaunchedEffect(debt) {
        if (debt == null) {
            onNavigateBack()
        }
    }

    BackHandler(onBack = onNavigateBack)

    if (debt == null) return

    var showRecordPaymentSheet by remember { mutableStateOf(false) }
    var showSettleFullDialog by remember { mutableStateOf(false) }
    var editingRepayment by remember { mutableStateOf<LoanRepayment?>(null) }
    var repaymentToDelete by remember { mutableStateOf<LoanRepayment?>(null) }
    var showEditLoanSheet by remember { mutableStateOf(false) }
    var showDeleteDebtDialog by remember { mutableStateOf(false) }

    val isOwedToMe = debt.type == DebtType.OWED_TO_ME
    val mainColor = if (isOwedToMe) IncomeGreen else ExpenseRed
    val progress = if (debt.isSettled) 1f else if (debt.amount > 0) (debt.paidAmount / debt.amount).toFloat().coerceIn(0f, 1f) else 0f

    // Sort oldest to newest to compute running remaining balance, then reverse for display
    val repaymentItemsWithBalance = remember(repayments, debt.amount) {
        var accumulated = 0.0
        repayments.sortedBy { it.dateTimestamp }.mapIndexed { index, rep ->
            accumulated += rep.amount
            val remainingAfter = (debt.amount - accumulated).coerceAtLeast(0.0)
            Triple(index + 1, rep, remainingAfter)
        }.reversed()
    }

    if (showRecordPaymentSheet) {
        RecordPaymentBottomSheet(
            debt = debt,
            accounts = accounts,
            isBangla = isBn,
            currencySymbol = currSymbol,
            onDismiss = { showRecordPaymentSheet = false },
            onConfirm = { accountId, paymentAmount, note, dateTimestamp, isRecordOnly ->
                viewModel.recordDebtPayment(
                    id = debt.id,
                    accountId = accountId,
                    paymentAmount = paymentAmount,
                    note = note,
                    dateTimestamp = dateTimestamp,
                    isRecordOnly = isRecordOnly
                )
                showRecordPaymentSheet = false
            }
        )
    }

    if (showSettleFullDialog) {
        SettleFullDebtDialog(
            debt = debt,
            accounts = accounts,
            currencySymbol = currSymbol,
            isBangla = isBn,
            useBnDigits = useBnDigits,
            onDismiss = { showSettleFullDialog = false },
            onConfirm = { accountId, note, dateTimestamp, isRecordOnly ->
                viewModel.recordDebtPayment(
                    id = debt.id,
                    accountId = accountId,
                    paymentAmount = debt.remainingAmount,
                    note = note,
                    dateTimestamp = dateTimestamp,
                    isRecordOnly = isRecordOnly
                )
                showSettleFullDialog = false
            }
        )
    }

    if (editingRepayment != null) {
        val targetRep = editingRepayment!!
        EditLoanRepaymentBottomSheet(
            debt = debt,
            repayment = targetRep,
            accounts = accounts,
            isBangla = isBn,
            currencySymbol = currSymbol,
            onDismiss = { editingRepayment = null },
            onSave = { newAccountId, newAmount, newDateTimestamp, newNote, newIsRecordOnly ->
                viewModel.updateLoanRepayment(
                    repayment = targetRep,
                    newAccountId = newAccountId,
                    newAmount = newAmount,
                    newDateTimestamp = newDateTimestamp,
                    newNote = newNote,
                    newIsRecordOnly = newIsRecordOnly
                )
                editingRepayment = null
            }
        )
    }

    if (showEditLoanSheet) {
        EditLoanEntryBottomSheet(
            debt = debt,
            accounts = accounts,
            isBangla = isBn,
            currencySymbol = currSymbol,
            onDismiss = { showEditLoanSheet = false },
            onSave = { personName, phone, accountId, amount, type, dueDate, note, createdAt, isRecordOnly ->
                viewModel.updateLoanDebt(
                    loanId = debt.id,
                    personName = personName,
                    phone = phone,
                    accountId = accountId,
                    amount = amount,
                    type = type,
                    dueDate = dueDate,
                    note = note,
                    createdAt = createdAt,
                    isRecordOnly = isRecordOnly
                )
                showEditLoanSheet = false
            }
        )
    }

    if (repaymentToDelete != null) {
        val targetRep = repaymentToDelete!!
        val amountStr = Formatters.formatAmount(targetRep.amount, currSymbol, useBnDigits)
        val dateStr = Formatters.formatDateTime(targetRep.dateTimestamp, isBn)
        DeleteConfirmationDialog(
            title = if (isBn) "কিস্তি পেমেন্ট মুছে ফেলবেন?" else "Delete Payment Installment?",
            message = if (isBn)
                "আপনি কি নিশ্চিত যে এই কিস্তির পেমেন্টটি মুছে ফেলতে চান? এটি মুছে ফেললে বকেয়া পরিমাণ পূর্বাবস্থায় ফিরে যাবে এবং সংযুক্ত অ্যাকাউন্ট ব্যালেন্স সমন্বয় হবে।"
            else
                "Are you sure you want to delete this payment installment? Deleting it will restore the remaining balance and revert any linked account entry.",
            itemDetail = "${if (isBn) "পরিশোধ" else "Payment"}: $amountStr • $dateStr",
            isBangla = isBn,
            onConfirm = {
                viewModel.deleteLoanRepayment(targetRep)
                repaymentToDelete = null
            },
            onDismiss = { repaymentToDelete = null }
        )
    }

    if (showDeleteDebtDialog) {
        val amountStr = Formatters.formatAmount(debt.remainingAmount, currSymbol, useBnDigits)
        val personOrNote = debt.personName + (if (debt.note.isNotBlank()) " • " + debt.note else "")
        val typeLabel = if (isOwedToMe) (if (isBn) "পাওনা" else "Receivable") else (if (isBn) "দেনা" else "Payable")
        DeleteConfirmationDialog(
            title = if (isBn) "ধার/দেনার হিসাব মুছে ফেলবেন?" else "Delete Loan/Debt Entry?",
            message = if (isBn)
                "আপনি কি নিশ্চিত যে এই ধার/দেনার এন্ট্রিটি মুছে ফেলতে চান?"
            else
                "Are you sure you want to delete this loan/debt record?",
            itemDetail = "$personOrNote • $typeLabel: $amountStr",
            isBangla = isBn,
            onConfirm = {
                showDeleteDebtDialog = false
                viewModel.deleteLoanDebt(debt.id)
                onNavigateBack()
            },
            onDismiss = { showDeleteDebtDialog = false }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("loan_detail_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            DetailTopAppBar(
                title = debt.personName,
                onNavigateBack = onNavigateBack,
                navigationIconDescription = if (isBn) "পিছনে যান" else "Back",
                isNetworkConnected = isNetworkConnected,
                actions = {
                    if (debt.phone.isNotBlank()) {
                        IconButton(
                            onClick = { ContactUtils.dialPhoneNumber(context, debt.phone, isBn) },
                            modifier = Modifier.testTag("loan_detail_call_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = if (isBn) "কল করুন" else "Call",
                                tint = IncomeGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { showEditLoanSheet = true },
                        modifier = Modifier.testTag("loan_detail_edit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (isBn) "ধার এডিট করুন" else "Edit Loan",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = { showDeleteDebtDialog = true },
                        modifier = Modifier.testTag("loan_detail_delete_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = if (isBn) "হিসাব মুছুন" else "Delete Loan",
                            tint = ExpenseRed.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!debt.isSettled) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showRecordPaymentSheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("loan_details_record_payment_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = mainColor,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payment,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "টাকা পরিশোধ লিখুন" else "Record Payment",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { showSettleFullDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("loan_details_settle_full_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF15803D).copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF15803D)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color(0xFF15803D)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "পুরো শোধ করুন" else "Mark Settled",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = if (debt.isSettled) 36.dp else 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Financial Summary Card
                item(key = "summary_card") {
                    LoanDetailSummaryCard(
                        debt = debt,
                        progress = progress,
                        mainColor = mainColor,
                        isBangla = isBn,
                        useBnDigits = useBnDigits,
                        hideBalances = hideBalances,
                        currencySymbol = currSymbol,
                        onCallClick = { ContactUtils.dialPhoneNumber(context, debt.phone, isBn) }
                    )
                }

                // Transaction & Payment History Header
                item(key = "history_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "লেনদেন ও কিস্তির ইতিহাস" else "Transaction & Payment History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            val totalRecords = repayments.size + 1
                            Text(
                                text = if (useBnDigits) Formatters.toBanglaDigits(totalRecords.toString()) else totalRecords.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                if (repaymentItemsWithBalance.isNotEmpty()) {
                    item(key = "repayments_subheader") {
                        Text(
                            text = if (isBn) "পরিশোধের কিস্তিসমূহ (${repaymentItemsWithBalance.size}) • এডিট করতে কলম আইকনে ট্যাপ করুন" else "Repayment Installments (${repaymentItemsWithBalance.size}) • Tap edit to adjust",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    items(
                        items = repaymentItemsWithBalance,
                        key = { (_, rep, _) -> "rep_${rep.id}" }
                    ) { (instNum, rep, remainingAfter) ->
                        RepaymentHistoryCard(
                            instNum = instNum,
                            repayment = rep,
                            remainingAfter = remainingAfter,
                            accounts = accounts,
                            isBangla = isBn,
                            useBnDigits = useBnDigits,
                            hideBalances = hideBalances,
                            currencySymbol = currSymbol,
                            onEditClick = { editingRepayment = rep },
                            onDeleteClick = { repaymentToDelete = rep }
                        )
                    }
                } else {
                    item(key = "no_repayments_hint") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isBn) "এখনও কোনো কিস্তি পরিশোধ রেকর্ড করা হয়নি।" else "No repayment installments recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item(key = "initial_subheader") {
                    Text(
                        text = if (isBn) "মূল ঋণ শুরু" else "Initial Loan Disbursement",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                item(key = "initial_loan_card") {
                    InitialLoanHistoryCard(
                        debt = debt,
                        accounts = accounts,
                        mainColor = mainColor,
                        isBangla = isBn,
                        useBnDigits = useBnDigits,
                        hideBalances = hideBalances,
                        currencySymbol = currSymbol,
                        onEditClick = { showEditLoanSheet = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanDetailSummaryCard(
    debt: LoanDebt,
    progress: Float,
    mainColor: Color,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onCallClick: () -> Unit
) {
    val isOwedToMe = debt.type == DebtType.OWED_TO_ME
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = debt.personName.firstOrNull()?.uppercase() ?: "P",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.personName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (debt.phone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onCallClick)
                                .padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = IncomeGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = debt.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = IncomeGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val badgeContainer = if (isOwedToMe) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                val badgeText = if (isOwedToMe) Color(0xFF15803D) else Color(0xFFB91C1C)
                val dirIcon = if (isOwedToMe) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeContainer,
                    border = BorderStroke(1.dp, badgeText.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = dirIcon,
                            contentDescription = null,
                            tint = badgeText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isOwedToMe) (if (isBangla) "দিলাম (পাওনা)" else "Gave Money") else (if (isBangla) "নিলাম (দেনা)" else "Took Money"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }
                }

                DebtStatusBadge(
                    isSettled = debt.isSettled,
                    paidAmount = debt.paidAmount,
                    amount = debt.amount,
                    dueDate = debt.dueDate,
                    isBangla = isBangla
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (debt.isSettled) (if (isBangla) "পরিশোধিত হিসাব" else "Settled Balance") else (if (isBangla) "বর্তমান বাকি পরিমাণ" else "Current Remaining Balance"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CurrencyAmountText(
                amount = if (debt.isSettled) debt.amount else debt.remainingAmount,
                currencySymbol = currencySymbol,
                useBanglaDigits = useBnDigits,
                hideBalances = hideBalances,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (debt.isSettled) Color(0xFF15803D) else mainColor
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isBangla) "মূল ঋণ" else "Principal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = debt.amount,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isBangla) "পরিশোধ হয়েছে" else "Total Paid",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = debt.paidAmount,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isBangla) "বাকি আছে" else "Left",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = debt.remainingAmount,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (debt.remainingAmount > 0.0) ExpenseRed else Color(0xFF15803D)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (debt.isSettled) Color(0xFF15803D) else mainColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (debt.dueDate != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val isOverdue = debt.dueDate < System.currentTimeMillis() && !debt.isSettled
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = if (isOverdue) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${if (isBangla) "পরিশোধের শেষ তারিখ:" else "Due:"} ${Formatters.formatDate(debt.dueDate, isBangla)}${if (isOverdue) " (" + (if (isBangla) "মেয়াদ শেষ" else "Overdue") + ")" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverdue) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            if (debt.isSettled) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBangla) "এই হিসাবটি সম্পূর্ণ পরিশোধিত হয়েছে।" else "This debt is fully paid and settled.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RepaymentHistoryCard(
    instNum: Int,
    repayment: LoanRepayment,
    remainingAfter: Double,
    accounts: List<AccountWithBalance>,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val accName = accounts.find { it.account.id == repayment.accountId }?.account?.name
        ?: (if (isBangla) "প্রধান অ্যাকাউন্ট" else "Main Account")

    Card(
        onClick = onEditClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("repayment_history_card_${repayment.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 12.dp, end = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = IncomeGreen.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = if (isBangla) "কিস্তি #$instNum" else "Installment #$instNum",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = IncomeGreen,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Formatters.formatDateTime(repayment.dateTimestamp, isBangla),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.testTag("edit_repayment_${repayment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (isBangla) "কিস্তি এডিট করুন" else "Edit Installment",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.testTag("delete_repayment_${repayment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = if (isBangla) "কিস্তি মুছুন" else "Delete Installment",
                            tint = ExpenseRed.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                    CurrencyAmountText(
                        amount = repayment.amount,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                }

                Text(
                    text = "${if (isBangla) "বাকি:" else "Remaining:"} ${Formatters.formatAmount(remainingAfter, currencySymbol, useBnDigits)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (repayment.isRecordOnly) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (repayment.isRecordOnly) Icons.Default.History else Icons.Default.Payment,
                            contentDescription = null,
                            tint = if (repayment.isRecordOnly) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (repayment.isRecordOnly) {
                                if (isBangla) "শুধু রেকর্ড (লেনদেন ছাড়া)" else "Record Only"
                            } else {
                                accName
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (repayment.isRecordOnly) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (repayment.note.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = repayment.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun InitialLoanHistoryCard(
    debt: LoanDebt,
    accounts: List<AccountWithBalance>,
    mainColor: Color,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onEditClick: () -> Unit
) {
    val initialAccName = accounts.find { it.account.id == debt.accountId }?.account?.name
        ?: (if (isBangla) "প্রধান অ্যাকাউন্ট" else "Main Account")

    Card(
        onClick = onEditClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("initial_loan_record_${debt.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 12.dp, end = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (debt.type == DebtType.OWED_TO_ME) (if (isBangla) "মূল ধার প্রদান" else "Initial Loan Given") else (if (isBangla) "মূল ধার গ্রহণ" else "Initial Loan Taken"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Formatters.formatDateTime(debt.createdAt, isBangla),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.testTag("edit_initial_loan_${debt.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = if (isBangla) "মূল ধার এডিট করুন" else "Edit Initial Loan",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CurrencyAmountText(
                    amount = debt.amount,
                    currencySymbol = currencySymbol,
                    useBanglaDigits = useBnDigits,
                    hideBalances = hideBalances,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = mainColor
                )

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (debt.isRecordOnly) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (debt.isRecordOnly) Icons.Default.History else Icons.Default.Payment,
                            contentDescription = null,
                            tint = if (debt.isRecordOnly) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (debt.isRecordOnly) {
                                if (isBangla) "শুধু রেকর্ড (লেনদেন ছাড়া)" else "Record Only"
                            } else {
                                initialAccName
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (debt.isRecordOnly) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (debt.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${if (isBangla) "নোট:" else "Note:"} ${debt.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }
}
