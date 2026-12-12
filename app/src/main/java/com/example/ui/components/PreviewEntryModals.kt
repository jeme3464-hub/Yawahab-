package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Branch
import com.example.data.model.ExpenseCategory
import com.example.data.model.InventoryItem
import com.example.data.model.PaymentMethod
import com.example.data.model.SolarCategory
import com.example.data.model.StockMovementType
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.NavyContainerLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondarySlate
import com.example.ui.theme.WarningAmberSoft
import com.example.ui.theme.WarningAmberText
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.PreviewModalType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationHubModalSheet(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "أقسام النظام المحاسبي",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "YA WAHAB ACCOUNTING • TEST VERSION",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondarySlate
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_nav_hub_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val destinations = AppDestination.entries
            val rows = destinations.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { dest ->
                            val isSelected = dest == currentDestination
                            Card(
                                onClick = {
                                    onNavigate(dest)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 96.dp)
                                    .testTag("hub_${dest.testTag}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) NavyPrimary else PureWhite
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 0.dp else 1.dp,
                                    color = OutlineMist
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) PureWhite.copy(alpha = 0.16f) else NavyContainerLight,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.titleAr,
                                                tint = if (isSelected) PureWhite else NavyPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = dest.titleAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PureWhite else TextPrimary
                                    )
                                    Text(
                                        text = dest.subtitleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) PureWhite.copy(alpha = 0.85f) else TextSecondarySlate,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewSalePreviewModal(
    branches: List<Branch>,
    inventoryItems: List<InventoryItem>,
    selectedBranchId: String?,
    onSubmit: (
        customer: String,
        summary: String,
        branchId: String,
        method: PaymentMethod,
        amountSdg: Long,
        linkedItemId: String?,
        linkedQty: Int
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultBranch = selectedBranchId ?: branches.firstOrNull()?.id ?: "br_khartoum"
    var customer by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("1250000") }
    var branchId by remember { mutableStateOf(defaultBranch) }
    var method by remember { mutableStateOf(PaymentMethod.BANKAK) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var qtyText by remember { mutableStateOf("1") }

    val branchItems = remember(inventoryItems, branchId) {
        inventoryItems.filter { it.branchId == branchId && it.quantity > 0 }
    }

    PreviewFormSheetShell(
        titleAr = "تسجيل فاتورة بيع (SDG)",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = customer,
            onValueChange = { customer = it },
            label = { Text("اسم العميل") },
            placeholder = { Text("مثال: عميل منظومة منزلية") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_sale_customer")
        )
        BranchPickerChips(branches = branches, selectedId = branchId, onSelect = {
            branchId = it
            selectedItemId = null
        })

        if (branchItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "اختيار صنف من المخزون (اختياري لخصم الكمية تلقائياً)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedItemId == null,
                        onClick = { selectedItemId = null },
                        label = { Text("فاتورة يدوية") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = PureWhite
                        )
                    )
                    branchItems.forEach { item ->
                        FilterChip(
                            selected = selectedItemId == item.id,
                            onClick = {
                                selectedItemId = item.id
                                val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                amountText = (item.unitPriceSdg * qty).toString()
                                if (summary.isBlank()) {
                                    summary = "${item.nameAr} × $qty"
                                }
                            },
                            label = { Text("${item.nameAr} (${item.quantity})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        if (selectedItemId != null) {
            val picked = branchItems.firstOrNull { it.id == selectedItemId }
            OutlinedTextField(
                value = qtyText,
                onValueChange = { raw ->
                    val filtered = raw.filter(Char::isDigit)
                    qtyText = filtered
                    val qty = filtered.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    if (picked != null) {
                        amountText = (picked.unitPriceSdg * qty).toString()
                        summary = "${picked.nameAr} × $qty"
                    }
                },
                label = { Text("الكمية المباعة") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = summary,
            onValueChange = { summary = it },
            label = { Text("بيان المعدات الشمسية") },
            placeholder = { Text("مثال: لوحين 550W + محول 3.2kVA") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_sale_summary")
        )
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter(Char::isDigit) },
            label = { Text("المبلغ الإجمالي (جنيه سوداني SDG)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_sale_amount")
        )
        PaymentMethodChips(selected = method, onSelect = { method = it })
        Spacer(modifier = Modifier.height(6.dp))
        PrimaryLargeButton(
            text = "حفظ فاتورة البيع",
            icon = Icons.Filled.Save,
            onClick = {
                val amount = amountText.toLongOrNull()?.coerceAtLeast(100L) ?: 100_000L
                val qty = if (selectedItemId != null) (qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1) else 0
                onSubmit(customer, summary, branchId, method, amount, selectedItemId, qty)
            },
            testTag = "submit_preview_sale",
            containerColor = BrandGreen,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NewPurchasePreviewModal(
    branches: List<Branch>,
    inventoryItems: List<InventoryItem>,
    selectedBranchId: String?,
    onSubmit: (
        supplier: String,
        summary: String,
        branchId: String,
        amountSdg: Long,
        isReceived: Boolean,
        linkedItemId: String?,
        linkedQty: Int
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultBranch = selectedBranchId ?: branches.firstOrNull()?.id ?: "br_khartoum"
    var supplier by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("2500000") }
    var branchId by remember { mutableStateOf(defaultBranch) }
    var isReceived by remember { mutableStateOf(true) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var qtyText by remember { mutableStateOf("5") }

    val branchItems = remember(inventoryItems, branchId) {
        inventoryItems.filter { it.branchId == branchId }
    }

    PreviewFormSheetShell(
        titleAr = "تسجيل فاتورة شراء (SDG)",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = supplier,
            onValueChange = { supplier = it },
            label = { Text("اسم المورد") },
            placeholder = { Text("مثال: مورد بورتسودان للتوريد") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        BranchPickerChips(branches = branches, selectedId = branchId, onSelect = {
            branchId = it
            selectedItemId = null
        })

        if (branchItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "توريد إلى صنف بالمخزون (اختياري)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedItemId == null,
                        onClick = { selectedItemId = null },
                        label = { Text("فاتورة عامة") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = PureWhite
                        )
                    )
                    branchItems.forEach { item ->
                        FilterChip(
                            selected = selectedItemId == item.id,
                            onClick = {
                                selectedItemId = item.id
                                val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                if (summary.isBlank()) summary = "توريد ${item.nameAr} × $qty"
                            },
                            label = { Text(item.nameAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        if (selectedItemId != null) {
            OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it.filter(Char::isDigit) },
                label = { Text("الكمية الموردة") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = summary,
            onValueChange = { summary = it },
            label = { Text("تفاصيل الشحنة") },
            placeholder = { Text("مثال: 10 ألواح شمسية + بطاريات") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter(Char::isDigit) },
            label = { Text("قيمة المشتريات (ج.س SDG)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تم استلام الشحنة وإضافتها للمخزن",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
            Switch(checked = isReceived, onCheckedChange = { isReceived = it })
        }
        PrimaryLargeButton(
            text = "حفظ فاتورة الشراء",
            icon = Icons.Filled.Save,
            onClick = {
                val amount = amountText.toLongOrNull()?.coerceAtLeast(100L) ?: 500_000L
                val qty = if (selectedItemId != null) (qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1) else 0
                onSubmit(supplier, summary, branchId, amount, isReceived, selectedItemId, qty)
            },
            testTag = "submit_preview_purchase",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NewExpensePreviewModal(
    branches: List<Branch>,
    selectedBranchId: String?,
    onSubmit: (title: String, category: ExpenseCategory, branchId: String, amountSdg: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultBranch = selectedBranchId ?: branches.firstOrNull()?.id ?: "br_khartoum"
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("150000") }
    var branchId by remember { mutableStateOf(defaultBranch) }
    var category by remember { mutableStateOf(ExpenseCategory.TRANSPORT) }

    PreviewFormSheetShell(
        titleAr = "تسجيل مصروف تشغيلي (SDG)",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("بيان المصروف") },
            placeholder = { Text("مثال: ترحيل بضاعة بين الفروع") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter(Char::isDigit) },
            label = { Text("المبلغ (ج.س SDG)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExpenseCategory.entries.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat.labelAr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }
        BranchPickerChips(branches = branches, selectedId = branchId, onSelect = { branchId = it })
        PrimaryLargeButton(
            text = "حفظ المصروف",
            icon = Icons.Filled.Save,
            onClick = {
                val amount = amountText.toLongOrNull()?.coerceAtLeast(100L) ?: 50_000L
                onSubmit(title, category, branchId, amount)
            },
            testTag = "submit_preview_expense",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NewInventoryPreviewModal(
    branches: List<Branch>,
    selectedBranchId: String?,
    onSubmit: (name: String, spec: String, category: SolarCategory, branchId: String, qty: Int, price: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultBranch = selectedBranchId ?: branches.firstOrNull()?.id ?: "br_khartoum"
    var name by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("10") }
    var priceText by remember { mutableStateOf("350000") }
    var branchId by remember { mutableStateOf(defaultBranch) }
    var category by remember { mutableStateOf(SolarCategory.PANELS) }

    PreviewFormSheetShell(
        titleAr = "إضافة صنف جديد للمخزون",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("اسم الصنف") },
            placeholder = { Text("مثال: لوح شمسي 580 واط") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = spec,
            onValueChange = { spec = it },
            label = { Text("المواصفات الفنية") },
            placeholder = { Text("مثال: Mono PERC Half-Cell") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it.filter(Char::isDigit) },
                label = { Text("الكمية") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter(Char::isDigit) },
                label = { Text("سعر الوحدة (ج.س)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1.4f)
            )
        }
        SolarCategoryPickerRow(selected = category, onSelect = { category = it })
        BranchPickerChips(branches = branches, selectedId = branchId, onSelect = { branchId = it })
        PrimaryLargeButton(
            text = "حفظ الصنف بالمخزون",
            icon = Icons.Filled.Save,
            onClick = {
                val qty = qtyText.toIntOrNull()?.coerceAtLeast(0) ?: 1
                val price = priceText.toLongOrNull()?.coerceAtLeast(100L) ?: 100_000L
                onSubmit(name, spec, category, branchId, qty, price)
            },
            testTag = "submit_preview_inventory",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun EditInventoryItemModal(
    item: InventoryItem,
    branches: List<Branch>,
    onSubmit: (
        itemId: String,
        sku: String,
        nameAr: String,
        specLabel: String,
        category: SolarCategory,
        branchId: String,
        minStockAlert: Int,
        unitPriceSdg: Long
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var sku by remember(item.id) { mutableStateOf(item.sku) }
    var name by remember(item.id) { mutableStateOf(item.nameAr) }
    var spec by remember(item.id) { mutableStateOf(item.specLabel) }
    var priceText by remember(item.id) { mutableStateOf(item.unitPriceSdg.toString()) }
    var minAlertText by remember(item.id) { mutableStateOf(item.minStockAlert.toString()) }
    var branchId by remember(item.id) { mutableStateOf(item.branchId) }
    var category by remember(item.id) { mutableStateOf(item.category) }

    PreviewFormSheetShell(
        titleAr = "تعديل بيانات الصنف",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("اسم الصنف") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_edit_item_name")
        )
        OutlinedTextField(
            value = spec,
            onValueChange = { spec = it },
            label = { Text("المواصفات الفنية") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = sku,
                onValueChange = { sku = it },
                label = { Text("رمز الصنف (SKU)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = minAlertText,
                onValueChange = { minAlertText = it.filter(Char::isDigit) },
                label = { Text("حد التنبيه") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.9f)
            )
        }
        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it.filter(Char::isDigit) },
            label = { Text("سعر الوحدة (ج.س SDG)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_edit_item_price")
        )
        SolarCategoryPickerRow(selected = category, onSelect = { category = it })
        BranchPickerChips(branches = branches, selectedId = branchId, onSelect = { branchId = it })
        PrimaryLargeButton(
            text = "حفظ التعديلات",
            icon = Icons.Filled.Save,
            onClick = {
                val price = priceText.toLongOrNull()?.coerceAtLeast(100L) ?: item.unitPriceSdg
                val minAlert = minAlertText.toIntOrNull()?.coerceAtLeast(0) ?: item.minStockAlert
                onSubmit(item.id, sku, name, spec, category, branchId, minAlert, price)
            },
            testTag = "submit_edit_inventory",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun StockMovementModal(
    item: InventoryItem,
    onSubmit: (itemId: String, type: StockMovementType, quantityValue: Int, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var movementType by remember(item.id) { mutableStateOf(StockMovementType.STOCK_IN) }
    var quantityText by remember(item.id) { mutableStateOf("1") }
    var note by remember(item.id) { mutableStateOf("") }

    PreviewFormSheetShell(
        titleAr = "تسجيل حركة مخزون",
        onDismiss = onDismiss
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NavyContainerLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "الرصيد الحالي: ${CurrencyFormatter.formatNumber(item.quantity)} وحدة",
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "نوع الحركة",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StockMovementType.entries.forEach { type ->
                    FilterChip(
                        selected = movementType == type,
                        onClick = {
                            movementType = type
                            if (type == StockMovementType.ADJUSTMENT) {
                                quantityText = item.quantity.toString()
                            }
                        },
                        label = { Text(type.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        OutlinedTextField(
            value = quantityText,
            onValueChange = { quantityText = it.filter(Char::isDigit) },
            label = {
                Text(
                    when (movementType) {
                        StockMovementType.STOCK_IN -> "الكمية المضافة (+)"
                        StockMovementType.STOCK_OUT -> "الكمية المصروفة (-)"
                        StockMovementType.ADJUSTMENT -> "الكمية الفعلية الجديدة بعد الجرد"
                    }
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_stock_movement_qty")
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("ملاحظة / سبب الحركة") },
            placeholder = { Text("مثال: توريد شحنة جديدة أو جرد دوري") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        PrimaryLargeButton(
            text = "اعتماد وحفظ الحركة",
            icon = Icons.Filled.Save,
            onClick = {
                val qtyVal = quantityText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                onSubmit(item.id, movementType, qtyVal, note)
            },
            testTag = "submit_stock_movement",
            containerColor = BrandGreen,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NewBranchPreviewModal(
    onSubmit: (name: String, city: String, manager: String, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var manager by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    PreviewFormSheetShell(
        titleAr = "إضافة فرع جديد",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("اسم الفرع") },
            placeholder = { Text("مثال: فرع كسلا") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("المدينة / الولاية") },
            placeholder = { Text("مثال: كسلا") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = manager,
            onValueChange = { manager = it },
            label = { Text("مسؤول الفرع") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("رقم التواصل") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        PrimaryLargeButton(
            text = "حفظ الفرع",
            icon = Icons.Filled.Add,
            onClick = { onSubmit(name, city, manager, phone) },
            testTag = "submit_preview_branch",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreviewFormSheetShell(
    titleAr: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titleAr,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarningAmberSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = WarningAmberText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "نسخة اختبارية (TEST VERSION) — يتم الحفظ محلياً على الجهاز وتحديث الأرصدة مباشرة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarningAmberText
                    )
                }
            }

            content()
        }
    }
}

@Composable
private fun SolarCategoryPickerRow(
    selected: SolarCategory,
    onSelect: (SolarCategory) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SolarCategory.entries.filter { it != SolarCategory.ALL }.forEach { cat ->
            FilterChip(
                selected = selected == cat,
                onClick = { onSelect(cat) },
                label = { Text(cat.labelAr) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NavyPrimary,
                    selectedLabelColor = PureWhite
                )
            )
        }
    }
}

@Composable
private fun BranchPickerChips(
    branches: List<Branch>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "الفرع",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            branches.forEach { branch ->
                FilterChip(
                    selected = selectedId == branch.id,
                    onClick = { onSelect(branch.id) },
                    label = { Text(branch.cityAr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodChips(
    selected: PaymentMethod,
    onSelect: (PaymentMethod) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "طريقة الدفع",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PaymentMethod.entries.forEach { method ->
                FilterChip(
                    selected = selected == method,
                    onClick = { onSelect(method) },
                    label = { Text(method.labelAr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }
    }
}
