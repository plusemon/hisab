package com.plusemon.hisab.ui.screens.budgets

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PieChart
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plusemon.hisab.data.model.TransactionType
import com.plusemon.hisab.domain.util.Formatters
import com.plusemon.hisab.domain.util.Localization
import com.plusemon.hisab.ui.components.AddTransactionBottomSheet
import com.plusemon.hisab.ui.components.CategoryIconBadge
import com.plusemon.hisab.ui.components.CurrencyAmountText
import com.plusemon.hisab.ui.components.DeleteConfirmationDialog
import com.plusemon.hisab.ui.components.DetailTopAppBar
import com.plusemon.hisab.ui.components.EmptyStateView
import com.plusemon.hisab.ui.theme.AmberTertiary
import com.plusemon.hisab.ui.theme.ExpenseRed
import com.plusemon.hisab.ui.theme.IncomeGreen
import com.plusemon.hisab.ui.viewmodel.BudgetStatus
import com.plusemon.hisab.ui.viewmodel.HisabViewModel
import kotlin.math.abs

sealed class BudgetDetailTarget {
    object Overall : BudgetDetailTarget()
    data class CategoryBudget(val categoryId: Long) : BudgetDetailTarget()
}

@Composable
fun BudgetDetailScreen(
    viewModel: HisabViewModel,
    target: BudgetDetailTarget,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isBn = settings.language == "bn"
    val useBnDigits = false
    val hideBalances = settings.hideBalances
    val currSymbol = settings.currencySymbol
    val isNetworkConnected by viewModel.isNetworkConnected.collectAsState()

    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val overallBudgetProgress by viewModel.overallBudgetProgress.collectAsState()
    val categoryProgressList by viewModel.categoryProgressList.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val categories by viewModel.categories.collectAsState()

    val isOverall = target is BudgetDetailTarget.Overall
    val targetCategoryId = (target as? BudgetDetailTarget.CategoryBudget)?.categoryId

    val progress = remember(target, overallBudgetProgress, categoryProgressList) {
        when (target) {
            is BudgetDetailTarget.Overall -> overallBudgetProgress
            is BudgetDetailTarget.CategoryBudget ->
                categoryProgressList.firstOrNull { it.category.id == target.categoryId }
        }
    }

    val matchedBudget = remember(target, budgets) {
        when (target) {
            is BudgetDetailTarget.Overall -> budgets.firstOrNull { it.categoryId == null }
            is BudgetDetailTarget.CategoryBudget ->
                budgets.firstOrNull { it.categoryId == target.categoryId }
        }
    }

    var showEditSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showQuickExpenseSheet by remember { mutableStateOf(false) }

    BackHandler {
        onNavigateBack()
    }

    val budgetTitle = when {
        isOverall -> Localization.getString(Localization.Key.OVERALL_BUDGET, isBn)
        progress != null -> progress.category.localizedName(isBn)
        else -> Localization.getString(Localization.Key.BUDGETS, isBn)
    }

    if (showDeleteDialog && matchedBudget != null) {
        val limitStr = Formatters.formatAmount(matchedBudget.limitAmount, currSymbol, useBnDigits)
        DeleteConfirmationDialog(
            title = if (isBn) "বাজেট মুছে ফেলবেন?" else "Delete Budget?",
            message = if (isBn)
                "আপনি কি নিশ্চিত যে '$budgetTitle'-এর বাজেট মুছে ফেলতে চান?"
            else
                "Are you sure you want to delete the budget for '$budgetTitle'?",
            itemDetail = "$budgetTitle • ${Localization.getString(Localization.Key.LIMIT, isBn)}: $limitStr",
            isBangla = isBn,
            onConfirm = {
                viewModel.deleteBudget(matchedBudget.id)
                showDeleteDialog = false
                onNavigateBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showEditSheet && matchedBudget != null) {
        AddEditBudgetBottomSheet(
            categories = categories.filter { it.type == TransactionType.EXPENSE },
            isBangla = isBn,
            currencySymbol = currSymbol,
            initialCategoryId = matchedBudget.categoryId,
            initialLimit = matchedBudget.limitAmount,
            isEditing = true,
            isOverallBudget = matchedBudget.categoryId == null,
            onDismiss = { showEditSheet = false },
            onSave = { catId, newLimit ->
                viewModel.saveBudget(catId, newLimit, matchedBudget.monthYear)
                showEditSheet = false
            }
        )
    }

    if (showQuickExpenseSheet) {
        AddTransactionBottomSheet(
            viewModel = viewModel,
            initialType = TransactionType.EXPENSE,
            initialCategoryId = targetCategoryId,
            onDismiss = { showQuickExpenseSheet = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DetailTopAppBar(
                title = Localization.getString(Localization.Key.BUDGET_DETAILS, isBn),
                onNavigateBack = onNavigateBack,
                navigationIconDescription = if (isBn) "ফিরে যান" else "Back",
                isNetworkConnected = isNetworkConnected,
                actions = {
                    if (matchedBudget != null) {
                        IconButton(
                            onClick = { showEditSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("budget_detail_edit_icon_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = Localization.getString(Localization.Key.EDIT, isBn),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("budget_detail_delete_icon_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = Localization.getString(Localization.Key.DELETE, isBn),
                                tint = ExpenseRed
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (progress != null && matchedBudget != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showEditSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("budget_detail_edit_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = Localization.getString(Localization.Key.EDIT_BUDGET_LIMIT, isBn),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { showQuickExpenseSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("budget_detail_add_expense_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = Localization.getString(Localization.Key.ADD_EXPENSE, isBn),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (progress == null || matchedBudget == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    icon = Icons.Default.PieChart,
                    title = Localization.getString(Localization.Key.EMPTY_BUDGETS, isBn),
                    description = if (isBn)
                        "এই বাজেটটি পাওয়া যায়নি বা মুছে ফেলা হয়েছে।"
                    else
                        "This budget is no longer available.",
                    actionLabel = if (isBn) "ফিরে যান" else "Go Back",
                    onActionClick = onNavigateBack
                )
            }
        } else {
            val limitAmount = progress.budgetLimit ?: matchedBudget.limitAmount
            val spentAmount = progress.spentAmount
            val difference = limitAmount - spentAmount
            val isOverspent = difference < 0
            val absDifference = abs(difference)

            val statusColor = when (progress.status) {
                BudgetStatus.EXCEEDED -> ExpenseRed
                BudgetStatus.WARNING -> AmberTertiary
                else -> IncomeGreen
            }
            val statusLabel = when (progress.status) {
                BudgetStatus.EXCEEDED -> Localization.getString(Localization.Key.BUDGET_EXCEEDED, isBn)
                BudgetStatus.WARNING -> Localization.getString(Localization.Key.BUDGET_WARNING, isBn)
                else -> Localization.getString(Localization.Key.BUDGET_SAFE, isBn)
            }
            val animatedProgress by animateFloatAsState(
                targetValue = progress.percentage.coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 450),
                label = "BudgetDetailProgress"
            )
            val percentInt = (progress.percentage * 100).toInt()
            val formattedPeriod = Formatters.formatMonthYear(
                monthYear = matchedBudget.monthYear.ifBlank { selectedMonth.toMonthYearString() },
                isBangla = isBn
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero Overview & Progress Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isOverall) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PieChart,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                } else {
                                    CategoryIconBadge(
                                        iconName = progress.category.iconName,
                                        colorHex = progress.category.colorHex,
                                        size = 48.dp,
                                        iconSize = 24.dp
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = budgetTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${Localization.getString(Localization.Key.BUDGET_PERIOD, isBn)}: $formattedPeriod",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = statusColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = if (isBn) "ব্যবহৃত হয়েছে" else "Used so far",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$percentInt%",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = statusColor
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (isOverspent)
                                            Localization.getString(Localization.Key.OVERSPENT, isBn)
                                        else
                                            Localization.getString(Localization.Key.REMAINING, isBn),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    CurrencyAmountText(
                                        amount = absDifference,
                                        currencySymbol = currSymbol,
                                        useBanglaDigits = useBnDigits,
                                        hideBalances = hideBalances,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOverspent) ExpenseRed else IncomeGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = statusColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }

                    // Breakdown Section Header
                    Text(
                        text = Localization.getString(Localization.Key.BUDGET_BREAKDOWN, isBn),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Spent / Limit / Remaining Breakdown Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            BudgetMetricRow(
                                label = Localization.getString(Localization.Key.SPENT, isBn),
                                subtitle = if (isBn) "চলতি সময়ের মোট খরচ" else "Total expenses recorded in period",
                                amount = spentAmount,
                                dotColor = statusColor,
                                valueColor = statusColor,
                                currencySymbol = currSymbol,
                                useBanglaDigits = useBnDigits,
                                hideBalances = hideBalances
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            BudgetMetricRow(
                                label = Localization.getString(Localization.Key.LIMIT, isBn),
                                subtitle = if (isBn) "নির্ধারিত মাসিক বাজেট সীমা" else "Configured monthly spending cap",
                                amount = limitAmount,
                                dotColor = MaterialTheme.colorScheme.primary,
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                currencySymbol = currSymbol,
                                useBanglaDigits = useBnDigits,
                                hideBalances = hideBalances
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            BudgetMetricRow(
                                label = if (isOverspent)
                                    Localization.getString(Localization.Key.OVERSPENT, isBn)
                                else
                                    Localization.getString(Localization.Key.REMAINING, isBn),
                                subtitle = if (isOverspent) {
                                    if (isBn) "নির্ধারিত সীমার চেয়ে অতিরিক্ত ব্যয়" else "Amount spent above your budget limit"
                                } else {
                                    if (isBn) "বাজেটের মধ্যে আর খরচ করা যাবে" else "Available to spend within budget"
                                },
                                amount = absDifference,
                                dotColor = if (isOverspent) ExpenseRed else IncomeGreen,
                                valueColor = if (isOverspent) ExpenseRed else IncomeGreen,
                                currencySymbol = currSymbol,
                                useBanglaDigits = useBnDigits,
                                hideBalances = hideBalances
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun BudgetMetricRow(
    label: String,
    subtitle: String,
    amount: Double,
    dotColor: Color,
    valueColor: Color,
    currencySymbol: String,
    useBanglaDigits: Boolean,
    hideBalances: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        CurrencyAmountText(
            amount = amount,
            currencySymbol = currencySymbol,
            useBanglaDigits = useBanglaDigits,
            hideBalances = hideBalances,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
