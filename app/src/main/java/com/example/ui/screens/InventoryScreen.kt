package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.InventoryItem
import com.example.data.model.SolarCategory
import com.example.data.model.StockMovementRecord
import com.example.data.model.StockMovementType
import com.example.ui.components.BranchFilterStrip
import com.example.ui.components.PrimaryLargeButton
import com.example.ui.components.SampleTagBadge
import com.example.ui.theme.AccountingRed
import com.example.ui.theme.AccountingRedSoft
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
fun InventoryScreen(
    uiState: AccountingUiState,
    onSelectBranch: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (SolarCategory) -> Unit,
    onOpenModal: (PreviewModalType) -> Unit,
    onEditItem: (InventoryItem) -> Unit,
    onRecordMovement: (InventoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalValue = uiState.inventoryItems.sumOf { it.totalValueSdg }
    val lowStockCount = uiState.inventoryItems.count { it.isLowStock }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("inventory_screen"),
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إجمالي قيمة المخزون (${uiState.selectedBranchNameAr})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                        SampleTagBadge(text = "نسخة اختبارية")
                    }
                    Text(
                        text = CurrencyFormatter.formatSdg(totalValue, showCode = true),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الأصناف: ${uiState.inventoryItems.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                        if (lowStockCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = WarningAmber
                            ) {
                                Text(
                                    text = "تنبيه نقص: $lowStockCount أصناف",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            PrimaryLargeButton(
                text = "إضافة صنف جديد للمخزون",
                icon = Icons.Filled.Add,
                onClick = { onOpenModal(PreviewModalType.NEW_INVENTORY_ITEM) },
                testTag = "btn_add_inventory_preview",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            BranchFilterStrip(
                branches = uiState.branches,
                selectedBranchId = uiState.selectedBranchId,
                onSelectBranch = onSelectBranch
            )
        }

        item {
            OutlinedTextField(
                value = uiState.inventorySearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("ابحث باسم الصنف أو الرمز (SKU)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث", tint = NavyPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = NavyPrimary,
                    unfocusedBorderColor = OutlineMist,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inventory_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolarCategory.entries.forEach { cat ->
                    val selected = uiState.selectedSolarCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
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

        if (uiState.inventoryItems.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, OutlineMist)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Inventory2,
                            contentDescription = null,
                            tint = NavyPrimary.copy(alpha = 0.55f),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "لا توجد أصناف مطابقة للبحث الحالي",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        } else {
            items(uiState.inventoryItems, key = { it.id }) { item ->
                val branchCity = uiState.branches.firstOrNull { it.id == item.branchId }?.cityAr ?: "الفرع"
                InventoryItemCard(
                    item = item,
                    branchCityAr = branchCity,
                    onEdit = { onEditItem(item) },
                    onStockMovement = { onRecordMovement(item) }
                )
            }
        }

        if (uiState.stockMovements.isNotEmpty()) {
            item {
                Text(
                    text = "سجل حركات المخزون الأخيرة",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(uiState.stockMovements.take(8), key = { it.id }) { movement ->
                StockMovementLogCard(movement = movement)
            }
        }
    }
}

@Composable
private fun InventoryItemCard(
    item: InventoryItem,
    branchCityAr: String,
    onEdit: () -> Unit,
    onStockMovement: () -> Unit
) {
    val productImageRes = resolveInventoryProductImage(item)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inventory_card_${item.sku}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, if (item.isLowStock) WarningAmber.copy(alpha = 0.7f) else OutlineMist),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, OutlineMist),
                    modifier = Modifier.size(68.dp)
                ) {
                    Image(
                        painter = painterResource(id = productImageRes),
                        contentDescription = item.nameAr,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = item.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "${item.specLabel} • ${item.sku}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondarySlate
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyContainerLight
                ) {
                    Text(
                        text = item.category.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyContainerLight
                ) {
                    Text(
                        text = branchCityAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (item.isLowStock) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = WarningAmberSoft,
                        border = BorderStroke(1.dp, WarningAmber)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "تنبيه نقص",
                                tint = WarningAmberText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "مخزون منخفض",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmberText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandGreenSoft
                    ) {
                        Text(
                            text = "متوفر",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الكمية المتوفرة",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondarySlate
                    )
                    Text(
                        text = "${CurrencyFormatter.formatNumber(item.quantity)} وحدة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "سعر الوحدة: ${CurrencyFormatter.formatSdg(item.unitPriceSdg)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondarySlate
                    )
                    Text(
                        text = CurrencyFormatter.formatSdg(item.totalValueSdg),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandGreen
                    )
                }
            }

            HorizontalDivider(color = OutlineMist)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onStockMovement,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NavyPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NavyContainerLight,
                        contentColor = NavyPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_stock_movement_${item.sku}")
                ) {
                    Icon(Icons.Filled.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حركة مخزون", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OutlineMist),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhite,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_edit_item_${item.sku}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تعديل", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StockMovementLogCard(movement: StockMovementRecord) {
    val deltaText = if (movement.quantityChange >= 0) "+${movement.quantityChange}" else "${movement.quantityChange}"
    val isPositive = movement.quantityChange >= 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineMist)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = movement.itemNameAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${movement.movementType.labelAr} • ${movement.noteAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondarySlate
                )
                Text(
                    text = "الرصيد بعد الحركة: ${movement.resultingQuantity} • ${movement.timeLabelAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondarySlate
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isPositive) BrandGreenSoft else AccountingRedSoft
            ) {
                Text(
                    text = deltaText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isPositive) BrandGreen else AccountingRed,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@DrawableRes
private fun resolveInventoryProductImage(item: InventoryItem): Int {
    return when (item.category) {
        SolarCategory.INVERTERS -> R.drawable.img_yawahab_inverter_12kw
        SolarCategory.PANELS -> R.drawable.img_product_solar_panel
        SolarCategory.BATTERIES -> R.drawable.img_product_solar_battery
        SolarCategory.CONTROLLERS, SolarCategory.ACCESSORIES, SolarCategory.ALL -> R.drawable.img_product_mppt_controller
    }
}
