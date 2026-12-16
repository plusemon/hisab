package com.plusemon.hisab.ui.screens.debts

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import com.plusemon.hisab.ui.viewmodel.AccountWithBalance
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import com.plusemon.hisab.domain.util.ContactAvatar
import com.plusemon.hisab.domain.util.ContactPhoneOption
import com.plusemon.hisab.domain.util.ContactSearchDropdownField
import com.plusemon.hisab.domain.util.ContactUtils
import com.plusemon.hisab.domain.util.DeviceContactSuggestion
import com.plusemon.hisab.domain.util.SelectContactPhoneDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.rememberDatePickerState
import java.util.Calendar
import java.util.TimeZone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.plusemon.hisab.data.model.Contact
import com.plusemon.hisab.data.model.DebtType
import com.plusemon.hisab.data.model.LoanDebt
import com.plusemon.hisab.data.model.LoanRepayment
import com.plusemon.hisab.data.model.ShopCreditPayment
import com.plusemon.hisab.data.model.ShopCreditPurchase
import com.plusemon.hisab.data.model.Vendor
import com.plusemon.hisab.domain.util.Formatters
import com.plusemon.hisab.domain.util.Localization
import com.plusemon.hisab.ui.components.CurrencyAmountText
import com.plusemon.hisab.ui.components.DeleteConfirmationDialog
import com.plusemon.hisab.ui.components.DetailTopAppBar
import com.plusemon.hisab.ui.components.EmptyStateView
import com.plusemon.hisab.ui.theme.ExpenseRed
import com.plusemon.hisab.ui.theme.IncomeGreen
import com.plusemon.hisab.ui.viewmodel.HisabViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(
    viewModel: HisabViewModel,
    onNavigateBack: () -> Unit,
    onDetailStateChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isBn = settings.language == "bn"
    val useBnDigits = false
    val hideBalances = settings.hideBalances
    val currSymbol = settings.currencySymbol
    val context = LocalContext.current
    val isNetworkConnected by viewModel.isNetworkConnected.collectAsState()

    val debtPagerState = rememberPagerState(initialPage = 0) { 2 }
    val coroutineScope = rememberCoroutineScope()

    val allDebts by viewModel.loansDebts.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val vendors by viewModel.vendors.collectAsState()
    val shopCreditPurchases by viewModel.shopCreditPurchases.collectAsState()
    val shopCreditPayments by viewModel.shopCreditPayments.collectAsState()
    val accounts by viewModel.accountsWithBalances.collectAsState()
    val loanRepayments by viewModel.loanRepayments.collectAsState()

    var selectedContactId by remember { mutableStateOf<Long?>(null) }
    var selectedVendorId by remember { mutableStateOf<Long?>(null) }
    var selectedLoanIdForDetails by remember { mutableStateOf<Long?>(null) }
    var repaymentToDelete by remember { mutableStateOf<LoanRepayment?>(null) }

    androidx.compose.runtime.LaunchedEffect(selectedContactId, selectedVendorId) {
        onDetailStateChanged(selectedContactId != null || selectedVendorId != null)
    }

    var showAddLoanBottomSheet by remember { mutableStateOf(false) }
    var recordingPaymentDebt by remember { mutableStateOf<LoanDebt?>(null) }
    var settlingFullDebt by remember { mutableStateOf<LoanDebt?>(null) }

    var showAddCreditBottomSheet by remember { mutableStateOf(false) }
    var showAddVendorBottomSheet by remember { mutableStateOf(false) }
    var settlingVendor by remember { mutableStateOf<Vendor?>(null) }
    var debtToDelete by remember { mutableStateOf<LoanDebt?>(null) }
    var editingContactPhone by remember { mutableStateOf<Contact?>(null) }
    var editingVendorPhone by remember { mutableStateOf<Vendor?>(null) }

    if (editingContactPhone != null) {
        EditContactPhoneDialog(
            contact = editingContactPhone!!,
            isBangla = isBn,
            onDismiss = { editingContactPhone = null },
            onSave = { newPhone ->
                viewModel.updateContact(editingContactPhone!!.copy(phone = newPhone))
                editingContactPhone = null
            }
        )
    }

    if (editingVendorPhone != null) {
        EditVendorPhoneDialog(
            vendor = editingVendorPhone!!,
            isBangla = isBn,
            onDismiss = { editingVendorPhone = null },
            onSave = { newPhone ->
                viewModel.updateVendorPhone(editingVendorPhone!!.id, newPhone)
                editingVendorPhone = null
            }
        )
    }

    if (debtToDelete != null) {
        val target = debtToDelete!!
        val amountStr = Formatters.formatAmount(target.remainingAmount, currSymbol, useBnDigits)
        val personOrNote = target.personName + (if (target.note.isNotBlank()) " • " + target.note else "")
        val typeLabel = if (target.type == DebtType.OWED_TO_ME) (if (isBn) "পাওনা" else "Receivable") else (if (isBn) "দেনা" else "Payable")
        DeleteConfirmationDialog(
            title = if (isBn) "ধার/দেনার হিসাব মুছে ফেলবেন?" else "Delete Loan/Debt Entry?",
            message = if (isBn)
                "আপনি কি নিশ্চিত যে এই ধার/দেনার এন্ট্রিটি মুছে ফেলতে চান?"
            else
                "Are you sure you want to delete this loan/debt record?",
            itemDetail = "$personOrNote • $typeLabel: $amountStr",
            isBangla = isBn,
            onConfirm = {
                viewModel.deleteLoanDebt(target.id)
                debtToDelete = null
            },
            onDismiss = {
                debtToDelete = null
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
                "আপনি কি নিশ্চিত যে এই কিস্তির পেমেন্টটি মুছে ফেলতে চান? এটি মুছে ফেললে বকেয়া পরিমাণ পূর্বাবস্থায় ফিরে যাবে এবং অ্যাকাউন্ট ব্যালেন্স স্বয়ংক্রিয়ভাবে সমন্বয় হবে।"
            else
                "Are you sure you want to delete this payment installment? Deleting it will restore the remaining balance and revert the linked account entry.",
            itemDetail = "${if (isBn) "পরিশোধ" else "Payment"}: $amountStr • $dateStr",
            isBangla = isBn,
            onConfirm = {
                viewModel.deleteLoanRepayment(targetRep)
                repaymentToDelete = null
            },
            onDismiss = {
                repaymentToDelete = null
            }
        )
    }

    val activeLoanForDetails = allDebts.find { it.id == selectedLoanIdForDetails }
    if (activeLoanForDetails != null) {
        val targetLoan = activeLoanForDetails
        LoanDetailsBottomSheet(
            debt = targetLoan,
            repayments = loanRepayments.filter { it.loanId == targetLoan.id },
            accounts = accounts,
            isBangla = isBn,
            useBnDigits = useBnDigits,
            hideBalances = hideBalances,
            currencySymbol = currSymbol,
            onDismiss = { selectedLoanIdForDetails = null },
            onRecordPayment = { recordingPaymentDebt = targetLoan },
            onSettleFull = { settlingFullDebt = targetLoan },
            onDeleteDebt = { debtToDelete = targetLoan },
            onDeleteRepayment = { rep -> repaymentToDelete = rep }
        )
    }

    val totalOwedToMe = allDebts.filter { it.type == DebtType.OWED_TO_ME && !it.isSettled }.sumOf { it.remainingAmount }
    val totalIOwe = allDebts.filter { it.type == DebtType.I_OWE && !it.isSettled }.sumOf { it.remainingAmount }
    val totalShopCreditOwed = shopCreditPurchases.filter { !it.isSettled }.sumOf { it.remainingAmount }

    val activeContact = contacts.find { it.id == selectedContactId }
    val activeVendor = vendors.find { it.id == selectedVendorId }

    if (showAddLoanBottomSheet) {
        AddLoanEntryBottomSheet(
            contacts = contacts,
            accounts = accounts,
            initialContactId = selectedContactId,
            isBangla = isBn,
            currencySymbol = currSymbol,
            onDismiss = { showAddLoanBottomSheet = false },
            onSave = { contactId, personName, accountId, amount, type, dueDate, note, phone, createdAt, isRecordOnly ->
                viewModel.addLoanDebt(contactId ?: 0L, personName, accountId, amount, type, dueDate, note, phone, createdAt, isRecordOnly)
                showAddLoanBottomSheet = false
            }
        )
    }

    if (recordingPaymentDebt != null) {
        RecordPaymentBottomSheet(
            debt = recordingPaymentDebt!!,
            accounts = accounts,
            isBangla = isBn,
            currencySymbol = currSymbol,
            onDismiss = { recordingPaymentDebt = null },
            onConfirm = { accountId, paymentAmount, note ->
                viewModel.recordDebtPayment(recordingPaymentDebt!!.id, accountId, paymentAmount, note)
                recordingPaymentDebt = null
            }
        )
    }

    if (settlingFullDebt != null) {
        val targetDebt = settlingFullDebt!!
        SettleFullDebtDialog(
            debt = targetDebt,
            accounts = accounts,
            currencySymbol = currSymbol,
            isBangla = isBn,
            useBnDigits = useBnDigits,
            onDismiss = { settlingFullDebt = null },
            onConfirm = { accountId, note ->
                viewModel.recordDebtPayment(targetDebt.id, accountId, targetDebt.remainingAmount, note)
                settlingFullDebt = null
            }
        )
    }

    if (showAddVendorBottomSheet) {
        AddNewVendorBottomSheet(
            isBangla = isBn,
            onDismiss = { showAddVendorBottomSheet = false },
            onSave = { name, phone, locationNote, tag ->
                viewModel.addVendor(name, phone, locationNote, tag)
                showAddVendorBottomSheet = false
            }
        )
    }

    if (showAddCreditBottomSheet) {
        AddShopCreditBottomSheet(
            vendors = vendors,
            purchases = shopCreditPurchases,
            initialVendorId = selectedVendorId,
            isBangla = isBn,
            currencySymbol = currSymbol,
            onDismiss = { showAddCreditBottomSheet = false },
            onSave = { vendorId, vendorName, amount, dueDate, note, phone, locationNote, tag ->
                viewModel.addShopCreditPurchase(vendorId ?: 0L, vendorName, 1L, amount, dueDate, note, phone, locationNote, tag)
                showAddCreditBottomSheet = false
            },
            onAddNewVendor = { name, phone, locationNote, tag, onCreated ->
                viewModel.addVendor(name, phone, locationNote, tag) { newVendor ->
                    onCreated(newVendor)
                }
            }
        )
    }

    if (settlingVendor != null) {
        val vPurchases = shopCreditPurchases.filter { it.vendorId == settlingVendor!!.id }
        val vRemaining = vPurchases.filter { !it.isSettled }.sumOf { it.remainingAmount }
        SettleShopCreditBottomSheet(
            vendor = settlingVendor!!,
            defaultAmount = vRemaining,
            accounts = accounts,
            isBangla = isBn,
            currencySymbol = currSymbol,
            onDismiss = { settlingVendor = null },
            onConfirm = { accountId, amount, note ->
                viewModel.settleShopCredit(settlingVendor!!.id, accountId, amount, note)
                settlingVendor = null
            }
        )
    }

    BackHandler(enabled = selectedContactId != null || selectedVendorId != null) {
        selectedContactId = null
        selectedVendorId = null
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (selectedContactId != null && activeContact != null) {
                val phoneToCall = activeContact.phone.ifBlank {
                    allDebts.firstOrNull {
                        (it.contactId == activeContact.id || it.personName.equals(activeContact.name, true)) && it.phone.isNotBlank()
                    }?.phone ?: ""
                }
                DetailTopAppBar(
                    title = activeContact.name,
                    onNavigateBack = {
                        selectedContactId = null
                        selectedVendorId = null
                    },
                    isNetworkConnected = isNetworkConnected,
                    actions = {
                        if (phoneToCall.isNotBlank()) {
                            IconButton(
                                onClick = { ContactUtils.dialPhoneNumber(context, phoneToCall, isBn) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("topbar_call_contact_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = if (isBn) "কল করুন" else "Call",
                                    tint = IncomeGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { editingContactPhone = activeContact },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("edit_contact_phone_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isBn) "নম্বর এডিট করুন" else "Edit Phone",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )
            } else if (selectedVendorId != null && activeVendor != null) {
                DetailTopAppBar(
                    title = activeVendor.name,
                    onNavigateBack = {
                        selectedContactId = null
                        selectedVendorId = null
                    },
                    isNetworkConnected = isNetworkConnected,
                    actions = {
                        if (activeVendor.phone.isNotBlank()) {
                            IconButton(
                                onClick = { ContactUtils.dialPhoneNumber(context, activeVendor.phone, isBn) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("call_vendor_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = if (isBn) "কল করুন" else "Call",
                                    tint = IncomeGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { editingVendorPhone = activeVendor },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("edit_vendor_phone_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isBn) "নম্বর এডিট করুন" else "Edit Phone",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                val willArchive = !activeVendor.isArchived
                                viewModel.archiveVendor(activeVendor.id, willArchive)
                                if (willArchive) {
                                    selectedVendorId = null
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("archive_vendor_btn")
                        ) {
                            Icon(
                                imageVector = if (activeVendor.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                                contentDescription = if (activeVendor.isArchived) Localization.getString(Localization.Key.UNARCHIVE, isBn) else (if (isBn) "আর্কাইভ করুন" else "Archive"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (selectedContactId == null && selectedVendorId == null) {
                FloatingActionButton(
                    onClick = {
                        if (debtPagerState.currentPage == 0) showAddLoanBottomSheet = true else showAddCreditBottomSheet = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_hub_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (selectedContactId == null && selectedVendorId == null) {
                TabRow(
                    selectedTabIndex = debtPagerState.currentPage,
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    indicator = { tabPositions ->
                        if (debtPagerState.currentPage < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[debtPagerState.currentPage]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = debtPagerState.currentPage == 0,
                        onClick = {
                            coroutineScope.launch {
                                debtPagerState.animateScrollToPage(0)
                            }
                        },
                        text = {
                            Text(
                                text = if (isBn) "ধার ও ঋণ" else "Lending & Borrowing",
                                fontWeight = if (debtPagerState.currentPage == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("tab_lending")
                    )
                    Tab(
                        selected = debtPagerState.currentPage == 1,
                        onClick = {
                            coroutineScope.launch {
                                debtPagerState.animateScrollToPage(1)
                            }
                        },
                        text = {
                            Text(
                                text = if (isBn) "দোকান বাকি" else "Shop Credit",
                                fontWeight = if (debtPagerState.currentPage == 1) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("tab_shop_credit")
                    )
                }

                HorizontalPager(
                    state = debtPagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    if (page == 0) {
                        DebtsOverviewContent(
                            contacts = contacts,
                            debts = allDebts,
                            accounts = accounts,
                            totalReceivable = totalOwedToMe,
                            totalPayable = totalIOwe,
                            isBangla = isBn,
                            useBnDigits = useBnDigits,
                            hideBalances = hideBalances,
                            currencySymbol = currSymbol,
                            onContactClick = { contactId -> selectedContactId = contactId },
                            onAddDebtClick = { showAddLoanBottomSheet = true },
                            onRecordPayment = { debt -> recordingPaymentDebt = debt },
                            onSettleFull = { debt -> settlingFullDebt = debt },
                            onDeleteDebt = { debt -> debtToDelete = debt },
                            onOpenDebtDetails = { debt -> selectedLoanIdForDetails = debt.id }
                        )
                    } else {
                        ShopCreditOverviewContent(
                            vendors = vendors,
                            purchases = shopCreditPurchases,
                            totalOwed = totalShopCreditOwed,
                            isBangla = isBn,
                            useBnDigits = useBnDigits,
                            hideBalances = hideBalances,
                            currencySymbol = currSymbol,
                            onVendorClick = { vendorId -> selectedVendorId = vendorId },
                            onAddCreditClick = { showAddCreditBottomSheet = true },
                            onAddNewVendorClick = { showAddVendorBottomSheet = true },
                            onArchiveVendor = { vId, archived -> viewModel.archiveVendor(vId, archived) }
                        )
                    }
                }
            } else if (selectedContactId != null && activeContact != null) {
                ContactLedgerContent(
                    contact = activeContact,
                    debts = allDebts.filter { it.contactId == activeContact.id || it.personName.equals(activeContact.name, true) },
                    accounts = accounts,
                    isBangla = isBn,
                    useBnDigits = useBnDigits,
                    hideBalances = hideBalances,
                    currencySymbol = currSymbol,
                    onRecordPayment = { debt -> recordingPaymentDebt = debt },
                    onSettleFull = { debt -> settlingFullDebt = debt },
                    onDeleteDebt = { debt -> debtToDelete = debt },
                    onOpenDebtDetails = { debt -> selectedLoanIdForDetails = debt.id },
                    onAddEntryClick = { showAddLoanBottomSheet = true },
                    onUpdateContactPhone = { updatedContact, newPhone ->
                        viewModel.updateContact(updatedContact.copy(phone = newPhone))
                    }
                )
            } else if (selectedVendorId != null && activeVendor != null) {
                VendorLedgerContent(
                    vendor = activeVendor,
                    purchases = shopCreditPurchases.filter { it.vendorId == activeVendor.id },
                    payments = shopCreditPayments.filter { it.vendorId == activeVendor.id },
                    isBangla = isBn,
                    useBnDigits = useBnDigits,
                    hideBalances = hideBalances,
                    currencySymbol = currSymbol,
                    onSettleClick = { settlingVendor = activeVendor },
                    onAddPurchaseClick = { showAddCreditBottomSheet = true },
                    onArchiveVendor = { vId, archived ->
                        viewModel.archiveVendor(vId, archived)
                        selectedVendorId = null
                    },
                    onEditPhoneClick = { editingVendorPhone = activeVendor }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// LENDING & BORROWING CONTENT (FLAT DESIGN SYSTEM)
// -------------------------------------------------------------
enum class DebtStatusFilter(val labelEn: String, val labelBn: String) {
    ALL("All", "সব হিসাব"),
    UNPAID("Unpaid", "বাকি"),
    PAID("Paid", "পরিশোধিত")
}

enum class DebtViewMode(val labelEn: String, val labelBn: String) {
    ALL_RECORDS("All Records", "সব এন্ট্রি"),
    BY_CONTACT("By Contact", "কন্টাক্ট অনুসারে")
}

enum class DebtTypeFilter(val labelEn: String, val labelBn: String) {
    ALL("All", "সব"),
    OWED_TO_ME("Gave Money", "দিলাম (পাওনা)"),
    I_OWE("Took Money", "নিলাম (দেনা)")
}

private data class DebtBadgeStyle(
    val bg: Color,
    val text: Color,
    val border: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)

@Composable
fun DebtStatusBadge(
    isSettled: Boolean,
    paidAmount: Double,
    amount: Double,
    dueDate: Long?,
    isBangla: Boolean,
    modifier: Modifier = Modifier
) {
    val isOverdue = dueDate != null && dueDate < System.currentTimeMillis() && !isSettled
    val isPartial = !isSettled && paidAmount > 0.0

    val style = when {
        isSettled -> DebtBadgeStyle(
            bg = Color(0xFFDCFCE7),
            text = Color(0xFF15803D),
            border = Color(0xFF86EFAC),
            icon = Icons.Default.CheckCircle,
            label = if (isBangla) "পরিশোধিত" else "Paid"
        )
        isOverdue -> DebtBadgeStyle(
            bg = Color(0xFFFEE2E2),
            text = Color(0xFFB91C1C),
            border = Color(0xFFFCA5A5),
            icon = Icons.Default.Warning,
            label = if (isBangla) "মেয়াদোত্তীর্ণ" else "Overdue"
        )
        isPartial -> DebtBadgeStyle(
            bg = Color(0xFFE0F2FE),
            text = Color(0xFF0369A1),
            border = Color(0xFF7DD3FC),
            icon = Icons.Default.Schedule,
            label = if (isBangla) "আংশিক পরিশোধিত" else "Partially Paid"
        )
        else -> DebtBadgeStyle(
            bg = Color(0xFFFEF3C7),
            text = Color(0xFFB45309),
            border = Color(0xFFFDE68A),
            icon = Icons.Default.Schedule,
            label = if (isBangla) "অপরিশোধিত" else "Unpaid"
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = style.bg,
        border = BorderStroke(1.dp, style.border),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.text,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = style.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = style.text
            )
        }
    }
}

// -------------------------------------------------------------
// LENDING & BORROWING CONTENT (DEDICATED STATUS MODULE)
// -------------------------------------------------------------
@Composable
fun DebtsOverviewContent(
    contacts: List<Contact>,
    debts: List<LoanDebt>,
    accounts: List<AccountWithBalance>,
    totalReceivable: Double,
    totalPayable: Double,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onContactClick: (Long) -> Unit,
    onAddDebtClick: () -> Unit,
    onRecordPayment: (LoanDebt) -> Unit,
    onSettleFull: (LoanDebt) -> Unit,
    onDeleteDebt: (LoanDebt) -> Unit,
    onOpenDebtDetails: (LoanDebt) -> Unit = {}
) {
    val isBn = isBangla
    val context = LocalContext.current
    var selectedStatus by remember { mutableStateOf(DebtStatusFilter.ALL) }
    var viewMode by remember { mutableStateOf(DebtViewMode.ALL_RECORDS) }
    var selectedTypeFilter by remember { mutableStateOf(DebtTypeFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val allCount = debts.size
    val unpaidCount = debts.count { !it.isSettled }
    val settledCount = debts.count { it.isSettled }
    val totalSettled = debts.filter { it.isSettled }.sumOf { it.amount }

    // Filter individual debt records
    val filteredDebts = remember(debts, selectedStatus, selectedTypeFilter, searchQuery) {
        debts.filter { debt ->
            val matchesStatus = when (selectedStatus) {
                DebtStatusFilter.ALL -> true
                DebtStatusFilter.UNPAID -> !debt.isSettled
                DebtStatusFilter.PAID -> debt.isSettled
            }
            val matchesType = when (selectedTypeFilter) {
                DebtTypeFilter.ALL -> true
                DebtTypeFilter.OWED_TO_ME -> debt.type == DebtType.OWED_TO_ME
                DebtTypeFilter.I_OWE -> debt.type == DebtType.I_OWE
            }
            val matchesSearch = searchQuery.isBlank() ||
                debt.personName.contains(searchQuery, ignoreCase = true) ||
                debt.phone.contains(searchQuery, ignoreCase = true) ||
                debt.note.contains(searchQuery, ignoreCase = true)

            matchesStatus && matchesType && matchesSearch
        }.sortedWith(
            compareBy<LoanDebt> { it.isSettled }
                .thenByDescending { it.dueDate ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAt }
        )
    }

    // Filter contact summaries
    val contactSummaries = remember(contacts, debts, selectedStatus, selectedTypeFilter, searchQuery) {
        contacts.mapNotNull { contact ->
            val cDebts = debts.filter { it.contactId == contact.id || it.personName.equals(contact.name, true) }
            val visibleDebts = cDebts.filter { debt ->
                val matchesStatus = when (selectedStatus) {
                    DebtStatusFilter.ALL -> true
                    DebtStatusFilter.UNPAID -> !debt.isSettled
                    DebtStatusFilter.PAID -> debt.isSettled
                }
                val matchesType = when (selectedTypeFilter) {
                    DebtTypeFilter.ALL -> true
                    DebtTypeFilter.OWED_TO_ME -> debt.type == DebtType.OWED_TO_ME
                    DebtTypeFilter.I_OWE -> debt.type == DebtType.I_OWE
                }
                matchesStatus && matchesType
            }

            if (selectedStatus != DebtStatusFilter.ALL && visibleDebts.isEmpty()) {
                null
            } else {
                val owedToMe = cDebts.filter { it.type == DebtType.OWED_TO_ME && !it.isSettled }.sumOf { it.remainingAmount }
                val iOwe = cDebts.filter { it.type == DebtType.I_OWE && !it.isSettled }.sumOf { it.remainingAmount }
                val net = owedToMe - iOwe
                val unpaidNum = cDebts.count { !it.isSettled }
                val settledNum = cDebts.count { it.isSettled }

                val matchesSearch = searchQuery.isBlank() ||
                    contact.name.contains(searchQuery, ignoreCase = true) ||
                    contact.phone.contains(searchQuery, ignoreCase = true)

                if (matchesSearch) {
                    Quadruple(contact, net, unpaidNum, settledNum)
                } else null
            }
        }.sortedByDescending { kotlin.math.abs(it.second) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Cards: Receivable, Payable, and Settled
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("summary_card_receivable"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(IncomeGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "মোট পাওনা (বাকি)" else "Receivable (Unpaid)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = IncomeGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            CurrencyAmountText(
                                amount = totalReceivable,
                                currencySymbol = currencySymbol,
                                useBanglaDigits = useBnDigits,
                                hideBalances = hideBalances,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = IncomeGreen
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("summary_card_payable"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(ExpenseRed)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "মোট দেনা (বাকি)" else "Payable (Unpaid)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseRed
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            CurrencyAmountText(
                                amount = totalPayable,
                                currencySymbol = currencySymbol,
                                useBanglaDigits = useBnDigits,
                                hideBalances = hideBalances,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseRed
                            )
                        }
                    }
                }

                // Total Settled Summary Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("summary_card_settled"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isBn) "মোট পরিশোধিত ঋণ/ধার" else "Total Settled Records",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D)
                                )
                                Text(
                                    text = if (isBn) "$settledCount টি এন্ট্রি সম্পূর্ণ শোধ হয়েছে" else "$settledCount entries fully cleared",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        CurrencyAmountText(
                            amount = totalSettled,
                            currencySymbol = currencySymbol,
                            useBanglaDigits = useBnDigits,
                            hideBalances = hideBalances,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }
        }

        // Dedicated Status Indicator Tabs (All, Unpaid, Paid)
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debt_status_filter_tabs")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DebtStatusFilter.values().forEach { filter ->
                        val isSelected = selectedStatus == filter
                        val count = when (filter) {
                            DebtStatusFilter.ALL -> allCount
                            DebtStatusFilter.UNPAID -> unpaidCount
                            DebtStatusFilter.PAID -> settledCount
                        }
                        val (badgeBg, badgeTextColor) = when (filter) {
                            DebtStatusFilter.ALL -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                            DebtStatusFilter.UNPAID -> Color(0xFFFEF3C7) to Color(0xFFB45309)
                            DebtStatusFilter.PAID -> Color(0xFFDCFCE7) to Color(0xFF15803D)
                        }

                        Surface(
                            onClick = { selectedStatus = filter },
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_${filter.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isBn) filter.labelBn else filter.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = badgeBg
                                ) {
                                    Text(
                                        text = if (useBnDigits) Formatters.toBanglaDigits(count.toString()) else count.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeTextColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sub-filter Row: Type Filter Chips + View Mode Switch
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Type Filter Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedTypeFilter == DebtTypeFilter.ALL,
                        onClick = { selectedTypeFilter = DebtTypeFilter.ALL },
                        label = { Text(if (isBn) "সব" else "All", style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("filter_type_all")
                    )
                    FilterChip(
                        selected = selectedTypeFilter == DebtTypeFilter.OWED_TO_ME,
                        onClick = { selectedTypeFilter = DebtTypeFilter.OWED_TO_ME },
                        label = { Text(if (isBn) "পাওনা" else "Receivable", style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(8.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = IncomeGreen,
                                modifier = Modifier.size(13.dp)
                            )
                        },
                        modifier = Modifier.testTag("filter_type_receivable")
                    )
                    FilterChip(
                        selected = selectedTypeFilter == DebtTypeFilter.I_OWE,
                        onClick = { selectedTypeFilter = DebtTypeFilter.I_OWE },
                        label = { Text(if (isBn) "দেনা" else "Payable", style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(8.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = ExpenseRed,
                                modifier = Modifier.size(13.dp)
                            )
                        },
                        modifier = Modifier.testTag("filter_type_payable")
                    )
                }

                // View Mode Toggle
                Surface(
                    onClick = {
                        viewMode = if (viewMode == DebtViewMode.ALL_RECORDS) DebtViewMode.BY_CONTACT else DebtViewMode.ALL_RECORDS
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("toggle_view_mode_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (viewMode == DebtViewMode.ALL_RECORDS) Icons.Default.ReceiptLong else Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (viewMode == DebtViewMode.ALL_RECORDS) {
                                if (isBn) "সব এন্ট্রি" else "All Records"
                            } else {
                                if (isBn) "কন্টাক্ট অনুসারে" else "By Contact"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Search Bar (if more than 2 debts exist)
        if (allCount > 2) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isBn) "নাম, ফোন নম্বর বা নোট লিখে খুঁজুন..." else "Search by person, phone, note...",
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("search_debts_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        }

        // Main Content Feed
        if (viewMode == DebtViewMode.ALL_RECORDS) {
            if (filteredDebts.isEmpty()) {
                item {
                    val emptyTitle = when (selectedStatus) {
                        DebtStatusFilter.ALL -> Localization.getString(Localization.Key.EMPTY_DEBTS, isBn)
                        DebtStatusFilter.UNPAID -> if (isBn) "কোনো বাকি নেই!" else "No Pending Debts!"
                        DebtStatusFilter.PAID -> if (isBn) "কোনো পরিশোধিত হিসাব নেই" else "No Settled Debts"
                    }
                    val emptyDesc = when (selectedStatus) {
                        DebtStatusFilter.ALL -> if (isBn) "কারো কাছে টাকা পাওনা বা দেনা থাকলে এখানে হিসাব রাখতে পারেন।" else "Track money owed to you or money you owe to others here."
                        DebtStatusFilter.UNPAID -> if (isBn) "চমৎকার! আপনার কোনো অপরিশোধিত ধার বা ঋণ বাকি নেই।" else "Awesome! You have no unpaid lending or borrowing records."
                        DebtStatusFilter.PAID -> if (isBn) "কোনো ধার বা ঋণ সম্পূর্ণ শোধ হলে তা এই পরিশোধিত ট্যাবে দেখা যাবে।" else "When a loan or debt is fully paid, it will appear here."
                    }
                    EmptyStateView(
                        icon = if (selectedStatus == DebtStatusFilter.UNPAID) Icons.Default.CheckCircle else Icons.Default.ReceiptLong,
                        title = emptyTitle,
                        description = emptyDesc,
                        actionLabel = if (isBn) "+ নতুন ধার যোগ করুন" else "+ Record Loan/Debt",
                        onActionClick = onAddDebtClick
                    )
                }
            } else {
                items(filteredDebts, key = { it.id }) { debt ->
                    LoanDebtItemCard(
                        debt = debt,
                        isBangla = isBn,
                        useBnDigits = useBnDigits,
                        hideBalances = hideBalances,
                        currencySymbol = currencySymbol,
                        onRecordPayment = { onRecordPayment(debt) },
                        onSettleFull = { onSettleFull(debt) },
                        onDelete = { onDeleteDebt(debt) },
                        onCallContact = if (debt.phone.isNotBlank()) {
                            { ContactUtils.dialPhoneNumber(context, debt.phone, isBn) }
                        } else null,
                        showContactInfo = true,
                        onClick = { onOpenDebtDetails(debt) }
                    )
                }
            }
        } else {
            // By Contact View
            if (contactSummaries.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.People,
                        title = Localization.getString(Localization.Key.EMPTY_DEBTS, isBn),
                        description = if (isBn) "এই ফিল্টারে কোনো কন্টাক্ট পাওয়া যায়নি।" else "No contacts match the current filter.",
                        actionLabel = if (isBn) "+ নতুন ধার যোগ করুন" else "+ Record Loan/Debt",
                        onActionClick = onAddDebtClick
                    )
                }
            } else {
                items(contactSummaries, key = { it.first.id }) { (contact, net, unpaidNum, settledNum) ->
                    val isReceivable = net > 0
                    val isPayable = net < 0
                    val badgeColor = when {
                        isReceivable -> IncomeGreen
                        isPayable -> ExpenseRed
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onContactClick(contact.id) }
                            .testTag("contact_summary_card_${contact.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (unpaidNum > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFFEF3C7)
                                        ) {
                                            Text(
                                                text = "${if (isBn) "বাকি:" else "Unpaid:"} $unpaidNum",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFB45309),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    if (settledNum > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFDCFCE7)
                                        ) {
                                            Text(
                                                text = "${if (isBn) "পরিশোধিত:" else "Paid:"} $settledNum",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF15803D),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    if (unpaidNum == 0 && settledNum == 0) {
                                        Text(
                                            text = if (isBn) "কোনো লেনদেন নেই" else "No entries",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (contact.phone.isNotBlank()) {
                                IconButton(
                                    onClick = { ContactUtils.dialPhoneNumber(context, contact.phone, isBn) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("quick_call_${contact.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = if (isBn) "কল করুন" else "Call",
                                        tint = IncomeGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                CurrencyAmountText(
                                    amount = kotlin.math.abs(net),
                                    currencySymbol = currencySymbol,
                                    useBanglaDigits = useBnDigits,
                                    hideBalances = hideBalances,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor
                                )
                                Text(
                                    text = when {
                                        isReceivable -> if (isBn) "পাবেন" else "Receivable"
                                        isPayable -> if (isBn) "দেবেন" else "Payable"
                                        else -> if (isBn) "পরিশোধিত" else "Settled"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun EditContactPhoneDialog(
    contact: Contact,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    var phone by remember { mutableStateOf(contact.phone) }
    var selectedPhotoUri by remember {
        mutableStateOf(ContactUtils.findContactPhotoUri(context, contact.name, contact.phone))
    }
    var phoneOptionsForSelection by remember { mutableStateOf<List<ContactPhoneOption>?>(null) }
    var pendingContactName by remember { mutableStateOf("") }
    var pendingContactPhotoUri by remember { mutableStateOf<String?>(null) }

    val handleContactSelection: (String, List<ContactPhoneOption>, String?) -> Unit = { cName, phones, photoUri ->
        if (!photoUri.isNullOrBlank()) {
            selectedPhotoUri = photoUri
        }
        when {
            phones.isEmpty() -> {
                Toast.makeText(
                    context,
                    Localization.getString(Localization.Key.MSG_NO_PHONE_IN_CONTACT, isBangla),
                    Toast.LENGTH_SHORT
                ).show()
            }
            phones.size == 1 -> {
                phone = phones.first().rawNumber
            }
            else -> {
                pendingContactName = cName
                pendingContactPhotoUri = photoUri
                phoneOptionsForSelection = phones
            }
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val result = ContactUtils.extractContact(context, uri)
            if (result != null) {
                handleContactSelection(result.name, result.phones, result.photoUri)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        contactPickerLauncher.launch(null)
    }

    val onPickContact = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        } else {
            contactPickerLauncher.launch(null)
        }
    }

    if (phoneOptionsForSelection != null) {
        SelectContactPhoneDialog(
            contactName = pendingContactName,
            options = phoneOptionsForSelection!!,
            isBangla = isBangla,
            photoUri = pendingContactPhotoUri,
            onSelectPhone = { selected ->
                phone = selected.rawNumber
                phoneOptionsForSelection = null
            },
            onDismiss = {
                phoneOptionsForSelection = null
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatar(
                        name = contact.name,
                        photoUri = selectedPhotoUri,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBangla) "ফোন নম্বর পরিবর্তন / যুক্ত করুন" else "Update Phone Number",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = onPickContact,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBangla) "ফোনের কন্টাক্ট থেকে চুজ করুন" else "Pick from Phone Contacts")
                }

                Spacer(modifier = Modifier.height(12.dp))

                ContactSearchDropdownField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isBangla) "মোবাইল নম্বর বা নাম সার্চ করুন" else "Search Contact or Phone Number") },
                    placeholder = { Text(if (isBangla) "নাম বা নম্বর লিখে সার্চ করুন..." else "Type name or number...") },
                    isPhoneField = true,
                    isBangla = isBangla,
                    selectedPhotoUri = selectedPhotoUri,
                    onPickExternalContact = onPickContact,
                    onContactSelected = { suggestion ->
                        handleContactSelection(suggestion.name, suggestion.phones, suggestion.photoUri)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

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
                            onSave(phone.trim())
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isBangla) "সংরক্ষণ" else "Save")
                    }
                }
            }
        }
    }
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
    onConfirm: (accountId: Long, note: String) -> Unit
) {
    var selectedAccountId by remember {
        mutableStateOf(
            debt.accountId.takeIf { id -> accounts.any { it.account.id == id } }
                ?: accounts.firstOrNull()?.account?.id ?: 1L
        )
    }
    var note by remember { mutableStateOf(if (isBangla) "সম্পূর্ণ পরিশোধ" else "Full settlement") }
    var isAccountDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("settle_full_debt_dialog"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCFCE7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(24.dp)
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
                            color = if (debt.type == DebtType.OWED_TO_ME) IncomeGreen else ExpenseRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (accounts.isNotEmpty()) {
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
                        onClick = { onConfirm(selectedAccountId, note.trim()) },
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

@Composable
fun ContactLedgerContent(
    contact: Contact,
    debts: List<LoanDebt>,
    accounts: List<AccountWithBalance>,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onRecordPayment: (LoanDebt) -> Unit,
    onSettleFull: (LoanDebt) -> Unit,
    onDeleteDebt: (LoanDebt) -> Unit,
    onAddEntryClick: () -> Unit,
    onUpdateContactPhone: ((Contact, String) -> Unit)? = null,
    onOpenDebtDetails: (LoanDebt) -> Unit = {}
) {
    val isBn = isBangla
    val context = LocalContext.current
    var showEditPhoneDialog by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf(DebtStatusFilter.ALL) }

    val phoneToCall = contact.phone.ifBlank { debts.firstOrNull { it.phone.isNotBlank() }?.phone ?: "" }

    val allCount = debts.size
    val unpaidCount = debts.count { !it.isSettled }
    val settledCount = debts.count { it.isSettled }

    val filteredDebts = remember(debts, selectedStatus) {
        when (selectedStatus) {
            DebtStatusFilter.ALL -> debts
            DebtStatusFilter.UNPAID -> debts.filter { !it.isSettled }
            DebtStatusFilter.PAID -> debts.filter { it.isSettled }
        }.sortedWith(
            compareBy<LoanDebt> { it.isSettled }
                .thenByDescending { it.dueDate ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAt }
        )
    }

    if (showEditPhoneDialog) {
        EditContactPhoneDialog(
            contact = contact,
            isBangla = isBn,
            onDismiss = { showEditPhoneDialog = false },
            onSave = { newPhone ->
                onUpdateContactPhone?.invoke(contact, newPhone)
                showEditPhoneDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Contact Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (phoneToCall.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { ContactUtils.dialPhoneNumber(context, phoneToCall, isBn) }
                                        .padding(vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = IncomeGreen
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = phoneToCall,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = IncomeGreen
                                    )
                                }
                            } else {
                                Text(
                                    text = if (isBn) "কোনো ফোন নম্বর যুক্ত নেই" else "No phone number linked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (phoneToCall.isNotBlank()) {
                            Button(
                                onClick = { ContactUtils.dialPhoneNumber(context, phoneToCall, isBn) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IncomeGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("contact_details_call_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = if (isBn) "কল করুন" else "Call",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "কল করুন" else "Call",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else if (onUpdateContactPhone != null) {
                            OutlinedButton(
                                onClick = { showEditPhoneDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("contact_details_add_phone_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContactPhone,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "নম্বর যুক্ত করুন" else "Add Phone",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = onAddEntryClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("contact_details_add_entry_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "এন্ট্রি যোগ করুন" else "Add Entry",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Status Filter Tabs inside Contact Ledger
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_debt_status_tabs")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DebtStatusFilter.values().forEach { filter ->
                        val isSelected = selectedStatus == filter
                        val count = when (filter) {
                            DebtStatusFilter.ALL -> allCount
                            DebtStatusFilter.UNPAID -> unpaidCount
                            DebtStatusFilter.PAID -> settledCount
                        }
                        val (badgeBg, badgeTextColor) = when (filter) {
                            DebtStatusFilter.ALL -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                            DebtStatusFilter.UNPAID -> Color(0xFFFEF3C7) to Color(0xFFB45309)
                            DebtStatusFilter.PAID -> Color(0xFFDCFCE7) to Color(0xFF15803D)
                        }

                        Surface(
                            onClick = { selectedStatus = filter },
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contact_tab_${filter.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isBn) filter.labelBn else filter.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = badgeBg
                                ) {
                                    Text(
                                        text = if (useBnDigits) Formatters.toBanglaDigits(count.toString()) else count.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeTextColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "লেনদেনের হিসাবসমূহ" else "Entries List",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (filteredDebts.isEmpty()) {
            item {
                val emptyTitle = when (selectedStatus) {
                    DebtStatusFilter.ALL -> Localization.getString(Localization.Key.EMPTY_DEBTS, isBn)
                    DebtStatusFilter.UNPAID -> if (isBn) "কোনো বাকি নেই!" else "No Pending Debts!"
                    DebtStatusFilter.PAID -> if (isBn) "কোনো পরিশোধিত হিসাব নেই" else "No Settled Debts"
                }
                val emptyDesc = when (selectedStatus) {
                    DebtStatusFilter.ALL -> if (isBn) "এই কন্টাক্টের কোনো হিসাব পাওয়া যায়নি।" else "No debt or loan records found for this contact."
                    DebtStatusFilter.UNPAID -> if (isBn) "এই কন্টাক্টের সব দেনা-পাওনা পরিশোধ সম্পন্ন হয়েছে।" else "All debt records for this contact are settled."
                    DebtStatusFilter.PAID -> if (isBn) "এখনো এই কন্টাক্টের কোনো ঋণ বা ধার সম্পূর্ণ পরিশোধ হয়নি।" else "No fully settled records yet for this contact."
                }
                EmptyStateView(
                    icon = if (selectedStatus == DebtStatusFilter.UNPAID) Icons.Default.CheckCircle else Icons.Default.People,
                    title = emptyTitle,
                    description = emptyDesc,
                    actionLabel = if (isBn) "+ এন্ট্রি যোগ করুন" else "+ Add Entry",
                    onActionClick = onAddEntryClick
                )
            }
        } else {
            items(filteredDebts, key = { it.id }) { debt ->
                LoanDebtItemCard(
                    debt = debt,
                    isBangla = isBn,
                    useBnDigits = useBnDigits,
                    hideBalances = hideBalances,
                    currencySymbol = currencySymbol,
                    onRecordPayment = { onRecordPayment(debt) },
                    onSettleFull = { onSettleFull(debt) },
                    onDelete = { onDeleteDebt(debt) },
                    onCallContact = if (phoneToCall.isNotBlank()) {
                        { ContactUtils.dialPhoneNumber(context, phoneToCall, isBn) }
                    } else null,
                    showContactInfo = false,
                    onClick = { onOpenDebtDetails(debt) }
                )
            }
        }
    }
}

@Composable
fun LoanDebtItemCard(
    debt: LoanDebt,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onRecordPayment: () -> Unit,
    onSettleFull: () -> Unit,
    onDelete: () -> Unit,
    onCallContact: (() -> Unit)? = null,
    showContactInfo: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val isBn = isBangla
    val isOwedToMe = debt.type == DebtType.OWED_TO_ME
    val mainColor = if (isOwedToMe) IncomeGreen else ExpenseRed
    val progress = if (debt.isSettled) 1f else if (debt.amount > 0) (debt.paidAmount / debt.amount).toFloat().coerceIn(0f, 1f) else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onClick() }
                } else Modifier
            )
            .testTag("loan_debt_card_${debt.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Direction Badge and Status Indicator Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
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
                            text = if (isOwedToMe) (if (isBn) "দিলাম (পাওনা)" else "Gave Money") else (if (isBn) "নিলাম (দেনা)" else "Took Money"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // The Status Badge
                DebtStatusBadge(
                    isSettled = debt.isSettled,
                    paidAmount = debt.paidAmount,
                    amount = debt.amount,
                    dueDate = debt.dueDate,
                    isBangla = isBn,
                    modifier = Modifier.testTag("debt_status_badge_${debt.id}")
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_debt_${debt.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = if (isBn) "মুছুন" else "Delete",
                        tint = ExpenseRed.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Contact / Person Row (when showContactInfo is true)
            if (showContactInfo) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = debt.personName.firstOrNull()?.uppercase() ?: "P",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = debt.personName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (debt.phone.isNotBlank()) {
                            Text(
                                text = debt.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (debt.phone.isNotBlank() && onCallContact != null) {
                        IconButton(
                            onClick = onCallContact,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("call_debt_person_${debt.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = if (isBn) "কল করুন" else "Call",
                                tint = IncomeGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Amount Details Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = if (debt.isSettled) (if (isBn) "পরিশোধিত পরিমাণ" else "Settled Amount") else (if (isBn) "বাকি পরিমাণ" else "Remaining"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = if (debt.isSettled) debt.amount else debt.remainingAmount,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (debt.isSettled) Color(0xFF15803D) else mainColor
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isBn) "মূল পরিমাণ" else "Total Amount",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = debt.amount,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Progress Bar Section
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "পরিশোধের অগ্রগতি" else "Repayment Progress",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (debt.isSettled) Color(0xFF15803D) else mainColor
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (debt.isSettled) Color(0xFF15803D) else mainColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (!debt.isSettled && debt.paidAmount > 0.0) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${if (isBn) "পরিশোধ হয়েছে:" else "Paid:"} ${Formatters.formatAmount(debt.paidAmount, currencySymbol, useBnDigits)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IncomeGreen,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${if (isBn) "বাকি আছে:" else "Left:"} ${Formatters.formatAmount(debt.remainingAmount, currencySymbol, useBnDigits)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (debt.isRecordOnly) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("record_only_badge_${debt.id}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBn) "শুধু রেকর্ড (লেনদেন ছাড়া)" else "Record Only (No Transaction)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Formatters.formatDate(debt.createdAt, isBn),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Due Date & Note
            if (debt.dueDate != null) {
                Spacer(modifier = Modifier.height(8.dp))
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
                        text = "${if (isBn) "পরিশোধের শেষ তারিখ:" else "Due:"} ${Formatters.formatDate(debt.dueDate, isBn)}${if (isOverdue) " (" + (if (isBn) "মেয়াদ শেষ" else "Overdue") + ")" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverdue) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            if (debt.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = debt.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Transaction History Tap Row
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                onClick = { onClick?.invoke() },
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("loan_card_history_btn_${debt.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "লেনদেন ও কিস্তির ইতিহাস দেখুন" else "View Transaction & Payment History",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Action Buttons for Unpaid debts
            if (!debt.isSettled) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onRecordPayment,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("record_payment_${debt.id}"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = mainColor,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "টাকা পরিশোধ লিখুন" else "Record Payment",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onSettleFull,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("settle_full_${debt.id}"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF15803D).copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF15803D)
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF15803D)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "পুরো শোধ" else "Mark Settled",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFDCFCE7).copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBn) "এই হিসাবটি সম্পূর্ণ পরিশোধিত হয়েছে।" else "This debt is fully paid and settled.",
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanDetailsBottomSheet(
    debt: LoanDebt,
    repayments: List<LoanRepayment>,
    accounts: List<AccountWithBalance>,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onRecordPayment: () -> Unit,
    onSettleFull: () -> Unit,
    onDeleteDebt: () -> Unit,
    onDeleteRepayment: (LoanRepayment) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isBn = isBangla
    val context = LocalContext.current
    val isOwedToMe = debt.type == DebtType.OWED_TO_ME
    val mainColor = if (isOwedToMe) IncomeGreen else ExpenseRed
    val progress = if (debt.isSettled) 1f else if (debt.amount > 0) (debt.paidAmount / debt.amount).toFloat().coerceIn(0f, 1f) else 0f

    // Sort repayments oldest to newest to compute running remaining balance accurately
    val sortedRepaymentsAsc = remember(repayments) {
        repayments.sortedBy { it.dateTimestamp }
    }

    // Map each repayment with its installment index and remaining balance after it
    val repaymentItemsWithBalance = remember(sortedRepaymentsAsc, debt.amount) {
        var accumulated = 0.0
        sortedRepaymentsAsc.mapIndexed { index, rep ->
            accumulated += rep.amount
            val remainingAfter = (debt.amount - accumulated).coerceAtLeast(0.0)
            Triple(index + 1, rep, remainingAfter)
        }.reversed() // Show newest installment on top of the list
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.imePadding().testTag("loan_details_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            // Header Row: Contact info + Close button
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
                                .clickable { ContactUtils.dialPhoneNumber(context, debt.phone, isBn) }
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

                if (debt.phone.isNotBlank()) {
                    IconButton(
                        onClick = { ContactUtils.dialPhoneNumber(context, debt.phone, isBn) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = if (isBn) "কল করুন" else "Call",
                            tint = IncomeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isBn) "বন্ধ করুন" else "Close"
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Financial Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Badge row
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
                                    text = if (isOwedToMe) (if (isBn) "দিলাম (পাওনা)" else "Gave Money") else (if (isBn) "নিলাম (দেনা)" else "Took Money"),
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
                            isBangla = isBn
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (debt.isSettled) (if (isBn) "পরিশোধিত হিসাব" else "Settled Balance") else (if (isBn) "বর্তমান বাকি পরিমাণ" else "Current Remaining Balance"),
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

                    // 3 metrics: Principal, Paid, Left
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isBn) "মূল ঋণ" else "Principal",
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
                                text = if (isBn) "পরিশোধ হয়েছে" else "Total Paid",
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
                                text = if (isBn) "বাকি আছে" else "Left",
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

                    // Progress bar
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (debt.isSettled) Color(0xFF15803D) else mainColor,
                        trackColor = MaterialTheme.colorScheme.surface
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
                                text = "${if (isBn) "পরিশোধের শেষ তারিখ:" else "Due:"} ${Formatters.formatDate(debt.dueDate, isBn)}${if (isOverdue) " (" + (if (isBn) "মেয়াদ শেষ" else "Overdue") + ")" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOverdue) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Transaction History Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Repayment Installments (Newest to Oldest)
            if (repaymentItemsWithBalance.isNotEmpty()) {
                Text(
                    text = if (isBn) "পরিশোধের কিস্তিসমূহ (${repaymentItemsWithBalance.size})" else "Repayment Installments (${repaymentItemsWithBalance.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                repaymentItemsWithBalance.forEach { (instNum, rep, remainingAfter) ->
                    val accName = accounts.find { it.account.id == rep.accountId }?.account?.name
                        ?: (if (isBn) "প্রধান অ্যাকাউন্ট" else "Main Account")

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("repayment_history_card_${rep.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = IncomeGreen.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (isBn) "কিস্তি #$instNum" else "Installment #$instNum",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = IncomeGreen,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = Formatters.formatDateTime(rep.dateTimestamp, isBn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    onClick = { onDeleteRepayment(rep) },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("delete_repayment_${rep.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = if (isBn) "কিস্তি মুছুন" else "Delete Installment",
                                        tint = ExpenseRed.copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                        amount = rep.amount,
                                        currencySymbol = currencySymbol,
                                        useBanglaDigits = useBnDigits,
                                        hideBalances = hideBalances,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = IncomeGreen
                                    )
                                }

                                Text(
                                    text = "${if (isBn) "বাকি:" else "Remaining:"} ${Formatters.formatAmount(remainingAfter, currencySymbol, useBnDigits)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Payment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = accName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (rep.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = rep.note,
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

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Initial Loan Disbursement Item
            Text(
                text = if (isBn) "মূল ঋণ শুরু" else "Initial Loan Disbursement",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            val initialAccName = accounts.find { it.account.id == debt.accountId }?.account?.name
                ?: (if (isBn) "প্রধান অ্যাকাউন্ট" else "Main Account")

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("initial_loan_record_${debt.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (debt.type == DebtType.OWED_TO_ME) (if (isBn) "মূল ধার প্রদান" else "Initial Loan Given") else (if (isBn) "মূল ধার গ্রহণ" else "Initial Loan Taken"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Formatters.formatDateTime(debt.createdAt, isBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (isBn) "শুরু" else "Start",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                        if (isBn) "শুধু রেকর্ড (লেনদেন ছাড়া)" else "Record Only"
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
                            text = "${if (isBn) "নোট:" else "Note:"} ${debt.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            if (!debt.isSettled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onDismiss()
                            onRecordPayment()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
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
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "টাকা পরিশোধ লিখুন" else "Record Payment",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onSettleFull()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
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
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF15803D)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "পুরো শোধ করুন" else "Mark Settled",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFDCFCE7).copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBn) "এই হিসাবটি সম্পূর্ণ পরিশোধিত ও সমাপ্ত হয়েছে।" else "This debt is fully paid and settled.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Delete full loan record button
            TextButton(
                onClick = {
                    onDismiss()
                    onDeleteDebt()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("loan_details_delete_debt_btn"),
                colors = ButtonDefaults.textButtonColors(contentColor = ExpenseRed)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBn) "পুরো ধার/দেনার হিসাব মুছে ফেলুন" else "Delete Entire Loan/Debt Record",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// -------------------------------------------------------------
// SHOP CREDIT (দোকান বাকি) CONTENT & VENDOR MANAGEMENT
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopCreditOverviewContent(
    vendors: List<Vendor>,
    purchases: List<ShopCreditPurchase>,
    totalOwed: Double,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onVendorClick: (Long) -> Unit,
    onAddCreditClick: () -> Unit,
    onAddNewVendorClick: () -> Unit = {},
    onArchiveVendor: (Long, Boolean) -> Unit
) {
    val isBn = isBangla
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var sortBy by remember { mutableStateOf(0) } // 0: Highest Balance, 1: Alphabetical, 2: Most Recent

    val activeVendors = remember(vendors) { vendors.filter { !it.isArchived } }
    val archivedVendors = remember(vendors) { vendors.filter { it.isArchived } }
    var isArchivedExpanded by remember { mutableStateOf(false) }

    val vendorSummaries = remember(activeVendors, purchases, searchQuery, selectedTag, sortBy) {
        val summaries = activeVendors.map { vendor ->
            val vPurchases = purchases.filter { it.vendorId == vendor.id }
            val owed = vPurchases.filter { !it.isSettled }.sumOf { it.remainingAmount }
            val lastActive = vPurchases.maxOfOrNull { it.dateTimestamp } ?: vendor.createdAt
            Triple(vendor, owed, lastActive)
        }

        val owedVendorsCount = summaries.count { it.second > 0 }
        val totalVendorsCount = summaries.size

        val filtered = summaries.filter { (vendor, _, _) ->
            val matchesSearch = vendor.name.contains(searchQuery, true) || vendor.phone.contains(searchQuery, true) || vendor.categoryTag.contains(searchQuery, true)
            val matchesTag = selectedTag == null || vendor.categoryTag.equals(selectedTag, true)
            matchesSearch && matchesTag
        }

        val sorted = when (sortBy) {
            0 -> filtered.sortedByDescending { it.second } // Highest Balance
            1 -> filtered.sortedBy { it.first.name } // Alphabetical
            2 -> filtered.sortedByDescending { it.third } // Most Recently Active
            else -> filtered
        }

        Triple(sorted, owedVendorsCount, totalVendorsCount)
    }

    val (displaySummaries, owedVendorsCount, totalVendorsCount) = vendorSummaries

    val archivedSummaries = remember(archivedVendors, purchases, searchQuery) {
        val summaries = archivedVendors.map { vendor ->
            val vPurchases = purchases.filter { it.vendorId == vendor.id }
            val owed = vPurchases.filter { !it.isSettled }.sumOf { it.remainingAmount }
            val lastActive = vPurchases.maxOfOrNull { it.dateTimestamp } ?: vendor.createdAt
            Triple(vendor, owed, lastActive)
        }
        if (searchQuery.isBlank()) {
            summaries
        } else {
            summaries.filter { (vendor, _, _) ->
                vendor.name.contains(searchQuery, true) || vendor.phone.contains(searchQuery, true) || vendor.categoryTag.contains(searchQuery, true)
            }
        }
    }

    val availableTags = remember(activeVendors) {
        activeVendors.map { it.categoryTag }.filter { it.isNotBlank() }.distinct()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Header Card (Flat card with border, no soft red fill)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBn) "মোট দোকান বাকি" else "Total Shop Credit Owed",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ExpenseRed
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (isBn) "$owedVendorsCount টি দোকান / মোট $totalVendorsCount টি" else "Owed to $owedVendorsCount of $totalVendorsCount vendors",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseRed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    CurrencyAmountText(
                        amount = totalOwed,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed
                    )
                }
            }
        }

        // Section Title & Add New Shop Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "দোকানের তালিকা" else "Shop Directory",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = onAddNewVendorClick,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isBn) "নতুন শপ" else "Add Shop", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Search Bar & Sort Dropdown
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (isBn) "দোকান খুঁজুন..." else "Search vendors...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                var sortExpanded by remember { mutableStateOf(false) }
                Box {
                    IconButton(
                        onClick = { sortExpanded = true },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .size(50.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = "Sort", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isBn) "সর্বোচ্চ বাকি" else "Highest Balance") },
                            onClick = { sortBy = 0; sortExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isBn) "নামানুসারে" else "Alphabetical") },
                            onClick = { sortBy = 1; sortExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isBn) "সাম্প্রতিক সক্রিয়" else "Most Recently Active") },
                            onClick = { sortBy = 2; sortExpanded = false }
                        )
                    }
                }
            }
        }

        // Optional Tag Filters Horizontally
        if (availableTags.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTag == null,
                        onClick = { selectedTag = null },
                        label = { Text(Localization.getString(Localization.Key.ALL, isBn)) }
                    )
                    availableTags.forEach { tag ->
                        FilterChip(
                            selected = selectedTag.equals(tag, true),
                            onClick = { selectedTag = if (selectedTag.equals(tag, true)) null else tag },
                            label = { Text(tag) }
                        )
                    }
                }
            }
        }

        // Vendors List or Empty State using EmptyStateView
        if (activeVendors.isEmpty() && archivedVendors.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.Store,
                    title = if (isBn) "কোনো দোকান বাকি নেই" else "No shop credit recorded",
                    description = if (isBn) "মুদির দোকান, ফার্মেসি বা অন্যান্য দোকানের বাকি হিসাব রাখুন।" else "Keep track of credit purchases from local grocery, pharmacy, or retail stores.",
                    actionLabel = if (isBn) "+ দোকান বাকি যোগ করুন" else "+ Add Shop Credit",
                    onActionClick = onAddCreditClick
                )
            }
        } else {
                if (activeVendors.isEmpty() && archivedVendors.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isBn) "কোনো সক্রিয় দোকান বাকি নেই (সবগুলো আর্কাইভ করা)" else "No active shop credits (all shops are archived)",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (displaySummaries.isEmpty() && activeVendors.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isBn) "অনুসন্ধানের সাথে কোনো দোকান মেলেনি" else "No shops match the search",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(displaySummaries, key = { it.first.id }) { (vendor, owedAmount, lastActive) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onVendorClick(vendor.id) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Store,
                                        contentDescription = null,
                                        tint = if (owedAmount > 0) ExpenseRed else IncomeGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = vendor.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val tag = if (vendor.categoryTag.isNotBlank()) vendor.categoryTag else if (isBn) "সাধারণ দোকান" else "General Store"
                                    val subtitle = if (vendor.phone.isNotBlank()) "$tag • ${vendor.phone}" else tag
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (vendor.phone.isNotBlank()) {
                                    val context = LocalContext.current
                                    IconButton(
                                        onClick = { ContactUtils.dialPhoneNumber(context, vendor.phone, isBn) },
                                        modifier = Modifier.size(36.dp).testTag("quick_call_vendor_${vendor.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = if (isBn) "কল করুন" else "Call",
                                            tint = IncomeGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    CurrencyAmountText(
                                        amount = owedAmount,
                                        currencySymbol = currencySymbol,
                                        useBanglaDigits = useBnDigits,
                                        hideBalances = hideBalances,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (owedAmount > 0) ExpenseRed else IncomeGreen
                                    )
                                    Text(
                                        text = if (owedAmount > 0) (if (isBn) "বাকি আছে" else "Owed") else (if (isBn) "পরিশোধিত" else "Settled"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (owedAmount > 0) ExpenseRed else IncomeGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // ARCHIVED SHOPS SECTION
                if (archivedVendors.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { isArchivedExpanded = !isArchivedExpanded }
                                .testTag("archived_shops_toggle"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Archive,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = Localization.getString(Localization.Key.ARCHIVED_SHOPS, isBn),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ) {
                                                val countStr = archivedVendors.size.toString()
                                                Text(
                                                    text = if (useBnDigits) Formatters.toBanglaDigits(countStr) else countStr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = Localization.getString(Localization.Key.ARCHIVED_SHOPS_SUBTITLE, isBn),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (isArchivedExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isArchivedExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (isArchivedExpanded) {
                        items(archivedSummaries, key = { "archived_vendor_${it.first.id}" }) { (vendor, owedAmount, _) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onVendorClick(vendor.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Store,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = vendor.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                            ) {
                                                Text(
                                                    text = Localization.getString(Localization.Key.ARCHIVED_BADGE, isBn),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        val tag = if (vendor.categoryTag.isNotBlank()) vendor.categoryTag else if (isBn) "সাধারণ দোকান" else "General Store"
                                        val subtitle = if (vendor.phone.isNotBlank()) "$tag • ${vendor.phone}" else tag
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        CurrencyAmountText(
                                            amount = owedAmount,
                                            currencySymbol = currencySymbol,
                                            useBanglaDigits = useBnDigits,
                                            hideBalances = hideBalances,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (owedAmount > 0) ExpenseRed else IncomeGreen
                                        )
                                        Text(
                                            text = if (owedAmount > 0) (if (isBn) "বাকি আছে" else "Owed") else (if (isBn) "পরিশোধিত" else "Settled"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (owedAmount > 0) ExpenseRed else IncomeGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    IconButton(
                                        onClick = { onArchiveVendor(vendor.id, false) },
                                        modifier = Modifier.size(36.dp).testTag("restore_vendor_${vendor.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Unarchive,
                                            contentDescription = Localization.getString(Localization.Key.UNARCHIVE, isBn),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                    }
                }
            }
        }
    }
}

@Composable
fun VendorLedgerContent(
    vendor: Vendor,
    purchases: List<ShopCreditPurchase>,
    payments: List<ShopCreditPayment>,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onSettleClick: () -> Unit,
    onAddPurchaseClick: () -> Unit,
    onArchiveVendor: (Long, Boolean) -> Unit,
    onEditPhoneClick: (() -> Unit)? = null
) {
    val isBn = isBangla
    val context = LocalContext.current
    val totalRemaining = purchases.filter { !it.isSettled }.sumOf { it.remainingAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (vendor.isArchived) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Archive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "এই দোকানটি বর্তমানে আর্কাইভ করা আছে" else "This shop is currently archived",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            TextButton(
                                onClick = { onArchiveVendor(vendor.id, false) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Unarchive,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = Localization.getString(Localization.Key.UNARCHIVE, isBn),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vendor.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (vendor.phone.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { ContactUtils.dialPhoneNumber(context, vendor.phone, isBn) }
                                    .padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = IncomeGreen
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = vendor.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IncomeGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Text(
                                text = if (isBn) "কোনো ফোন নম্বর যুক্ত নেই" else "No phone number linked",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (vendor.locationNote.isNotBlank()) {
                            Text(
                                text = vendor.locationNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons for phone: Call or Add Phone, matching debtor/creditor (ContactLedgerContent)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (vendor.phone.isNotBlank()) {
                        Button(
                            onClick = { ContactUtils.dialPhoneNumber(context, vendor.phone, isBn) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IncomeGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("vendor_details_call_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = if (isBn) "কল করুন" else "Call",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "কল করুন" else "Call",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (onEditPhoneClick != null) {
                            OutlinedButton(
                                onClick = onEditPhoneClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("vendor_details_edit_phone_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "নম্বর এডিট" else "Edit Phone",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else if (onEditPhoneClick != null) {
                        OutlinedButton(
                            onClick = onEditPhoneClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("vendor_details_add_phone_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "ফোন নম্বর যুক্ত করুন" else "Add Phone Number",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = if (isBn) "মোট বাকি" else "Total Owed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CurrencyAmountText(
                            amount = totalRemaining,
                            currencySymbol = currencySymbol,
                            useBanglaDigits = useBnDigits,
                            hideBalances = hideBalances,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ExpenseRed
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onAddPurchaseClick,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "নতুন বাকি" else "Add")
                        }

                        if (totalRemaining > 0) {
                            Button(
                                onClick = onSettleClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen)
                            ) {
                                Text(if (isBn) "বাকি শোধ" else "Settle")
                            }
                        }
                    }
                }
            }
        }
    }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "ক্রয় ও পেমেন্ট ইতিহাস" else "History Ledger",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (purchases.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.Store,
                    title = if (isBn) "কোনো ক্রয়ের ইতিহাস নেই" else "No purchases recorded",
                    description = if (isBn) "এই দোকানের নতুন বাকি বা কেনাকাটা যোগ করুন।" else "No shop credit purchases found for this vendor.",
                    actionLabel = if (isBn) "+ নতুন বাকি যোগ করুন" else "+ Add Purchase",
                    onActionClick = onAddPurchaseClick
                )
            }
        } else {
            items(purchases, key = { it.id }) { purchase ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = Formatters.formatDate(purchase.dateTimestamp, isBn),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (purchase.isSettled) {
                                    Text(
                                        text = if (isBn) "পরিশোধিত" else "Settled",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = IncomeGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (purchase.note.isNotBlank()) purchase.note else if (isBn) "বাকি পণ্য ক্রয়" else "Credit Purchase",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                CurrencyAmountText(
                                    amount = purchase.amount,
                                    currencySymbol = currencySymbol,
                                    useBanglaDigits = useBnDigits,
                                    hideBalances = hideBalances,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseRed
                                )
                            }
                        }
                    }
            }
        }
    }
}

// Bottom Sheets Implementation
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanEntryBottomSheet(
    contacts: List<Contact>,
    accounts: List<com.plusemon.hisab.ui.viewmodel.AccountWithBalance>,
    initialContactId: Long?,
    initialType: DebtType = DebtType.OWED_TO_ME,
    isBangla: Boolean,
    currencySymbol: String = "৳",
    onDismiss: () -> Unit,
    onSave: (contactId: Long?, personName: String, accountId: Long, amount: Double, type: DebtType, dueDate: Long?, note: String, phone: String, createdAt: Long, isRecordOnly: Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialPageIndex = if (initialType == DebtType.I_OWE) 1 else 0
    val pagerState = rememberPagerState(initialPage = initialPageIndex) { 2 }

    var name by remember { mutableStateOf(contacts.find { it.id == initialContactId }?.name ?: "") }
    var phone by remember { mutableStateOf(contacts.find { it.id == initialContactId }?.phone ?: "") }
    var selectedPhotoUri by remember {
        mutableStateOf(
            contacts.find { it.id == initialContactId }?.let {
                ContactUtils.findContactPhotoUri(context, it.name, it.phone)
            }
        )
    }
    var amountText by remember { mutableStateOf("") }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.account?.id ?: 0L) }
    var isRecordOnly by remember { mutableStateOf(false) }
    var loanDateTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    val quickAmounts = listOf(500, 1000, 2000, 5000, 10000)

    var phoneOptionsForSelection by remember { mutableStateOf<List<ContactPhoneOption>?>(null) }
    var pendingContactName by remember { mutableStateOf("") }
    var pendingContactPhotoUri by remember { mutableStateOf<String?>(null) }

    val extraContactSuggestions = remember(contacts) {
        contacts.filter { it.name.isNotBlank() && it.phone.isNotBlank() }.map { c ->
            DeviceContactSuggestion(
                contactId = "saved_${c.id}",
                name = c.name,
                phones = listOf(
                    ContactPhoneOption(
                        rawNumber = c.phone,
                        displayNumber = c.phone,
                        typeLabelEn = "Saved",
                        typeLabelBn = "সংরক্ষিত"
                    )
                ),
                photoUri = null
            )
        }
    }

    val applyContactSelection: (String, List<ContactPhoneOption>, String?) -> Unit = { cName, phones, photoUri ->
        if (cName.isNotBlank()) {
            name = cName
        }
        selectedPhotoUri = photoUri
        when {
            phones.isEmpty() -> {
                Toast.makeText(
                    context,
                    Localization.getString(Localization.Key.MSG_NO_PHONE_IN_CONTACT, isBangla),
                    Toast.LENGTH_SHORT
                ).show()
            }
            phones.size == 1 -> {
                phone = phones.first().rawNumber
            }
            else -> {
                pendingContactName = cName
                pendingContactPhotoUri = photoUri
                phoneOptionsForSelection = phones
            }
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val result = ContactUtils.extractContact(context, uri)
            if (result != null) {
                applyContactSelection(result.name, result.phones, result.photoUri)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        contactPickerLauncher.launch(null)
    }

    val onPickContactClick = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        } else {
            contactPickerLauncher.launch(null)
        }
    }

    if (phoneOptionsForSelection != null) {
        SelectContactPhoneDialog(
            contactName = pendingContactName,
            options = phoneOptionsForSelection!!,
            isBangla = isBangla,
            photoUri = pendingContactPhotoUri,
            onSelectPhone = { selected ->
                phone = selected.rawNumber
                phoneOptionsForSelection = null
            },
            onDismiss = {
                phoneOptionsForSelection = null
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = loanDateTimestamp
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtcMillis ->
                            val calendar = Calendar.getInstance()
                            calendar.timeInMillis = loanDateTimestamp
                            val hour = calendar.get(Calendar.HOUR_OF_DAY)
                            val minute = calendar.get(Calendar.MINUTE)

                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            utcCal.timeInMillis = selectedUtcMillis
                            val year = utcCal.get(Calendar.YEAR)
                            val month = utcCal.get(Calendar.MONTH)
                            val day = utcCal.get(Calendar.DAY_OF_MONTH)

                            val localCal = Calendar.getInstance()
                            localCal.set(year, month, day, hour, minute)
                            loanDateTimestamp = localCal.timeInMillis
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isBangla) "ধার / দেনার হিসাব" else "Record Loan / Debt",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isBangla) "টাকা দেওয়া বা নেওয়ার হিসাব রাখুন" else "Track lending or borrowing with contacts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Swipeable Tab Indicator (Gave Money vs Took Money)
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = Color.Transparent,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[pagerState.currentPage])
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
                            color = if (pagerState.currentPage == 0) IncomeGreen else ExpenseRed,
                            height = 3.dp
                        )
                    },
                    divider = {}
                ) {
                    Tab(
                        selected = pagerState.currentPage == 0,
                        onClick = {
                            coroutineScope.launch { pagerState.animateScrollToPage(0) }
                        },
                        modifier = Modifier.testTag("tab_gave_money"),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = if (pagerState.currentPage == 0) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "টাকা দিলাম (পাবো)" else "Gave Money",
                                    fontWeight = if (pagerState.currentPage == 0) FontWeight.Bold else FontWeight.Medium,
                                    color = if (pagerState.currentPage == 0) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    )
                    Tab(
                        selected = pagerState.currentPage == 1,
                        onClick = {
                            coroutineScope.launch { pagerState.animateScrollToPage(1) }
                        },
                        modifier = Modifier.testTag("tab_took_money"),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = if (pagerState.currentPage == 1) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "টাকা নিলাম (দেবো)" else "Took Money",
                                    fontWeight = if (pagerState.currentPage == 1) FontWeight.Bold else FontWeight.Medium,
                                    color = if (pagerState.currentPage == 1) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pager content with Horizontal Swipe
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val isGave = page == 0
                val accentColor = if (isGave) IncomeGreen else ExpenseRed

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 32.dp)
                        .navigationBarsPadding()
                ) {
                    // Existing quick contact chips if available (integrated directly above person name)
                    if (contacts.isNotEmpty()) {
                        Text(
                            text = if (isBangla) "সাম্প্রতিক কন্টাক্টসমূহ:" else "Recent Contacts:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(end = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(contacts.take(8), key = { it.id }) { contact ->
                                val chipPhotoUri = remember(contact.name, contact.phone) {
                                    ContactUtils.findContactPhotoUri(context, contact.name, contact.phone)
                                }
                                FilterChip(
                                    selected = name == contact.name,
                                    onClick = {
                                        name = contact.name
                                        if (contact.phone.isNotBlank()) {
                                            phone = contact.phone
                                        }
                                        selectedPhotoUri = chipPhotoUri
                                    },
                                    leadingIcon = {
                                        if (!chipPhotoUri.isNullOrBlank()) {
                                            ContactAvatar(
                                                name = contact.name,
                                                photoUri = chipPhotoUri,
                                                size = 18.dp
                                            )
                                        } else {
                                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(14.dp))
                                        }
                                    },
                                    label = { Text(contact.name, fontSize = 12.sp) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Person Name Input with Inline Contact Search & Photo Dropdown
                    ContactSearchDropdownField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isBlank()) selectedPhotoUri = null
                        },
                        label = { Text(if (isBangla) "ব্যক্তির নাম *" else "Person Name *") },
                        placeholder = { Text(if (isBangla) "নাম লিখে ফোনের কন্টাক্ট সার্চ করুন..." else "Search phone contacts by name...") },
                        isPhoneField = false,
                        isBangla = isBangla,
                        selectedPhotoUri = selectedPhotoUri,
                        defaultLeadingIcon = Icons.Default.Person,
                        onPickExternalContact = onPickContactClick,
                        externalPickButtonTestTag = if (isGave) "pick_contact_btn_gave" else "pick_contact_btn_took",
                        fieldTestTag = "person_name_input",
                        extraSuggestions = extraContactSuggestions,
                        onContactSelected = { suggestion ->
                            applyContactSelection(suggestion.name, suggestion.phones, suggestion.photoUri)
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mobile Number Input with Inline Contact Search & Photo Dropdown
                    ContactSearchDropdownField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(if (isBangla) "মোবাইল নম্বর (ঐচ্ছিক)" else "Phone Number (Optional)") },
                        placeholder = { Text(if (isBangla) "নম্বর বা নাম দিয়ে সার্চ করুন..." else "Search by phone or name...") },
                        isPhoneField = true,
                        isBangla = isBangla,
                        selectedPhotoUri = null,
                        defaultLeadingIcon = Icons.Default.Phone,
                        onPickExternalContact = onPickContactClick,
                        fieldTestTag = "person_phone_input",
                        extraSuggestions = extraContactSuggestions,
                        onContactSelected = { suggestion ->
                            applyContactSelection(suggestion.name, suggestion.phones, suggestion.photoUri)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Record-Only Toggle (Historical loan without affecting account balance or ledger)
                    Surface(
                        onClick = { isRecordOnly = !isRecordOnly },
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
                            .testTag("record_only_toggle_card")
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
                                        text = if (isBangla) "পুরোনো ধার / শুধু রেকর্ড" else "Old Loan / Record Only",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRecordOnly) accentColor else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBangla) {
                                            "কোনো লেনদেন ছাড়া শুধু ধারের হিসাব রাখুন"
                                        } else {
                                            "Save record without creating a transaction"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = isRecordOnly,
                                onCheckedChange = { isRecordOnly = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = accentColor
                                ),
                                modifier = Modifier.testTag("record_only_switch")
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
                                text = if (isBangla) {
                                    "কোনো অ্যাকাউন্ট ব্যালেন্স পরিবর্তন হবে না। পরবর্তীতে পরিশোধের সময় স্বাভাবিক লেনদেন হবে।"
                                } else {
                                    "No account balance will change. Future repayments will record normally."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Account Selector (hidden when Record-Only mode is enabled)
                    AnimatedVisibility(
                        visible = !isRecordOnly && accounts.isNotEmpty(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (isGave)
                                    (if (isBangla) "কোন অ্যাকাউন্ট থেকে টাকা দিলেন?" else "Which account did you give from?")
                                else
                                    (if (isBangla) "কোন অ্যাকাউন্টে টাকা জমা হলো?" else "Which account was money received in?"),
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
                                    val isSelected = selectedAccountId == acc.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedAccountId = acc.id },
                                        label = {
                                            Text("${acc.name} (${currencySymbol}${accWithBal.balance.toInt()})", fontSize = 12.sp)
                                        },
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

                    // Optional Loan Date Selector
                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loan_date_picker_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = if (isBangla) "তারিখ নির্বাচন" else "Select Date",
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isBangla) "ধারের তারিখ (ঐচ্ছিক)" else "Loan Date (Optional)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = Formatters.formatDate(loanDateTimestamp, isBangla),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Text(
                                text = if (isBangla) "পরিবর্তন" else "Change",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Amount Input
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text(Localization.getString(Localization.Key.AMOUNT, isBangla) + " *") },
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
                            .testTag("amount_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Amount Chips
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(quickAmounts) { amt ->
                            FilterChip(
                                selected = amountText == amt.toString(),
                                onClick = { amountText = amt.toString() },
                                label = { Text("+$currencySymbol$amt", fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Note Input
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(Localization.getString(Localization.Key.NOTE, isBangla)) },
                        placeholder = { Text(if (isBangla) "যেমন: জরুরি ধার, ব্যবসার জন্য" else "e.g. Emergency loan, business") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action Buttons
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
                                if (name.isNotBlank() && amt > 0) {
                                    val matched = contacts.find { it.name.equals(name.trim(), true) }
                                    val activeType = if (isGave) DebtType.OWED_TO_ME else DebtType.I_OWE
                                    val fallbackAccountId = if (selectedAccountId != 0L) {
                                        selectedAccountId
                                    } else {
                                        accounts.firstOrNull()?.account?.id ?: 1L
                                    }
                                    onSave(
                                        matched?.id,
                                        name.trim(),
                                        fallbackAccountId,
                                        amt,
                                        activeType,
                                        null,
                                        note.trim(),
                                        phone.trim(),
                                        loanDateTimestamp,
                                        isRecordOnly
                                    )
                                }
                            },
                            enabled = name.isNotBlank() && (amountText.toDoubleOrNull() ?: 0.0) > 0,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("save_debt_button")
                        ) {
                            Text(
                                text = if (isGave)
                                    (if (isBangla) "টাকা দেওয়া সেভ করুন" else "Save Lent Entry")
                                else
                                    (if (isBangla) "টাকা নেওয়া সেভ করুন" else "Save Borrowed Entry"),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// Backward compatibility forwarder
@Composable
fun AddLoanEntryDialog(
    contacts: List<Contact>,
    accounts: List<com.plusemon.hisab.ui.viewmodel.AccountWithBalance>,
    initialContactId: Long?,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (contactId: Long?, personName: String, accountId: Long, amount: Double, type: DebtType, dueDate: Long?, note: String, phone: String, createdAt: Long, isRecordOnly: Boolean) -> Unit
) {
    AddLoanEntryBottomSheet(
        contacts = contacts,
        accounts = accounts,
        initialContactId = initialContactId,
        isBangla = isBangla,
        onDismiss = onDismiss,
        onSave = onSave
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPaymentBottomSheet(
    debt: LoanDebt,
    accounts: List<com.plusemon.hisab.ui.viewmodel.AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String = "৳",
    onDismiss: () -> Unit,
    onConfirm: (accountId: Long, amount: Double, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf(debt.remainingAmount.toString()) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.account?.id ?: 0L) }
    var note by remember { mutableStateOf("") }
    val isOwedToMe = debt.type == DebtType.OWED_TO_ME

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.imePadding()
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
                Column {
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
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Account selection
            if (accounts.isNotEmpty()) {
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
                            label = { Text("${acc.name} (${currencySymbol}${accWithBal.balance.toInt()})", fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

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
                modifier = Modifier.fillMaxWidth()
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

            Spacer(modifier = Modifier.height(24.dp))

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
                            onConfirm(selectedAccountId, amt, note.trim())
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

// Backward compatibility forwarder
@Composable
fun RecordPaymentDialog(
    debt: LoanDebt,
    accounts: List<com.plusemon.hisab.ui.viewmodel.AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (accountId: Long, amount: Double, note: String) -> Unit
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
fun AddShopCreditBottomSheet(
    vendors: List<Vendor>,
    purchases: List<ShopCreditPurchase>,
    initialVendorId: Long?,
    isBangla: Boolean,
    currencySymbol: String = "৳",
    onDismiss: () -> Unit,
    onSave: (vendorId: Long?, vendorName: String, amount: Double, dueDate: Long?, note: String, phone: String, locationNote: String, tag: String) -> Unit,
    onAddNewVendor: ((name: String, phone: String, locationNote: String, categoryTag: String, onCreated: (Vendor) -> Unit) -> Unit)? = null
) {
    val activeVendors = remember(vendors) { vendors.filter { !it.isArchived } }
    var selectedVendor by remember(vendors, initialVendorId) {
        mutableStateOf(activeVendors.find { it.id == initialVendorId })
    }
    var vendorSearchQuery by remember {
        mutableStateOf(selectedVendor?.name ?: "")
    }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(selectedVendor?.phone ?: "") }
    var locationNote by remember { mutableStateOf(selectedVendor?.locationNote ?: "") }
    var categoryTag by remember { mutableStateOf(selectedVendor?.categoryTag ?: "General") }

    var dropdownExpanded by remember { mutableStateOf(false) }
    var isStoreFocused by remember { mutableStateOf(false) }
    var showCreateVendorBottomSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var phoneOptionsForSelection by remember { mutableStateOf<List<ContactPhoneOption>?>(null) }
    var pendingContactName by remember { mutableStateOf("") }
    var pendingContactPhotoUri by remember { mutableStateOf<String?>(null) }
    var selectedContactPhotoUri by remember { mutableStateOf<String?>(null) }

    val applyShopContactSelection: (String, List<ContactPhoneOption>, String?) -> Unit = { cName, phones, photoUri ->
        if (selectedVendor == null && vendorSearchQuery.isBlank() && cName.isNotBlank()) {
            vendorSearchQuery = cName
        }
        selectedContactPhotoUri = photoUri
        when {
            phones.isEmpty() -> {
                Toast.makeText(
                    context,
                    Localization.getString(Localization.Key.MSG_NO_PHONE_IN_CONTACT, isBangla),
                    Toast.LENGTH_SHORT
                ).show()
            }
            phones.size == 1 -> {
                phone = phones.first().rawNumber
            }
            else -> {
                pendingContactName = cName
                pendingContactPhotoUri = photoUri
                phoneOptionsForSelection = phones
            }
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val result = ContactUtils.extractContact(context, uri)
            if (result != null) {
                applyShopContactSelection(result.name, result.phones, result.photoUri)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        contactPickerLauncher.launch(null)
    }

    val onPickContactClick = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        } else {
            contactPickerLauncher.launch(null)
        }
    }

    if (phoneOptionsForSelection != null) {
        SelectContactPhoneDialog(
            contactName = pendingContactName,
            options = phoneOptionsForSelection!!,
            isBangla = isBangla,
            photoUri = pendingContactPhotoUri,
            onSelectPhone = { selected ->
                phone = selected.rawNumber
                phoneOptionsForSelection = null
            },
            onDismiss = {
                phoneOptionsForSelection = null
            }
        )
    }

    if (showCreateVendorBottomSheet) {
        AddNewVendorBottomSheet(
            initialName = if (selectedVendor == null) vendorSearchQuery.trim() else "",
            isBangla = isBangla,
            onDismiss = { showCreateVendorBottomSheet = false },
            onSave = { vName, vPhone, vLocation, vTag ->
                if (onAddNewVendor != null) {
                    onAddNewVendor(vName, vPhone, vLocation, vTag) { newVendor ->
                        selectedVendor = newVendor
                        vendorSearchQuery = newVendor.name
                        phone = newVendor.phone
                        locationNote = newVendor.locationNote
                        categoryTag = newVendor.categoryTag
                    }
                } else {
                    vendorSearchQuery = vName
                    phone = vPhone
                    locationNote = vLocation
                    categoryTag = vTag
                }
                showCreateVendorBottomSheet = false
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 16.dp)
        ) {
            // Header: Store Icon + Title & Subtitle + Explicit Close Icon (✕)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBangla) "দোকান বাকি রেকর্ড করুন" else "Add Shop Credit",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBangla) "দোকানের বাকির হিসাব লিখে রাখুন" else "Record purchase on credit from shop",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("shop_credit_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Store Selector Label - Clean single trigger design (redundant label-level duplicate removed)
            Text(
                text = if (isBangla) "শপ / দোকান নির্বাচন করুন *" else "Select Store / Shop *",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (selectedVendor != null) {
                val vendor = selectedVendor!!
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Store,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = vendor.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (vendor.categoryTag.isNotBlank() || vendor.phone.isNotBlank()) {
                                Text(
                                    text = listOfNotNull(
                                        vendor.categoryTag.ifBlank { null },
                                        vendor.phone.ifBlank { null }
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                selectedVendor = null
                                vendorSearchQuery = ""
                                phone = ""
                                locationNote = ""
                                categoryTag = "General"
                                dropdownExpanded = false
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = vendorSearchQuery,
                        onValueChange = {
                            vendorSearchQuery = it
                            dropdownExpanded = true
                        },
                        placeholder = {
                            Text(
                                text = if (isBangla) "দোকানের নাম খুঁজুন বা লিখুন..." else "Search or type store name...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (vendorSearchQuery.isNotBlank()) {
                                IconButton(onClick = {
                                    vendorSearchQuery = ""
                                    dropdownExpanded = false
                                }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                IconButton(onClick = { dropdownExpanded = !dropdownExpanded }) {
                                    Icon(
                                        imageVector = if (dropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Dropdown",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        maxLines = 1,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .onFocusChanged { focusState ->
                                isStoreFocused = focusState.isFocused
                                if (focusState.isFocused) {
                                    dropdownExpanded = true
                                }
                            }
                            .testTag("shop_credit_vendor_input")
                    )

                    val filteredVendors = remember(activeVendors, vendorSearchQuery) {
                        if (vendorSearchQuery.isBlank()) activeVendors
                        else activeVendors.filter {
                            it.name.contains(vendorSearchQuery, ignoreCase = true)
                        }
                    }

                    val showSuggestions = (isStoreFocused || dropdownExpanded) && selectedVendor == null && (dropdownExpanded || vendorSearchQuery.isNotBlank())

                    AnimatedVisibility(
                        visible = showSuggestions,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("shop_suggestions_card")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Header row with count and dismiss
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isBangla) "দোকানের তালিকা (${filteredVendors.size})" else "Store Suggestions (${filteredVendors.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isBangla) "বন্ধ করুন" else "Dismiss",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .clickable { dropdownExpanded = false }
                                    )
                                }

                                if (filteredVendors.isNotEmpty()) {
                                    filteredVendors.take(5).forEach { v ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedVendor = v
                                                    vendorSearchQuery = v.name
                                                    phone = v.phone
                                                    locationNote = v.locationNote
                                                    categoryTag = v.categoryTag
                                                    dropdownExpanded = false
                                                }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Store,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = v.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (v.categoryTag.isNotBlank() || v.phone.isNotBlank()) {
                                                    Text(
                                                        text = listOfNotNull(
                                                            v.categoryTag.ifBlank { null },
                                                            v.phone.ifBlank { null }
                                                        ).joinToString(" • "),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                    }
                                } else if (vendorSearchQuery.isNotBlank()) {
                                    Text(
                                        text = if (isBangla) "এই নামে কোনো পূর্বে সংরক্ষিত শপ নেই" else "No saved shop found with this name",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }

                                // Pinned "+ Add New Shop" action
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            dropdownExpanded = false
                                            showCreateVendorBottomSheet = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("shop_credit_add_new_shop_btn"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isBangla) "নতুন শপ তৈরি করুন" else "Create New Shop",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                if (activeVendors.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeVendors.take(6).forEach { v ->
                            FilterChip(
                                selected = selectedVendor?.id == v.id,
                                onClick = {
                                    selectedVendor = v
                                    vendorSearchQuery = v.name
                                    phone = v.phone
                                    locationNote = v.locationNote
                                    categoryTag = v.categoryTag
                                    dropdownExpanded = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                label = { Text(v.name, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ContactSearchDropdownField(
                value = phone,
                onValueChange = { phone = it },
                label = {
                    Text(
                        text = if (isBangla) "দোকানের মোবাইল নম্বর (ঐচ্ছিক)" else "Store Phone Number (Optional)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                placeholder = {
                    Text(
                        text = if (isBangla) "নম্বর বা নাম দিয়ে কন্টাক্ট খুঁজুন..." else "Search contact by number or name...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                isPhoneField = true,
                isBangla = isBangla,
                selectedPhotoUri = selectedContactPhotoUri,
                defaultLeadingIcon = Icons.Default.Phone,
                leadingIconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                onPickExternalContact = onPickContactClick,
                externalPickButtonTestTag = "shop_credit_pick_phone_btn",
                fieldTestTag = "shop_credit_phone_input",
                onContactSelected = { suggestion ->
                    applyShopContactSelection(suggestion.name, suggestion.phones, suggestion.photoUri)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = {
                    Text(
                        text = (if (isBangla) "টাকার পরিমাণ" else "Amount") + " *",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                prefix = {
                    Text(
                        text = "$currencySymbol ",
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("shop_credit_amount_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = {
                    Text(
                        text = if (isBangla) "পণ্যের বিবরণ (ঐচ্ছিক)" else "Items / Note (Optional)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                placeholder = {
                    Text(
                        text = if (isBangla) "যেমন: চাল, ডাল, তেল" else "e.g. Rice, oil, milk",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("shop_credit_note_input")
            )

            Spacer(modifier = Modifier.height(24.dp))

            val amt = amountText.toDoubleOrNull() ?: 0.0
            val isFormValid = (selectedVendor != null || vendorSearchQuery.isNotBlank()) && amt > 0

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("shop_credit_cancel_btn")
                ) {
                    Text(
                        text = Localization.getString(Localization.Key.CANCEL, isBangla),
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    )
                }

                Button(
                    onClick = {
                        val finalName = selectedVendor?.name ?: vendorSearchQuery.trim()
                        if (finalName.isNotBlank() && amt > 0) {
                            val matched = selectedVendor ?: vendors.find { it.name.equals(finalName, true) }
                            onSave(
                                matched?.id,
                                finalName,
                                amt,
                                null,
                                note.trim(),
                                phone.trim().ifBlank { selectedVendor?.phone ?: "" },
                                selectedVendor?.locationNote ?: locationNote.trim(),
                                selectedVendor?.categoryTag ?: categoryTag.trim()
                            )
                        }
                    },
                    enabled = isFormValid,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("shop_credit_save_btn")
                ) {
                    Text(
                        text = Localization.getString(Localization.Key.SAVE, isBangla),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

// Backward compatibility forwarder
@Composable
fun AddShopCreditDialog(
    vendors: List<Vendor>,
    purchases: List<ShopCreditPurchase>,
    initialVendorId: Long?,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (vendorId: Long?, vendorName: String, amount: Double, dueDate: Long?, note: String, phone: String, locationNote: String, tag: String) -> Unit,
    onAddNewVendor: ((name: String, phone: String, locationNote: String, categoryTag: String, onCreated: (Vendor) -> Unit) -> Unit)? = null
) {
    AddShopCreditBottomSheet(
        vendors = vendors,
        purchases = purchases,
        initialVendorId = initialVendorId,
        isBangla = isBangla,
        onDismiss = onDismiss,
        onSave = onSave,
        onAddNewVendor = onAddNewVendor
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewVendorBottomSheet(
    initialName: String = "",
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, locationNote: String, categoryTag: String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<String?>(null) }
    var locationNote by remember { mutableStateOf("") }
    var categoryTag by remember { mutableStateOf("") }

    var phoneOptionsForSelection by remember { mutableStateOf<List<ContactPhoneOption>?>(null) }
    var pendingContactName by remember { mutableStateOf("") }
    var pendingContactPhotoUri by remember { mutableStateOf<String?>(null) }

    val applyVendorContactSelection: (String, List<ContactPhoneOption>, String?) -> Unit = { cName, phones, photoUri ->
        if (cName.isNotBlank()) {
            name = cName
        }
        selectedPhotoUri = photoUri
        when {
            phones.isEmpty() -> {
                Toast.makeText(
                    context,
                    Localization.getString(Localization.Key.MSG_NO_PHONE_IN_CONTACT, isBangla),
                    Toast.LENGTH_SHORT
                ).show()
            }
            phones.size == 1 -> {
                phone = phones.first().rawNumber
            }
            else -> {
                pendingContactName = cName
                pendingContactPhotoUri = photoUri
                phoneOptionsForSelection = phones
            }
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val result = ContactUtils.extractContact(context, uri)
            if (result != null) {
                applyVendorContactSelection(result.name, result.phones, result.photoUri)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        contactPickerLauncher.launch(null)
    }

    val onPickContactClick = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        } else {
            contactPickerLauncher.launch(null)
        }
    }

    if (phoneOptionsForSelection != null) {
        SelectContactPhoneDialog(
            contactName = pendingContactName,
            options = phoneOptionsForSelection!!,
            isBangla = isBangla,
            photoUri = pendingContactPhotoUri,
            onSelectPhone = { selected ->
                phone = selected.rawNumber
                phoneOptionsForSelection = null
            },
            onDismiss = {
                phoneOptionsForSelection = null
            }
        )
    }

    val presetCategories = remember(isBangla) {
        if (isBangla) listOf("মুদি দোকান", "ফার্মেসি", "কাঁচাবাজার", "রেস্তোরাঁ", "হার্ডওয়্যার", "জেনারেল স্টোর")
        else listOf("Grocery", "Pharmacy", "Fresh Market", "Restaurant", "Hardware", "General")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.imePadding()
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBangla) "নতুন শপ যুক্ত করুন" else "Add New Shop",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBangla) "দোকানের বিবরণ সংরক্ষণ করুন" else "Save store information",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pick from Contacts Button
            OutlinedButton(
                onClick = onPickContactClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vendor_pick_contact_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.ContactPhone,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBangla) "ফোনের কন্টাক্ট থেকে চুজ করুন" else "Pick from Phone Contacts",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ContactSearchDropdownField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isBlank()) selectedPhotoUri = null
                },
                label = { Text(if (isBangla) "দোকানের নাম *" else "Store / Shop Name *") },
                placeholder = { Text(if (isBangla) "দোকানের নাম বা কন্টাক্ট সার্চ করুন..." else "Search contact or type shop name...") },
                isPhoneField = false,
                isBangla = isBangla,
                selectedPhotoUri = selectedPhotoUri,
                defaultLeadingIcon = Icons.Default.Store,
                onPickExternalContact = onPickContactClick,
                fieldTestTag = "vendor_name_input",
                onContactSelected = { suggestion ->
                    applyVendorContactSelection(suggestion.name, suggestion.phones, suggestion.photoUri)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isBangla) "দোকানের ধরন / ক্যাটাগরি" else "Category / Type",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presetCategories.forEach { cat ->
                    FilterChip(
                        selected = categoryTag.equals(cat, ignoreCase = true),
                        onClick = {
                            categoryTag = if (categoryTag.equals(cat, ignoreCase = true)) "" else cat
                        },
                        label = { Text(cat, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ContactSearchDropdownField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(if (isBangla) "মোবাইল নম্বর (ঐচ্ছিক)" else "Phone Number (Optional)") },
                placeholder = { Text(if (isBangla) "নম্বর বা নাম দিয়ে সার্চ করুন..." else "Search by phone or name...") },
                isPhoneField = true,
                isBangla = isBangla,
                selectedPhotoUri = null,
                defaultLeadingIcon = Icons.Default.Phone,
                onPickExternalContact = onPickContactClick,
                fieldTestTag = "vendor_phone_input",
                onContactSelected = { suggestion ->
                    applyVendorContactSelection(suggestion.name, suggestion.phones, suggestion.photoUri)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = locationNote,
                onValueChange = { locationNote = it },
                label = { Text(if (isBangla) "ঠিকানা / এলাকা (ঐচ্ছিক)" else "Location / Address (Optional)") },
                leadingIcon = {
                    Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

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
                        if (name.isNotBlank()) {
                            onSave(name.trim(), phone.trim(), locationNote.trim(), categoryTag.ifBlank { "General" }.trim())
                        }
                    },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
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

// Backward compatibility forwarder
@Composable
fun AddNewVendorDialog(
    initialName: String = "",
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, locationNote: String, categoryTag: String) -> Unit
) {
    AddNewVendorBottomSheet(
        initialName = initialName,
        isBangla = isBangla,
        onDismiss = onDismiss,
        onSave = onSave
    )
}

@Composable
fun EditVendorPhoneDialog(
    vendor: Vendor,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    var phone by remember { mutableStateOf(vendor.phone) }
    var selectedPhotoUri by remember {
        mutableStateOf(ContactUtils.findContactPhotoUri(context, vendor.name, vendor.phone))
    }
    var phoneOptionsForSelection by remember { mutableStateOf<List<ContactPhoneOption>?>(null) }
    var pendingContactName by remember { mutableStateOf("") }
    var pendingContactPhotoUri by remember { mutableStateOf<String?>(null) }

    val handleVendorPhoneSelection: (String, List<ContactPhoneOption>, String?) -> Unit = { cName, phones, photoUri ->
        if (!photoUri.isNullOrBlank()) {
            selectedPhotoUri = photoUri
        }
        when {
            phones.isEmpty() -> {
                Toast.makeText(
                    context,
                    Localization.getString(Localization.Key.MSG_NO_PHONE_IN_CONTACT, isBangla),
                    Toast.LENGTH_SHORT
                ).show()
            }
            phones.size == 1 -> {
                phone = phones.first().rawNumber
            }
            else -> {
                pendingContactName = cName
                pendingContactPhotoUri = photoUri
                phoneOptionsForSelection = phones
            }
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val result = ContactUtils.extractContact(context, uri)
            if (result != null) {
                handleVendorPhoneSelection(result.name, result.phones, result.photoUri)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        contactPickerLauncher.launch(null)
    }

    val onPickContact = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        } else {
            contactPickerLauncher.launch(null)
        }
    }

    if (phoneOptionsForSelection != null) {
        SelectContactPhoneDialog(
            contactName = pendingContactName,
            options = phoneOptionsForSelection!!,
            isBangla = isBangla,
            photoUri = pendingContactPhotoUri,
            onSelectPhone = { selected ->
                phone = selected.rawNumber
                phoneOptionsForSelection = null
            },
            onDismiss = {
                phoneOptionsForSelection = null
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatar(
                        name = vendor.name,
                        photoUri = selectedPhotoUri,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBangla) "দোকানের ফোন নম্বর পরিবর্তন / যুক্ত করুন" else "Update Shop Phone Number",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = vendor.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = onPickContact,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_vendor_pick_contact_btn"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) "ফোনের কন্টাক্ট থেকে চুজ করুন" else "Pick from Phone Contacts",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                ContactSearchDropdownField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isBangla) "মোবাইল নম্বর বা নাম সার্চ করুন" else "Search Contact or Phone Number") },
                    placeholder = { Text(if (isBangla) "নাম বা নম্বর লিখে সার্চ করুন..." else "Type name or number...") },
                    isPhoneField = true,
                    isBangla = isBangla,
                    selectedPhotoUri = selectedPhotoUri,
                    defaultLeadingIcon = Icons.Default.Phone,
                    onPickExternalContact = onPickContact,
                    fieldTestTag = "edit_vendor_phone_input",
                    onContactSelected = { suggestion ->
                        handleVendorPhoneSelection(suggestion.name, suggestion.phones, suggestion.photoUri)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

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
                            onSave(phone.trim())
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isBangla) "সংরক্ষণ" else "Save")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettleShopCreditBottomSheet(
    vendor: Vendor,
    defaultAmount: Double,
    accounts: List<com.plusemon.hisab.ui.viewmodel.AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String = "৳",
    onDismiss: () -> Unit,
    onConfirm: (accountId: Long, amount: Double, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf(defaultAmount.toString()) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.account?.id ?: 0L) }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.imePadding()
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(IncomeGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            tint = IncomeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBangla) "দোকানের বাকি পরিশোধ" else "Settle Shop Credit",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${vendor.name} • ${if (isBangla) "বাকি টাকা শোধ করুন" else "Clear outstanding credit"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (accounts.isNotEmpty()) {
                Text(
                    text = if (isBangla) "কোন অ্যাকাউন্ট থেকে পরিশোধ করবেন?" else "Payment Account",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accounts.forEach { accWithBal ->
                        val acc = accWithBal.account
                        FilterChip(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = acc.id },
                            label = { Text("${acc.name} (${currencySymbol}${accWithBal.balance.toInt()})", fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(Localization.getString(Localization.Key.AMOUNT, isBangla) + " *") },
                prefix = {
                    Text(
                        text = "$currencySymbol ",
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(Localization.getString(Localization.Key.NOTE, isBangla)) },
                placeholder = { Text(if (isBangla) "যেমন: নগদ পরিশোধ, বিকাশ" else "e.g. Cash settlement, bKash") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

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
                            onConfirm(selectedAccountId, amt, note.trim())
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
                ) {
                    Text(
                        text = if (isBangla) "পরিশোধ নিশ্চিত করুন" else "Confirm Settle",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// Backward compatibility forwarder
@Composable
fun SettleShopCreditDialog(
    vendor: Vendor,
    defaultAmount: Double,
    accounts: List<com.plusemon.hisab.ui.viewmodel.AccountWithBalance>,
    isBangla: Boolean,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (accountId: Long, amount: Double, note: String) -> Unit
) {
    SettleShopCreditBottomSheet(
        vendor = vendor,
        defaultAmount = defaultAmount,
        accounts = accounts,
        isBangla = isBangla,
        currencySymbol = currencySymbol,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

