package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpensePreviewItem
import com.example.ui.components.BranchFilterStrip
import com.example.ui.components.PrimaryLargeButton
import com.example.ui.components.SampleDataDisclaimerBanner
import com.example.ui.components.SampleTagBadge
import com.example.ui.theme.AccountingRed
import com.example.ui.theme.AccountingRedSoft
import com.example.ui.theme.NavyContainerLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondarySlate
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.AccountingUiState
import com.example.ui.viewmodel.PreviewModalType

@Composable
fun ExpensesScreen(
    uiState: AccountingUiState,
    onSelectBranch: (String?) -> Unit,
    onSelectExpenseCategory: (ExpenseCategory?) -> Unit,
    onOpenModal: (PreviewModalType) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalExpenses = uiState.expensesItems.sumOf { it.amountSdg }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("expenses_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المصروفات المعروضة (${uiState.selectedBranchNameAr})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                        SampleTagBadge(text = "بيانات نموذجية")
                    }
                    Text(
                        text = CurrencyFormatter.formatSdg(totalExpenses, showCode = true),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "عدد بنود العرض: ${uiState.expensesItems.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                }
            }
        }

        item {
            PrimaryLargeButton(
                text = "تسجيل مصروف تشغيلي",
                icon = Icons.Filled.ReceiptLong,
                onClick = { onOpenModal(PreviewModalType.NEW_EXPENSE) },
                testTag = "btn_new_expense_preview",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            SampleDataDisclaimerBanner()
        }

        item {
            BranchFilterStrip(
                branches = uiState.branches,
                selectedBranchId = uiState.selectedBranchId,
                onSelectBranch = onSelectBranch
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedExpenseCategory == null,
                    onClick = { onSelectExpenseCategory(null) },
                    label = { Text("كل البنود") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = PureWhite,
                        containerColor = PureWhite,
                        labelColor = TextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = uiState.selectedExpenseCategory == null,
                        borderColor = OutlineMist
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                ExpenseCategory.entries.forEach { cat ->
                    val selected = uiState.selectedExpenseCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectExpenseCategory(cat) },
                        label = { Text(cat.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = PureWhite,
                            containerColor = PureWhite,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = OutlineMist
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        items(uiState.expensesItems, key = { it.id }) { expense ->
            val branchCity = uiState.branches.firstOrNull { it.id == expense.branchId }?.cityAr ?: "الفرع"
            ExpensePreviewCard(expense = expense, branchCityAr = branchCity)
        }
    }
}

@Composable
private fun ExpensePreviewCard(
    expense: ExpensePreviewItem,
    branchCityAr: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineMist),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = expense.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                SampleTagBadge(text = "نموذج عرض")
            }

            Text(
                text = "المرجع: ${expense.referenceCode} • ${expense.timeLabelAr}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondarySlate
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(8.dp), color = AccountingRedSoft) {
                        Text(
                            text = expense.category.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = AccountingRed,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = NavyContainerLight) {
                        Text(
                            text = branchCityAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = NavyPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = CurrencyFormatter.formatSdg(expense.amountSdg),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AccountingRed
                )
            }
        }
    }
}
