package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.BranchEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.SaleEntity
import com.example.data.local.StockMovementEntity
import com.example.data.local.YaWahabDatabase
import com.example.data.model.Branch
import com.example.data.model.DashboardKpis
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpensePreviewItem
import com.example.data.model.InventoryItem
import com.example.data.model.PaymentMethod
import com.example.data.model.PurchasePreviewItem
import com.example.data.model.SalePreviewItem
import com.example.data.model.SolarCategory
import com.example.data.model.StockMovementRecord
import com.example.data.model.StockMovementType
import com.example.data.model.SyncArchitectureStatus
import com.example.data.model.SyncStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomAccountingRepository(
    private val database: YaWahabDatabase
) : AccountingRepository {

    private val dao = database.accountingDao()

    override suspend fun ensureInitialized() {
        database.withTransaction {
            if (dao.getBranchCount() == 0) {
                val now = System.currentTimeMillis()
                dao.insertBranches(seedBranches(now))
                dao.insertInventoryItems(seedInventory(now))
                dao.insertSales(seedSales(now))
                dao.insertPurchases(seedPurchases(now))
                dao.insertExpenses(seedExpenses(now))
            }
        }
    }

    override fun observeBranches(): Flow<List<Branch>> =
        combine(dao.observeBranches(), dao.observeAllInventory()) { branchEntities, inventoryEntities ->
            branchEntities.map { entity ->
                val invValue = inventoryEntities
                    .filter { it.branchId == entity.id }
                    .sumOf { it.quantity.toLong() * it.unitPriceSdg }
                Branch(
                    id = entity.id,
                    nameAr = entity.nameAr,
                    cityAr = entity.cityAr,
                    code = entity.code,
                    managerLabel = entity.managerLabel,
                    phoneLabel = entity.phoneLabel,
                    sampleCashBalanceSdg = entity.cashBalanceSdg,
                    sampleInventoryValueSdg = invValue,
                    isHeadquarters = entity.isHeadquarters,
                    syncStatus = runCatching { SyncStatus.valueOf(entity.syncStatusName) }.getOrDefault(SyncStatus.LOCAL_ONLY),
                    isSampleData = entity.isTestData
                )
            }
        }

    override fun observeDashboardKpis(selectedBranchId: String?): Flow<DashboardKpis> =
        combine(
            observeBranches(),
            observeInventory(selectedBranchId),
            observeSales(selectedBranchId),
            observePurchases(selectedBranchId),
            observeExpenses(selectedBranchId)
        ) { branches, inventory, sales, purchases, expenses ->
            val filteredBranches = if (selectedBranchId == null) branches else branches.filter { it.id == selectedBranchId }
            DashboardKpis(
                todaySalesSdg = sales.sumOf { it.amountSdg },
                todayPurchasesSdg = purchases.sumOf { it.amountSdg },
                todayExpensesSdg = expenses.sumOf { it.amountSdg },
                cashBalanceSdg = filteredBranches.sumOf { it.sampleCashBalanceSdg },
                inventoryValueSdg = inventory.sumOf { it.totalValueSdg },
                isSampleData = true
            )
        }

    override fun observeInventory(selectedBranchId: String?): Flow<List<InventoryItem>> {
        val source = if (selectedBranchId == null) dao.observeAllInventory() else dao.observeBranchInventory(selectedBranchId)
        return source.map { list ->
            list.map { entity ->
                InventoryItem(
                    id = entity.id,
                    sku = entity.sku,
                    nameAr = entity.nameAr,
                    specLabel = entity.specLabel,
                    category = runCatching { SolarCategory.valueOf(entity.categoryName) }.getOrDefault(SolarCategory.ACCESSORIES),
                    branchId = entity.branchId,
                    quantity = entity.quantity,
                    minStockAlert = entity.minStockAlert,
                    unitPriceSdg = entity.unitPriceSdg,
                    syncStatus = runCatching { SyncStatus.valueOf(entity.syncStatusName) }.getOrDefault(SyncStatus.LOCAL_ONLY),
                    isSampleData = entity.isTestData
                )
            }
        }
    }

    override fun observeStockMovements(selectedBranchId: String?): Flow<List<StockMovementRecord>> {
        val source = if (selectedBranchId == null) dao.observeAllStockMovements() else dao.observeBranchStockMovements(selectedBranchId)
        return source.map { list ->
            list.map { entity ->
                StockMovementRecord(
                    id = entity.id,
                    itemId = entity.itemId,
                    itemNameAr = entity.itemNameAr,
                    branchId = entity.branchId,
                    movementType = runCatching { StockMovementType.valueOf(entity.movementTypeName) }.getOrDefault(StockMovementType.ADJUSTMENT),
                    quantityChange = entity.quantityChange,
                    resultingQuantity = entity.resultingQuantity,
                    noteAr = entity.noteAr,
                    timeLabelAr = formatTimestampAr(entity.createdAtEpochMs)
                )
            }
        }
    }

    override fun observeSales(selectedBranchId: String?): Flow<List<SalePreviewItem>> {
        val source = if (selectedBranchId == null) dao.observeAllSales() else dao.observeBranchSales(selectedBranchId)
        return source.map { list ->
            list.map { entity ->
                SalePreviewItem(
                    id = entity.id,
                    referenceCode = entity.referenceCode,
                    customerLabel = entity.customerLabel,
                    summaryAr = entity.summaryAr,
                    branchId = entity.branchId,
                    paymentMethod = runCatching { PaymentMethod.valueOf(entity.paymentMethodName) }.getOrDefault(PaymentMethod.CASH),
                    amountSdg = entity.amountSdg,
                    timeLabelAr = formatTimestampAr(entity.createdAtEpochMs),
                    syncStatus = runCatching { SyncStatus.valueOf(entity.syncStatusName) }.getOrDefault(SyncStatus.LOCAL_ONLY),
                    isSamplePreview = entity.isTestData
                )
            }
        }
    }

    override fun observePurchases(selectedBranchId: String?): Flow<List<PurchasePreviewItem>> {
        val source = if (selectedBranchId == null) dao.observeAllPurchases() else dao.observeBranchPurchases(selectedBranchId)
        return source.map { list ->
            list.map { entity ->
                PurchasePreviewItem(
                    id = entity.id,
                    referenceCode = entity.referenceCode,
                    supplierLabel = entity.supplierLabel,
                    summaryAr = entity.summaryAr,
                    branchId = entity.branchId,
                    statusLabelAr = if (entity.isReceived) "تم الاستلام" else "قيد المراجعة",
                    isReceived = entity.isReceived,
                    amountSdg = entity.amountSdg,
                    timeLabelAr = formatTimestampAr(entity.createdAtEpochMs),
                    syncStatus = runCatching { SyncStatus.valueOf(entity.syncStatusName) }.getOrDefault(SyncStatus.LOCAL_ONLY),
                    isSamplePreview = entity.isTestData
                )
            }
        }
    }

    override fun observeExpenses(selectedBranchId: String?): Flow<List<ExpensePreviewItem>> {
        val source = if (selectedBranchId == null) dao.observeAllExpenses() else dao.observeBranchExpenses(selectedBranchId)
        return source.map { list ->
            list.map { entity ->
                ExpensePreviewItem(
                    id = entity.id,
                    referenceCode = entity.referenceCode,
                    titleAr = entity.titleAr,
                    category = runCatching { ExpenseCategory.valueOf(entity.categoryName) }.getOrDefault(ExpenseCategory.MAINTENANCE),
                    branchId = entity.branchId,
                    amountSdg = entity.amountSdg,
                    timeLabelAr = formatTimestampAr(entity.createdAtEpochMs),
                    syncStatus = runCatching { SyncStatus.valueOf(entity.syncStatusName) }.getOrDefault(SyncStatus.LOCAL_ONLY),
                    isSamplePreview = entity.isTestData
                )
            }
        }
    }

    override fun getSyncArchitectureStatus(): SyncArchitectureStatus = SyncArchitectureStatus()

    override suspend fun addPreviewSale(
        customerLabel: String,
        summaryAr: String,
        branchId: String,
        paymentMethod: PaymentMethod,
        amountSdg: Long,
        linkedItemId: String?,
        linkedQuantity: Int
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val count = dao.getSalesCount() + 1
            val itemEntity = linkedItemId?.let { dao.getInventoryItemById(it) }
            val resolvedSummary = summaryAr.ifBlank {
                if (itemEntity != null && linkedQuantity > 0) {
                    "${itemEntity.nameAr} × $linkedQuantity"
                } else {
                    "فاتورة مبيعات (اختبارية)"
                }
            }
            dao.insertSale(
                SaleEntity(
                    id = "sale_${UUID.randomUUID()}",
                    referenceCode = "INV-${1040 + count}",
                    customerLabel = customerLabel.ifBlank { "عميل اختباري" },
                    summaryAr = resolvedSummary,
                    branchId = branchId,
                    paymentMethodName = paymentMethod.name,
                    amountSdg = amountSdg,
                    createdAtEpochMs = now,
                    syncStatusName = SyncStatus.LOCAL_ONLY.name,
                    isTestData = false
                )
            )
            // Update branch cash balance when collected (Cash or Bankak)
            if (paymentMethod != PaymentMethod.CREDIT) {
                dao.adjustBranchCash(branchId, amountSdg, now)
            }
            // Deduct stock if linked to an inventory item
            if (itemEntity != null && linkedQuantity > 0) {
                val newQty = (itemEntity.quantity - linkedQuantity).coerceAtLeast(0)
                val delta = -(itemEntity.quantity - newQty)
                dao.updateInventoryQuantity(itemEntity.id, newQty, now)
                dao.insertStockMovement(
                    StockMovementEntity(
                        id = "mov_${UUID.randomUUID()}",
                        itemId = itemEntity.id,
                        itemNameAr = itemEntity.nameAr,
                        branchId = itemEntity.branchId,
                        movementTypeName = StockMovementType.STOCK_OUT.name,
                        quantityChange = delta,
                        resultingQuantity = newQty,
                        noteAr = "صرف تلقائي لفاتورة بيع (${customerLabel.ifBlank { "عميل اختباري" }})",
                        createdAtEpochMs = now
                    )
                )
            }
        }
    }

    override suspend fun addPreviewPurchase(
        supplierLabel: String,
        summaryAr: String,
        branchId: String,
        amountSdg: Long,
        isReceived: Boolean,
        linkedItemId: String?,
        linkedQuantity: Int
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val count = dao.getPurchasesCount() + 1
            val itemEntity = linkedItemId?.let { dao.getInventoryItemById(it) }
            val resolvedSummary = summaryAr.ifBlank {
                if (itemEntity != null && linkedQuantity > 0) {
                    "توريد ${itemEntity.nameAr} × $linkedQuantity"
                } else {
                    "توريد معدات شمسية (اختباري)"
                }
            }
            dao.insertPurchase(
                PurchaseEntity(
                    id = "pur_${UUID.randomUUID()}",
                    referenceCode = "PUR-${210 + count}",
                    supplierLabel = supplierLabel.ifBlank { "مورد اختباري" },
                    summaryAr = resolvedSummary,
                    branchId = branchId,
                    isReceived = isReceived,
                    amountSdg = amountSdg,
                    createdAtEpochMs = now,
                    syncStatusName = SyncStatus.LOCAL_ONLY.name,
                    isTestData = false
                )
            )
            // Deduct cash outflow from branch cash balance
            dao.adjustBranchCash(branchId, -amountSdg, now)

            if (isReceived && itemEntity != null && linkedQuantity > 0) {
                val newQty = itemEntity.quantity + linkedQuantity
                dao.updateInventoryQuantity(itemEntity.id, newQty, now)
                dao.insertStockMovement(
                    StockMovementEntity(
                        id = "mov_${UUID.randomUUID()}",
                        itemId = itemEntity.id,
                        itemNameAr = itemEntity.nameAr,
                        branchId = itemEntity.branchId,
                        movementTypeName = StockMovementType.STOCK_IN.name,
                        quantityChange = linkedQuantity,
                        resultingQuantity = newQty,
                        noteAr = "توريد مستلم من فاتورة شراء (${supplierLabel.ifBlank { "مورد" }})",
                        createdAtEpochMs = now
                    )
                )
            }
        }
    }

    override suspend fun addPreviewExpense(
        titleAr: String,
        category: ExpenseCategory,
        branchId: String,
        amountSdg: Long
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val count = dao.getExpensesCount() + 1
            dao.insertExpense(
                ExpenseEntity(
                    id = "exp_${UUID.randomUUID()}",
                    referenceCode = "EXP-${300 + count}",
                    titleAr = titleAr.ifBlank { "مصروف تشغيلي (اختباري)" },
                    categoryName = category.name,
                    branchId = branchId,
                    amountSdg = amountSdg,
                    createdAtEpochMs = now,
                    syncStatusName = SyncStatus.LOCAL_ONLY.name,
                    isTestData = false
                )
            )
            dao.adjustBranchCash(branchId, -amountSdg, now)
        }
    }

    override suspend fun addPreviewInventoryItem(
        nameAr: String,
        specLabel: String,
        category: SolarCategory,
        branchId: String,
        quantity: Int,
        unitPriceSdg: Long
    ) {
        val now = System.currentTimeMillis()
        val resolvedCategory = if (category == SolarCategory.ALL) SolarCategory.ACCESSORIES else category
        val itemId = "inv_${UUID.randomUUID()}"
        val skuSuffix = (100..999).random()
        val resolvedName = nameAr.ifBlank { "صنف طاقة شمسية" }
        database.withTransaction {
            dao.insertInventoryItem(
                InventoryItemEntity(
                    id = itemId,
                    sku = "YW-$skuSuffix",
                    nameAr = resolvedName,
                    specLabel = specLabel.ifBlank { "مواصفات قياسية" },
                    categoryName = resolvedCategory.name,
                    branchId = branchId,
                    quantity = quantity,
                    minStockAlert = 5,
                    unitPriceSdg = unitPriceSdg,
                    syncStatusName = SyncStatus.LOCAL_ONLY.name,
                    isTestData = false,
                    updatedAtEpochMs = now
                )
            )
            dao.insertStockMovement(
                StockMovementEntity(
                    id = "mov_${UUID.randomUUID()}",
                    itemId = itemId,
                    itemNameAr = resolvedName,
                    branchId = branchId,
                    movementTypeName = StockMovementType.STOCK_IN.name,
                    quantityChange = quantity,
                    resultingQuantity = quantity,
                    noteAr = "رصيد افتتاحي عند إضافة الصنف",
                    createdAtEpochMs = now
                )
            )
        }
    }

    override suspend fun updateInventoryItem(
        itemId: String,
        sku: String,
        nameAr: String,
        specLabel: String,
        category: SolarCategory,
        branchId: String,
        minStockAlert: Int,
        unitPriceSdg: Long
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val existing = dao.getInventoryItemById(itemId) ?: return@withTransaction
            val resolvedCategory = if (category == SolarCategory.ALL) existing.categoryName else category.name
            dao.updateInventoryItem(
                existing.copy(
                    sku = sku.ifBlank { existing.sku },
                    nameAr = nameAr.ifBlank { existing.nameAr },
                    specLabel = specLabel.ifBlank { existing.specLabel },
                    categoryName = resolvedCategory,
                    branchId = branchId,
                    minStockAlert = minStockAlert.coerceAtLeast(0),
                    unitPriceSdg = unitPriceSdg.coerceAtLeast(100L),
                    syncStatusName = SyncStatus.LOCAL_ONLY.name,
                    isTestData = false,
                    updatedAtEpochMs = now
                )
            )
        }
    }

    override suspend fun recordStockMovement(
        itemId: String,
        movementType: StockMovementType,
        quantityValue: Int,
        noteAr: String
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val existing = dao.getInventoryItemById(itemId) ?: return@withTransaction
            val safeValue = quantityValue.coerceAtLeast(0)
            val newQty = when (movementType) {
                StockMovementType.STOCK_IN -> existing.quantity + safeValue
                StockMovementType.STOCK_OUT -> (existing.quantity - safeValue).coerceAtLeast(0)
                StockMovementType.ADJUSTMENT -> safeValue
            }
            val delta = newQty - existing.quantity
            dao.updateInventoryQuantity(itemId, newQty, now)
            dao.insertStockMovement(
                StockMovementEntity(
                    id = "mov_${UUID.randomUUID()}",
                    itemId = existing.id,
                    itemNameAr = existing.nameAr,
                    branchId = existing.branchId,
                    movementTypeName = movementType.name,
                    quantityChange = delta,
                    resultingQuantity = newQty,
                    noteAr = noteAr.ifBlank { movementType.labelAr },
                    createdAtEpochMs = now
                )
            )
        }
    }

    override suspend fun addPreviewBranch(
        nameAr: String,
        cityAr: String,
        managerLabel: String,
        phoneLabel: String
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val count = dao.getBranchCount() + 1
            dao.insertBranch(
                BranchEntity(
                    id = "br_${UUID.randomUUID()}",
                    nameAr = nameAr.ifBlank { "فرع جديد" },
                    cityAr = cityAr.ifBlank { "السودان" },
                    code = "BR-0$count",
                    managerLabel = managerLabel.ifBlank { "مدير الفرع" },
                    phoneLabel = phoneLabel.ifBlank { "+249 9X XXX XXXX" },
                    cashBalanceSdg = 0L,
                    isHeadquarters = false,
                    syncStatusName = SyncStatus.LOCAL_ONLY.name,
                    isTestData = false,
                    updatedAtEpochMs = now
                )
            )
        }
    }

    private fun formatTimestampAr(epochMs: Long): String {
        val cal = Calendar.getInstance()
        val startOfToday = cal.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val timeFmt = SimpleDateFormat("hh:mm a", Locale.US)
        val dateFmt = SimpleDateFormat("dd/MM hh:mm a", Locale.US)
        return if (epochMs >= startOfToday) {
            "اليوم ${timeFmt.format(Date(epochMs))}"
        } else {
            dateFmt.format(Date(epochMs))
        }
    }

    companion object {
        private fun seedBranches(now: Long): List<BranchEntity> = listOf(
            BranchEntity(
                id = "br_khartoum",
                nameAr = "الفرع الرئيسي - الخرطوم",
                cityAr = "الخرطوم",
                code = "KRT-01",
                managerLabel = "مسؤول فرع الخرطوم (بيانات اختبار)",
                phoneLabel = "+249 912305025",
                cashBalanceSdg = 12_450_000L,
                isHeadquarters = true,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now
            ),
            BranchEntity(
                id = "br_omdurman",
                nameAr = "فرع أم درمان",
                cityAr = "أم درمان",
                code = "OMD-02",
                managerLabel = "مسؤول فرع أم درمان (بيانات اختبار)",
                phoneLabel = "+249 912321028",
                cashBalanceSdg = 6_800_000L,
                isHeadquarters = false,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now
            ),
            BranchEntity(
                id = "br_portsudan",
                nameAr = "فرع بورتسودان",
                cityAr = "بورتسودان",
                code = "PZU-03",
                managerLabel = "مسؤول فرع بورتسودان (بيانات اختبار)",
                phoneLabel = "+249 91 000 0003",
                cashBalanceSdg = 9_150_000L,
                isHeadquarters = false,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now
            ),
            BranchEntity(
                id = "br_madani",
                nameAr = "فرع ود مدني",
                cityAr = "ود مدني",
                code = "MDN-04",
                managerLabel = "مسؤول فرع ود مدني (بيانات اختبار)",
                phoneLabel = "+249 91 000 0004",
                cashBalanceSdg = 4_300_000L,
                isHeadquarters = false,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now
            )
        )

        private fun seedInventory(now: Long): List<InventoryItemEntity> = listOf(
            InventoryItemEntity(
                id = "inv_12kw",
                sku = "YW-INV-12K",
                nameAr = "محول طاقة شمسية هجين 12 كيلو واط (YA WAHAB)",
                specLabel = "Super Power 12KW • العمل بدون بطارية • توازي",
                categoryName = SolarCategory.INVERTERS.name,
                branchId = "br_khartoum",
                quantity = 8,
                minStockAlert = 3,
                unitPriceSdg = 3_850_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now
            ),
            InventoryItemEntity(
                id = "inv_1",
                sku = "YW-PNL-550",
                nameAr = "لوح شمسي أحادي البلورة 550 واط",
                specLabel = "Monocrystalline 550W • كفاءة 21.3%",
                categoryName = SolarCategory.PANELS.name,
                branchId = "br_khartoum",
                quantity = 64,
                minStockAlert = 15,
                unitPriceSdg = 340_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now - 1000
            ),
            InventoryItemEntity(
                id = "inv_2",
                sku = "YW-INV-5K",
                nameAr = "محول طاقة هجين 5 كيلو واط (MPPT)",
                specLabel = "48V Hybrid Inverter • موجة نقية",
                categoryName = SolarCategory.INVERTERS.name,
                branchId = "br_khartoum",
                quantity = 12,
                minStockAlert = 5,
                unitPriceSdg = 1_450_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now - 2000
            ),
            InventoryItemEntity(
                id = "inv_3",
                sku = "YW-BAT-200",
                nameAr = "بطارية أنبوبية 200 أمبير / 12 فولت",
                specLabel = "Deep Cycle Tubular 200Ah",
                categoryName = SolarCategory.BATTERIES.name,
                branchId = "br_omdurman",
                quantity = 18,
                minStockAlert = 10,
                unitPriceSdg = 620_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now - 3000
            ),
            InventoryItemEntity(
                id = "inv_4",
                sku = "YW-BAT-LFP5",
                nameAr = "بطارية ليثيوم 5.12 كيلوواط/ساعة",
                specLabel = "LiFePO4 48V 100Ah • عمر طويل",
                categoryName = SolarCategory.BATTERIES.name,
                branchId = "br_portsudan",
                quantity = 7,
                minStockAlert = 8,
                unitPriceSdg = 2_850_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now - 4000
            ),
            InventoryItemEntity(
                id = "inv_5",
                sku = "YW-CHG-60A",
                nameAr = "منظم شحن شمسي MPPT 60 أمبير",
                specLabel = "12V/24V/48V Auto • شاشة رقمية",
                categoryName = SolarCategory.CONTROLLERS.name,
                branchId = "br_madani",
                quantity = 4,
                minStockAlert = 6,
                unitPriceSdg = 295_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now - 5000
            ),
            InventoryItemEntity(
                id = "inv_6",
                sku = "YW-CBL-6MM",
                nameAr = "كيبل طاقة شمسية 6 ملم (لفة 100 متر)",
                specLabel = "DC Solar Cable UV Resistant",
                categoryName = SolarCategory.ACCESSORIES.name,
                branchId = "br_portsudan",
                quantity = 28,
                minStockAlert = 10,
                unitPriceSdg = 185_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now - 6000
            ),
            InventoryItemEntity(
                id = "inv_7",
                sku = "YW-PNL-450",
                nameAr = "لوح شمسي 450 واط نصف خلية",
                specLabel = "Half-Cell Mono 450W",
                categoryName = SolarCategory.PANELS.name,
                branchId = "br_omdurman",
                quantity = 38,
                minStockAlert = 12,
                unitPriceSdg = 285_000L,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true,
                updatedAtEpochMs = now - 7000
            )
        )

        private fun seedSales(now: Long): List<SaleEntity> = listOf(
            SaleEntity(
                id = "sal_1",
                referenceCode = "TEST-1041",
                customerLabel = "عميل اختباري (منظومة منزلية)",
                summaryAr = "4 ألواح 550W + محول 5kVA + بطاريتان",
                branchId = "br_khartoum",
                paymentMethodName = PaymentMethod.BANKAK.name,
                amountSdg = 4_050_000L,
                createdAtEpochMs = now,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true
            ),
            SaleEntity(
                id = "sal_2",
                referenceCode = "TEST-1042",
                customerLabel = "عميل اختباري (مشروع زراعي)",
                summaryAr = "8 ألواح 450W + ملحقات تركيب",
                branchId = "br_omdurman",
                paymentMethodName = PaymentMethod.CASH.name,
                amountSdg = 2_465_000L,
                createdAtEpochMs = now - 3600_000,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true
            ),
            SaleEntity(
                id = "sal_3",
                referenceCode = "TEST-1043",
                customerLabel = "عميل اختباري (متجر تجاري)",
                summaryAr = "بطارية ليثيوم 5kWh + منظم شحن",
                branchId = "br_portsudan",
                paymentMethodName = PaymentMethod.CREDIT.name,
                amountSdg = 3_145_000L,
                createdAtEpochMs = now - 7200_000,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true
            )
        )

        private fun seedPurchases(now: Long): List<PurchaseEntity> = listOf(
            PurchaseEntity(
                id = "pur_1",
                referenceCode = "TEST-PUR-211",
                supplierLabel = "مورد اختباري (ميناء بورتسودان)",
                summaryAr = "دفعة ألواح 550W (20 لوح) — بيانات اختبار",
                branchId = "br_portsudan",
                isReceived = true,
                amountSdg = 5_400_000L,
                createdAtEpochMs = now,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true
            ),
            PurchaseEntity(
                id = "pur_2",
                referenceCode = "TEST-PUR-212",
                supplierLabel = "مورد اختباري (مستودع مركزي)",
                summaryAr = "محولات هجينة 5kVA (4 وحدات) — بيانات اختبار",
                branchId = "br_khartoum",
                isReceived = false,
                amountSdg = 4_600_000L,
                createdAtEpochMs = now - 3600_000,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true
            )
        )

        private fun seedExpenses(now: Long): List<ExpenseEntity> = listOf(
            ExpenseEntity(
                id = "exp_1",
                referenceCode = "TEST-EXP-301",
                titleAr = "ترحيل ونقل شحنة ألواح (بيانات اختبار)",
                categoryName = ExpenseCategory.TRANSPORT.name,
                branchId = "br_portsudan",
                amountSdg = 420_000L,
                createdAtEpochMs = now,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true
            ),
            ExpenseEntity(
                id = "exp_2",
                referenceCode = "TEST-EXP-302",
                titleAr = "وقود مولد وصيانة معرض (بيانات اختبار)",
                categoryName = ExpenseCategory.UTILITIES.name,
                branchId = "br_khartoum",
                amountSdg = 185_000L,
                createdAtEpochMs = now - 3600_000,
                syncStatusName = SyncStatus.SAMPLE_PREVIEW.name,
                isTestData = true
            )
        )
    }
}
