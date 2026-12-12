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
import androidx.compose.material.icons.filled.PointOfSale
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
import com.example.data.model.PaymentMethod
import com.example.data.model.SalePreviewItem
import com.example.ui.components.BranchFilterStrip
import com.example.ui.components.PrimaryLargeButton
import com.example.ui.components.SampleDataDisclaimerBanner
import com.example.ui.components.SampleTagBadge
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.NavyContainerLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondarySlate
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft
import com.example.ui.theme.WarningAmberText
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.AccountingUiState
import com.example.ui.viewmodel.PreviewModalType

@Composable
fun SalesScreen(
    uiState: AccountingUiState,
    onSelectBranch: (String?) -> Unit,
    onSelectPaymentFilter: (PaymentMethod?) -> Unit,
    onOpenModal: (PreviewModalType) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSales = uiState.salesItems.sumOf { it.amountSdg }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("sales_screen"),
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
                            text = "ملخص المبيعات المعروضة (${uiState.selectedBranchNameAr})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                        SampleTagBadge(text = "بيانات نموذجية")
                    }
                    Text(
                        text = CurrencyFormatter.formatSdg(totalSales, showCode = true),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandGreen
                    ) {
                        Text(
                            text = "عدد نماذج الفواتير: ${uiState.salesItems.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            PrimaryLargeButton(
                text = "إنشاء فاتورة بيع جديدة",
                icon = Icons.Filled.PointOfSale,
                onClick = { onOpenModal(PreviewModalType.NEW_SALE) },
                testTag = "btn_new_sale_preview",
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
                    selected = uiState.selectedPaymentFilter == null,
                    onClick = { onSelectPaymentFilter(null) },
                    label = { Text("كل طرق الدفع") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = PureWhite,
                        containerColor = PureWhite,
                        labelColor = TextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = uiState.selectedPaymentFilter == null,
                        borderColor = OutlineMist
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                PaymentMethod.entries.forEach { method ->
                    val selected = uiState.selectedPaymentFilter == method
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPaymentFilter(method) },
                        label = { Text(method.labelAr) },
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

        items(uiState.salesItems, key = { it.id }) { sale ->
            val branchCity = uiState.branches.firstOrNull { it.id == sale.branchId }?.cityAr ?: "الفرع"
            SalePreviewCard(sale = sale, branchCityAr = branchCity)
        }
    }
}

@Composable
private fun SalePreviewCard(
    sale: SalePreviewItem,
    branchCityAr: String
) {
    val isCredit = sale.paymentMethod == PaymentMethod.CREDIT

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
                    text = "${sale.referenceCode} • ${sale.customerLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                SampleTagBadge(text = "نموذج عرض")
            }

            Text(
                text = sale.summaryAr,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondarySlate
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isCredit) WarningAmberSoft else BrandGreenSoft,
                        border = if (isCredit) BorderStroke(1.dp, WarningAmber.copy(alpha = 0.6f)) else null
                    ) {
                        Text(
                            text = sale.paymentMethod.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCredit) WarningAmberText else BrandGreen,
                            fontWeight = FontWeight.Bold,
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
                    text = CurrencyFormatter.formatSdg(sale.amountSdg),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrandGreen
                )
            }
        }
    }
}
