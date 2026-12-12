package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PurchasePreviewItem
import com.example.ui.components.BranchFilterStrip
import com.example.ui.components.PrimaryLargeButton
import com.example.ui.components.SampleDataDisclaimerBanner
import com.example.ui.components.SampleTagBadge
import com.example.ui.theme.AccountingBlue
import com.example.ui.theme.AccountingBlueSoft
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
fun PurchasesScreen(
    uiState: AccountingUiState,
    onSelectBranch: (String?) -> Unit,
    onOpenModal: (PreviewModalType) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPurchases = uiState.purchasesItems.sumOf { it.amountSdg }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("purchases_screen"),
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
                            text = "إجمالي المشتريات المعروضة (${uiState.selectedBranchNameAr})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                        SampleTagBadge(text = "بيانات نموذجية")
                    }
                    Text(
                        text = CurrencyFormatter.formatSdg(totalPurchases, showCode = true),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "طلبات التوريد والشحنات: ${uiState.purchasesItems.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                }
            }
        }

        item {
            PrimaryLargeButton(
                text = "تسجيل فاتورة شراء جديدة",
                icon = Icons.Filled.LocalShipping,
                onClick = { onOpenModal(PreviewModalType.NEW_PURCHASE) },
                testTag = "btn_new_purchase_preview",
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

        items(uiState.purchasesItems, key = { it.id }) { purchase ->
            val branchCity = uiState.branches.firstOrNull { it.id == purchase.branchId }?.cityAr ?: "الفرع"
            PurchasePreviewCard(purchase = purchase, branchCityAr = branchCity)
        }
    }
}

@Composable
private fun PurchasePreviewCard(
    purchase: PurchasePreviewItem,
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
                    text = "${purchase.referenceCode} • ${purchase.supplierLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                SampleTagBadge(text = "نموذج عرض")
            }

            Text(
                text = purchase.summaryAr,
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
                        color = if (purchase.isReceived) BrandGreenSoft else WarningAmberSoft,
                        border = if (!purchase.isReceived) BorderStroke(1.dp, WarningAmber.copy(alpha = 0.6f)) else null
                    ) {
                        Text(
                            text = purchase.statusLabelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (purchase.isReceived) BrandGreen else WarningAmberText,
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
                Surface(shape = RoundedCornerShape(8.dp), color = AccountingBlueSoft) {
                    Text(
                        text = CurrencyFormatter.formatSdg(purchase.amountSdg),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AccountingBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
