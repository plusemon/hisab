package com.plusemon.hisab.ui.screens.debts

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.plusemon.hisab.data.model.Contact
import com.plusemon.hisab.data.model.DebtType
import com.plusemon.hisab.data.model.LoanDebt
import com.plusemon.hisab.data.model.LoanRepayment
import com.plusemon.hisab.domain.util.ContactAvatar
import com.plusemon.hisab.domain.util.ContactPhoneOption
import com.plusemon.hisab.domain.util.ContactSearchDropdownField
import com.plusemon.hisab.domain.util.ContactUtils
import com.plusemon.hisab.domain.util.Formatters
import com.plusemon.hisab.domain.util.Localization
import com.plusemon.hisab.domain.util.SelectContactPhoneDialog
import com.plusemon.hisab.ui.components.CurrencyAmountText
import com.plusemon.hisab.ui.theme.ExpenseRed
import com.plusemon.hisab.ui.theme.IncomeGreen

data class ContactSummaryUi(
    val contact: Contact,
    val isVirtual: Boolean,
    val receivableRemaining: Double,
    val payableRemaining: Double,
    val netBalance: Double,
    val unpaidCount: Int,
    val settledCount: Int,
    val totalEntriesCount: Int,
    val repaymentCount: Int,
    val latestActivityAt: Long,
    val effectivePhone: String
)

fun buildContactSummaries(
    contacts: List<Contact>,
    debts: List<LoanDebt>,
    repaymentsByLoanId: Map<Long, List<LoanRepayment>>,
    selectedStatus: DebtStatusFilter,
    selectedTypeFilter: DebtTypeFilter,
    searchQuery: String
): List<ContactSummaryUi> {
    val contactIds = contacts.map { it.id }.toSet()
    val contactNamesLower = contacts.map { it.name.trim().lowercase() }.toSet()

    val orphanDebts = debts.filter { debt ->
        val linkedById = debt.contactId != 0L && debt.contactId in contactIds
        val linkedByName = debt.contactId == 0L && debt.personName.trim().lowercase() in contactNamesLower
        !linkedById && !linkedByName
    }

    val virtualGroups = orphanDebts
        .groupBy { it.personName.trim().lowercase().ifBlank { "unknown_${it.id}" } }
        .entries
        .mapIndexed { idx, (_, groupDebts) ->
            val rep = groupDebts.first()
            val virtualContact = Contact(
                id = -(idx + 1L),
                userId = rep.userId,
                name = rep.personName.trim().ifBlank { "Unknown" },
                phone = groupDebts.firstOrNull { it.phone.isNotBlank() }?.phone ?: "",
                createdAt = groupDebts.minOfOrNull { it.createdAt } ?: System.currentTimeMillis()
            )
            Pair(virtualContact, groupDebts)
        }

    val realGroups = contacts.map { contact ->
        val cDebts = debts.filter { debt ->
            debt.contactId == contact.id ||
                (debt.contactId == 0L && debt.personName.trim().equals(contact.name.trim(), ignoreCase = true))
        }
        Pair(contact, cDebts)
    }

    val allGroups = realGroups.map { it to false } + virtualGroups.map { it to true }

    return allGroups.mapNotNull { (pair, isVirtual) ->
        val (contact, cDebts) = pair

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

        val shouldIncludeForFilter = when {
            selectedStatus != DebtStatusFilter.ALL -> visibleDebts.isNotEmpty()
            selectedTypeFilter != DebtTypeFilter.ALL -> visibleDebts.isNotEmpty()
            else -> cDebts.isNotEmpty() || !isVirtual
        }

        if (!shouldIncludeForFilter) {
            null
        } else {
            val effectivePhone = contact.phone.ifBlank {
                cDebts.firstOrNull { it.phone.isNotBlank() }?.phone ?: ""
            }
            val matchesSearch = searchQuery.isBlank() ||
                contact.name.contains(searchQuery, ignoreCase = true) ||
                effectivePhone.contains(searchQuery, ignoreCase = true) ||
                cDebts.any { it.note.contains(searchQuery, ignoreCase = true) }

            if (!matchesSearch) {
                null
            } else {
                val receivableRemaining = cDebts
                    .filter { it.type == DebtType.OWED_TO_ME && !it.isSettled }
                    .sumOf { it.remainingAmount }
                val payableRemaining = cDebts
                    .filter { it.type == DebtType.I_OWE && !it.isSettled }
                    .sumOf { it.remainingAmount }
                val net = receivableRemaining - payableRemaining
                val unpaidNum = cDebts.count { !it.isSettled }
                val settledNum = cDebts.count { it.isSettled }
                val repCount = cDebts.sumOf { repaymentsByLoanId[it.id]?.size ?: 0 }
                val latestDebtTime = cDebts.maxOfOrNull { it.createdAt } ?: contact.createdAt
                val latestRepTime = cDebts.maxOfOrNull { debt ->
                    repaymentsByLoanId[debt.id]?.maxOfOrNull { it.dateTimestamp } ?: 0L
                } ?: 0L

                ContactSummaryUi(
                    contact = contact,
                    isVirtual = isVirtual,
                    receivableRemaining = receivableRemaining,
                    payableRemaining = payableRemaining,
                    netBalance = net,
                    unpaidCount = unpaidNum,
                    settledCount = settledNum,
                    totalEntriesCount = cDebts.size,
                    repaymentCount = repCount,
                    latestActivityAt = maxOf(latestDebtTime, latestRepTime),
                    effectivePhone = effectivePhone
                )
            }
        }
    }.sortedWith(
        compareByDescending<ContactSummaryUi> { it.unpaidCount > 0 }
            .thenByDescending { kotlin.math.abs(it.netBalance) }
            .thenByDescending { it.latestActivityAt }
    )
}

@Composable
fun ContactSummaryCard(
    summary: ContactSummaryUi,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    onClick: () -> Unit,
    onCallClick: (() -> Unit)? = null
) {
    val isBn = isBangla
    val context = LocalContext.current
    val contact = summary.contact
    val isReceivable = summary.netBalance > 0.0
    val isPayable = summary.netBalance < 0.0
    val badgeColor = when {
        isReceivable -> IncomeGreen
        isPayable -> ExpenseRed
        summary.settledCount > 0 -> Color(0xFF15803D)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val photoUri = remember(contact.name, summary.effectivePhone) {
        ContactUtils.findContactPhotoUri(context, contact.name, summary.effectivePhone)
    }
    val hasBothSides = summary.receivableRemaining > 0.0 && summary.payableRemaining > 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("contact_summary_card_${contact.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContactAvatar(
                    name = contact.name,
                    photoUri = photoUri,
                    size = 46.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.effectivePhone.isNotBlank()) {
                        Text(
                            text = summary.effectivePhone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (summary.unpaidCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "${if (isBn) "বাকি:" else "Unpaid:"} ${summary.unpaidCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFB45309),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (summary.settledCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = Color(0xFFDCFCE7)
                            ) {
                                Text(
                                    text = "${if (isBn) "শোধ:" else "Paid:"} ${summary.settledCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF15803D),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (summary.repaymentCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = if (isBn) "${summary.repaymentCount} কিস্তি" else "${summary.repaymentCount} txns",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (summary.totalEntriesCount == 0) {
                            Text(
                                text = if (isBn) "কোনো হিসাব নেই" else "No entries",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (summary.effectivePhone.isNotBlank() && onCallClick != null) {
                    IconButton(
                        onClick = onCallClick,
                        modifier = Modifier.testTag("quick_call_${contact.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = if (isBn) "কল করুন" else "Call",
                            tint = IncomeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    CurrencyAmountText(
                        amount = kotlin.math.abs(summary.netBalance),
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when {
                                isReceivable -> if (isBn) "পাবেন" else "Receivable"
                                isPayable -> if (isBn) "দেবেন" else "Payable"
                                summary.totalEntriesCount > 0 -> if (isBn) "পরিশোধিত" else "Settled"
                                else -> if (isBn) "খালি" else "Empty"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (hasBothSides) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (isBn) "মোট পাওনা:" else "Receivable:"} ${
                            if (hideBalances) "••••" else Formatters.formatAmount(summary.receivableRemaining, currencySymbol, useBnDigits)
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = IncomeGreen
                    )
                    Text(
                        text = "${if (isBn) "মোট দেনা:" else "Payable:"} ${
                            if (hideBalances) "••••" else Formatters.formatAmount(summary.payableRemaining, currencySymbol, useBnDigits)
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ExpenseRed
                    )
                }
            }
        }
    }
}

@Composable
fun ContactFinancialSummaryCard(
    debts: List<LoanDebt>,
    totalRepaymentsCount: Int,
    isBangla: Boolean,
    useBnDigits: Boolean,
    hideBalances: Boolean,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val isBn = isBangla
    val receivableRemaining = debts
        .filter { it.type == DebtType.OWED_TO_ME && !it.isSettled }
        .sumOf { it.remainingAmount }
    val payableRemaining = debts
        .filter { it.type == DebtType.I_OWE && !it.isSettled }
        .sumOf { it.remainingAmount }
    val totalPaidAcrossAll = debts.sumOf { it.paidAmount }
    val netBalance = receivableRemaining - payableRemaining

    val isNetReceivable = netBalance > 0.0
    val isNetPayable = netBalance < 0.0
    val netColor = when {
        isNetReceivable -> IncomeGreen
        isNetPayable -> ExpenseRed
        else -> Color(0xFF15803D)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("contact_financial_summary_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, netColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = when {
                            isNetReceivable -> if (isBn) "নিট অবস্থান (পাবেন)" else "Net Position (Receivable)"
                            isNetPayable -> if (isBn) "নিট অবস্থান (দেবেন)" else "Net Position (Payable)"
                            else -> if (isBn) "নিট অবস্থান (পরিশোধিত)" else "Net Position (Settled)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    CurrencyAmountText(
                        amount = kotlin.math.abs(netBalance),
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = netColor
                    )
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBn) "${debts.size}টি হিসাব" else "${debts.size} accounts",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBn) "${totalRepaymentsCount}টি লেনদেন" else "${totalRepaymentsCount} txns",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBn) "পাওনা (বাকি)" else "Receivable",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = receivableRemaining,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBn) "দেনা (বাকি)" else "Payable",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = payableRemaining,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = if (isBn) "মোট শোধ/ফেরত" else "Total Paid",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CurrencyAmountText(
                        amount = totalPaidAcrossAll,
                        currencySymbol = currencySymbol,
                        useBanglaDigits = useBnDigits,
                        hideBalances = hideBalances,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D)
                    )
                }
            }
        }
    }
}

@Composable
fun EditContactDetailsDialog(
    contact: Contact,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(contact.name) }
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
        if (name.isBlank()) {
            name = cName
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
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED
        ) {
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatar(
                        name = name.ifBlank { contact.name },
                        photoUri = selectedPhotoUri,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBangla) "কন্টাক্ট তথ্য এডিট করুন" else "Edit Contact Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBangla) "নাম ও ফোন নম্বর পরিবর্তন করুন" else "Update name and phone number",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isBangla) "কন্টাক্টের নাম" else "Contact Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_contact_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onPickContact,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBangla) "ফোনের কন্টাক্ট থেকে নম্বর নিন" else "Pick from Phone Contacts")
                }

                Spacer(modifier = Modifier.height(10.dp))

                ContactSearchDropdownField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isBangla) "মোবাইল নম্বর" else "Phone Number") },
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
                            val cleanName = name.trim()
                            if (cleanName.isNotBlank()) {
                                onSave(cleanName, phone.trim())
                                onDismiss()
                            }
                        },
                        enabled = name.trim().isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("save_contact_details_btn")
                    ) {
                        Text(if (isBangla) "সংরক্ষণ" else "Save")
                    }
                }
            }
        }
    }
}
