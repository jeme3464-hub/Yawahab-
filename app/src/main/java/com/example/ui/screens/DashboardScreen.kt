package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BranchFilterStrip
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.OfflineSyncReadinessCard
import com.example.ui.components.PrimaryLargeButton
import com.example.ui.components.SampleDataDisclaimerBanner
import com.example.ui.components.SampleTagBadge
import com.example.ui.components.SecondaryLargeButton
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.AccountingBlue
import com.example.ui.theme.AccountingBlueSoft
import com.example.ui.theme.AccountingGreen
import com.example.ui.theme.AccountingGreenSoft
import com.example.ui.theme.AccountingRed
import com.example.ui.theme.AccountingRedSoft
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.NavyContainerLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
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
fun DashboardScreen(
    uiState: AccountingUiState,
    onSelectBranch: (String?) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onOpenModal: (PreviewModalType) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            OfficialBrandDashboardHeader(
                branchNameAr = uiState.selectedBranchNameAr,
                cashBalanceSdg = uiState.dashboardKpis.cashBalanceSdg,
                inventoryValueSdg = uiState.dashboardKpis.inventoryValueSdg
            )
        }

        item {
            SampleDataDisclaimerBanner()
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "تصفية حسب الفرع",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                BranchFilterStrip(
                    branches = uiState.branches,
                    selectedBranchId = uiState.selectedBranchId,
                    onSelectBranch = onSelectBranch
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ملخص اليوم والأرصدة (SDG)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    SampleTagBadge(text = "بيانات نموذجية")
                }

                // Today's Sales (#38B54A positive indicator) + Today's Purchases (#21409A/#276BA8)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        titleAr = "مبيعات اليوم",
                        valueText = CurrencyFormatter.formatSdg(uiState.dashboardKpis.todaySalesSdg),
                        icon = Icons.Filled.PointOfSale,
                        iconTint = AccountingGreen,
                        iconContainerColor = AccountingGreenSoft,
                        valueColor = AccountingGreen,
                        subtitleAr = "فواتير نموذجية",
                        onClick = { onNavigate(AppDestination.SALES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_today_sales")
                    )
                    KpiMetricCard(
                        titleAr = "مشتريات اليوم",
                        valueText = CurrencyFormatter.formatSdg(uiState.dashboardKpis.todayPurchasesSdg),
                        icon = Icons.Filled.LocalShipping,
                        iconTint = AccountingBlue,
                        iconContainerColor = AccountingBlueSoft,
                        valueColor = TextPrimary,
                        subtitleAr = "توريدات نموذجية",
                        onClick = { onNavigate(AppDestination.PURCHASES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_today_purchases")
                    )
                }

                // Today's Expenses + Cash Balance (#38B54A positive balance)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        titleAr = "مصروفات اليوم",
                        valueText = CurrencyFormatter.formatSdg(uiState.dashboardKpis.todayExpensesSdg),
                        icon = Icons.Filled.ReceiptLong,
                        iconTint = AccountingRed,
                        iconContainerColor = AccountingRedSoft,
                        valueColor = TextPrimary,
                        subtitleAr = "مصروفات تشغيلية",
                        onClick = { onNavigate(AppDestination.EXPENSES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_today_expenses")
                    )
                    KpiMetricCard(
                        titleAr = "الرصيد النقدي",
                        valueText = CurrencyFormatter.formatSdg(uiState.dashboardKpis.cashBalanceSdg),
                        icon = Icons.Filled.AccountBalanceWallet,
                        iconTint = AccountingGreen,
                        iconContainerColor = AccountingGreenSoft,
                        valueColor = AccountingGreen,
                        subtitleAr = "خزينة الفروع",
                        onClick = { onNavigate(AppDestination.BRANCHES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_cash_balance")
                    )
                }

                // Inventory Value full-width card (#FBB040 highlight icon)
                KpiMetricCard(
                    titleAr = "إجمالي قيمة المخزون",
                    valueText = CurrencyFormatter.formatSdg(uiState.dashboardKpis.inventoryValueSdg, showCode = true),
                    icon = Icons.Filled.Inventory2,
                    iconTint = WarningAmberText,
                    iconContainerColor = WarningAmberSoft,
                    valueColor = TextPrimary,
                    subtitleAr = "${uiState.inventoryItems.size} أصناف محفوظة محلياً",
                    onClick = { onNavigate(AppDestination.INVENTORY) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kpi_inventory_value")
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "إجراءات سريعة",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrimaryLargeButton(
                        text = "فاتورة بيع",
                        icon = Icons.Filled.PointOfSale,
                        onClick = { onOpenModal(PreviewModalType.NEW_SALE) },
                        testTag = "quick_action_sale",
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryLargeButton(
                        text = "فاتورة شراء",
                        icon = Icons.Filled.AddShoppingCart,
                        onClick = { onOpenModal(PreviewModalType.NEW_PURCHASE) },
                        testTag = "quick_action_purchase",
                        containerColor = NavySecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryLargeButton(
                        text = "تسجيل مصروف",
                        icon = Icons.Filled.ReceiptLong,
                        onClick = { onOpenModal(PreviewModalType.NEW_EXPENSE) },
                        testTag = "quick_action_expense",
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryLargeButton(
                        text = "إضافة للمخزون",
                        icon = Icons.Filled.Inventory2,
                        onClick = { onOpenModal(PreviewModalType.NEW_INVENTORY_ITEM) },
                        testTag = "quick_action_inventory",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            OfficialProductIllustrationTile(
                onOpenInventory = { onNavigate(AppDestination.INVENTORY) }
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "الوصول السريع للأقسام",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                val shortcutDestinations = listOf(
                    AppDestination.BRANCHES,
                    AppDestination.REPORTS,
                    AppDestination.PURCHASES,
                    AppDestination.EXPENSES
                )
                shortcutDestinations.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { dest ->
                            ModuleShortcutTile(
                                destination = dest,
                                onClick = { onNavigate(dest) },
                                modifier = Modifier.weight(1f)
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
private fun OfficialBrandDashboardHeader(
    branchNameAr: String,
    cashBalanceSdg: Long,
    inventoryValueSdg: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineMist),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, OutlineMist),
                    modifier = Modifier.size(62.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_yawahab_official_logo),
                        contentDescription = "شعار شركة YA WAHAB الرسمي",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                            .testTag("img_official_yawahab_logo")
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "YA WAHAB",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "يا وهاب",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen
                        )
                    }
                    Text(
                        text = "للأنشطة المتعددة والإستثمار المحدودة",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "YA WAHAB ACCOUNTING • الجنيه السوداني (SDG)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondarySlate
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 5.dp, height = 44.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(WarningAmber)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(BrandGreen)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyPrimary)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PureWhite.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Store,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = branchNameAr,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = PureWhite
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BrandGreen
                        ) {
                            Text(
                                text = "SDG",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الرصيد النقدي (عينة)",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            text = CurrencyFormatter.formatSdg(cashBalanceSdg),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "قيمة المخزون (عينة)",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            text = CurrencyFormatter.formatSdg(inventoryValueSdg),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = WarningAmber
                        )
                    }
                }
            }
        }
    }
}

/**
 * Small, restrained product illustration tile (not a background) linking to Inventory.
 */
@Composable
private fun OfficialProductIllustrationTile(
    onOpenInventory: () -> Unit
) {
    Card(
        onClick = onOpenInventory,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_official_inverter_preview"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineMist)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, OutlineMist),
                modifier = Modifier.size(56.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_yawahab_inverter_12kw),
                    contentDescription = "صورة توضيحية لمحول الطاقة الشمسية 12KW",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "محول الطاقة الهجين 12KW — YA WAHAB",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "عرض صور وأصناف المعدات الشمسية في قسم المخزون",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondarySlate
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "فتح المخزون",
                tint = NavyPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ModuleShortcutTile(
    destination: AppDestination,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag("shortcut_${destination.testTag}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineMist)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NavyContainerLight,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = destination.selectedIcon,
                            contentDescription = destination.titleAr,
                            tint = NavyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = destination.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = NavyPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
