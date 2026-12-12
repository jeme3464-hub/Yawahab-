package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SolarCategory
import com.example.ui.components.BranchFilterStrip
import com.example.ui.components.OfflineSyncReadinessCard
import com.example.ui.components.SampleDataDisclaimerBanner
import com.example.ui.components.SampleTagBadge
import com.example.ui.theme.AccountingBlue
import com.example.ui.theme.AccountingRed
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.NavyContainerLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondarySlate
import com.example.ui.theme.WarningAmber
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.AccountingUiState
import kotlin.math.max

@Composable
fun ReportsScreen(
    uiState: AccountingUiState,
    onSelectBranch: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val salesTotal = uiState.dashboardKpis.todaySalesSdg
    val purchasesTotal = uiState.dashboardKpis.todayPurchasesSdg
    val expensesTotal = uiState.dashboardKpis.todayExpensesSdg
    val maxMetric = max(1L, max(salesTotal, max(purchasesTotal, expensesTotal)))

    val totalInventoryVal = max(1L, uiState.inventoryItems.sumOf { it.totalValueSdg })
    val categoryBreakdown = SolarCategory.entries
        .filter { it != SolarCategory.ALL }
        .map { category ->
            val sum = uiState.inventoryItems
                .filter { it.category == category }
                .sumOf { it.totalValueSdg }
            category to sum
        }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("reports_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineMist),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "مقارنة الحركة المالية (SDG)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = uiState.selectedBranchNameAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondarySlate
                            )
                        }
                        SampleTagBadge(text = "تقرير عرض")
                    }

                    ComparisonBarRow(
                        labelAr = "المبيعات",
                        amountSdg = salesTotal,
                        maxSdg = maxMetric,
                        barColor = BrandGreen
                    )
                    ComparisonBarRow(
                        labelAr = "المشتريات",
                        amountSdg = purchasesTotal,
                        maxSdg = maxMetric,
                        barColor = AccountingBlue
                    )
                    ComparisonBarRow(
                        labelAr = "المصروفات",
                        amountSdg = expensesTotal,
                        maxSdg = maxMetric,
                        barColor = AccountingRed
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineMist),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "توزيع قيمة المخزون حسب الفئة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        SampleTagBadge(text = "عينة")
                    }

                    categoryBreakdown.forEach { (category, valueSdg) ->
                        val ratio = (valueSdg.toFloat() / totalInventoryVal.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = category.labelAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = CurrencyFormatter.formatSdg(valueSdg),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = WarningAmber,
                                trackColor = NavyContainerLight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            OfflineSyncReadinessCard(
                offlineEngineLabel = uiState.syncStatus.offlineEngineLabel,
                cloudTargetLabel = uiState.syncStatus.cloudTargetLabel
            )
        }
    }
}

@Composable
private fun ComparisonBarRow(
    labelAr: String,
    amountSdg: Long,
    maxSdg: Long,
    barColor: Color
) {
    val ratio = (amountSdg.toFloat() / maxSdg.toFloat()).coerceIn(0.03f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = labelAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = CurrencyFormatter.formatSdg(amountSdg),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            drawRoundRect(
                color = Color(0xFFEEF3FC),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = barColor,
                size = Size(size.width * ratio, size.height),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
