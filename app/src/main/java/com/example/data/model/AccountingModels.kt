package com.example.data.model

enum class SyncStatus(val labelAr: String) {
    SAMPLE_PREVIEW("بيانات اختبارية"),
    LOCAL_ONLY("محفوظ محلياً على الجهاز"),
    SYNC_QUEUED("في انتظار الاتصال بالمزامنة"),
    SYNCED_CLOUD("متزامن سحابياً")
}

enum class SolarCategory(val labelAr: String) {
    ALL("الكل"),
    PANELS("ألواح شمسية"),
    INVERTERS("محولات طاقة"),
    BATTERIES("بطاريات"),
    CONTROLLERS("منظمات شحن"),
    ACCESSORIES("ملحقات وكوابل")
}

enum class PaymentMethod(val labelAr: String) {
    CASH("نقداً"),
    BANKAK("تحويل بنكي (بنكك)"),
    CREDIT("آجل")
}

enum class ExpenseCategory(val labelAr: String) {
    TRANSPORT("نقل وشحن"),
    RENT("إيجار مستودع/معرض"),
    SALARIES("رواتب وأجور"),
    UTILITIES("كهرباء ومولدات"),
    MAINTENANCE("صيانة وتركيب")
}

enum class StockMovementType(val labelAr: String) {
    STOCK_IN("توريد للمخزون (+)"),
    STOCK_OUT("صرف / بيع (-)"),
    ADJUSTMENT("تسوية جردية")
}

data class Branch(
    val id: String,
    val nameAr: String,
    val cityAr: String,
    val code: String,
    val managerLabel: String,
    val phoneLabel: String,
    val sampleCashBalanceSdg: Long,
    val sampleInventoryValueSdg: Long,
    val isHeadquarters: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isSampleData: Boolean = true
)

data class InventoryItem(
    val id: String,
    val sku: String,
    val nameAr: String,
    val specLabel: String,
    val category: SolarCategory,
    val branchId: String,
    val quantity: Int,
    val minStockAlert: Int,
    val unitPriceSdg: Long,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isSampleData: Boolean = true
) {
    val totalValueSdg: Long get() = quantity.toLong() * unitPriceSdg
    val isLowStock: Boolean get() = quantity <= minStockAlert
}

data class StockMovementRecord(
    val id: String,
    val itemId: String,
    val itemNameAr: String,
    val branchId: String,
    val movementType: StockMovementType,
    val quantityChange: Int,
    val resultingQuantity: Int,
    val noteAr: String,
    val timeLabelAr: String
)

data class SalePreviewItem(
    val id: String,
    val referenceCode: String,
    val customerLabel: String,
    val summaryAr: String,
    val branchId: String,
    val paymentMethod: PaymentMethod,
    val amountSdg: Long,
    val timeLabelAr: String,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isSamplePreview: Boolean = true
)

data class PurchasePreviewItem(
    val id: String,
    val referenceCode: String,
    val supplierLabel: String,
    val summaryAr: String,
    val branchId: String,
    val statusLabelAr: String,
    val isReceived: Boolean,
    val amountSdg: Long,
    val timeLabelAr: String,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isSamplePreview: Boolean = true
)

data class ExpensePreviewItem(
    val id: String,
    val referenceCode: String,
    val titleAr: String,
    val category: ExpenseCategory,
    val branchId: String,
    val amountSdg: Long,
    val timeLabelAr: String,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isSamplePreview: Boolean = true
)

data class DashboardKpis(
    val todaySalesSdg: Long,
    val todayPurchasesSdg: Long,
    val todayExpensesSdg: Long,
    val cashBalanceSdg: Long,
    val inventoryValueSdg: Long,
    val isSampleData: Boolean = true
)

data class SyncArchitectureStatus(
    val offlineEngineLabel: String = "تخزين محلي نشط على الهاتف (Room SQLite)",
    val cloudTargetLabel: String = "مهيأ للربط المستقبلي مع Firebase Cloud Firestore",
    val stageLabel: String = "نسخة اختبارية (TEST VERSION) — حفظ محلي دائم",
    val isOnlineSyncActive: Boolean = false
)
