package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.repository.AccountingRepository
import com.example.data.repository.RoomAccountingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PreviewModalType {
    NONE,
    NEW_SALE,
    NEW_PURCHASE,
    NEW_EXPENSE,
    NEW_INVENTORY_ITEM,
    EDIT_INVENTORY_ITEM,
    STOCK_MOVEMENT,
    NEW_BRANCH,
    NAVIGATION_HUB
}

data class AccountingUiState(
    val branches: List<Branch> = emptyList(),
    val selectedBranchId: String? = null,
    val selectedBranchNameAr: String = "جميع الفروع (الموحد)",
    val dashboardKpis: DashboardKpis = DashboardKpis(0L, 0L, 0L, 0L, 0L),
    val inventoryItems: List<InventoryItem> = emptyList(),
    val allInventoryItems: List<InventoryItem> = emptyList(),
    val stockMovements: List<StockMovementRecord> = emptyList(),
    val salesItems: List<SalePreviewItem> = emptyList(),
    val purchasesItems: List<PurchasePreviewItem> = emptyList(),
    val expensesItems: List<ExpensePreviewItem> = emptyList(),
    val inventorySearchQuery: String = "",
    val selectedSolarCategory: SolarCategory = SolarCategory.ALL,
    val selectedPaymentFilter: PaymentMethod? = null,
    val selectedExpenseCategory: ExpenseCategory? = null,
    val activeModal: PreviewModalType = PreviewModalType.NONE,
    val activeInventoryItem: InventoryItem? = null,
    val syncStatus: SyncArchitectureStatus = SyncArchitectureStatus(),
    val previewNoticeMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class AccountingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AccountingRepository =
        RoomAccountingRepository(YaWahabDatabase.getInstance(application))

    private val selectedBranchIdFlow = MutableStateFlow<String?>(null)
    private val inventoryQueryFlow = MutableStateFlow("")
    private val solarCategoryFlow = MutableStateFlow(SolarCategory.ALL)
    private val paymentFilterFlow = MutableStateFlow<PaymentMethod?>(null)
    private val expenseCategoryFlow = MutableStateFlow<ExpenseCategory?>(null)
    private val activeModalFlow = MutableStateFlow(PreviewModalType.NONE)
    private val activeInventoryItemFlow = MutableStateFlow<InventoryItem?>(null)
    private val noticeMessageFlow = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    private val branchesFlow = repository.observeBranches()
    private val kpisFlow = selectedBranchIdFlow.flatMapLatest { repository.observeDashboardKpis(it) }
    private val inventoryFlow = selectedBranchIdFlow.flatMapLatest { repository.observeInventory(it) }
    private val stockMovementsFlow = selectedBranchIdFlow.flatMapLatest { repository.observeStockMovements(it) }
    private val salesFlow = selectedBranchIdFlow.flatMapLatest { repository.observeSales(it) }
    private val purchasesFlow = selectedBranchIdFlow.flatMapLatest { repository.observePurchases(it) }
    private val expensesFlow = selectedBranchIdFlow.flatMapLatest { repository.observeExpenses(it) }

    private val dataBundleFlow = combine(
        branchesFlow,
        selectedBranchIdFlow,
        kpisFlow,
        inventoryFlow,
        salesFlow
    ) { branches, branchId, kpis, inventory, sales ->
        DataBundlePart1(branches, branchId, kpis, inventory, sales)
    }

    private val filterBundleFlow = combine(
        purchasesFlow,
        expensesFlow,
        stockMovementsFlow,
        inventoryQueryFlow,
        solarCategoryFlow
    ) { purchases, expenses, movements, query, category ->
        DataBundlePart2(purchases, expenses, movements, query, category)
    }

    private val uiInteractionFlow = combine(
        paymentFilterFlow,
        expenseCategoryFlow,
        activeModalFlow,
        activeInventoryItemFlow,
        noticeMessageFlow
    ) { paymentFilter, expenseCategory, modal, activeItem, notice ->
        UiInteractionPart(paymentFilter, expenseCategory, modal, activeItem, notice)
    }

    val uiState: StateFlow<AccountingUiState> = combine(
        dataBundleFlow,
        filterBundleFlow,
        uiInteractionFlow
    ) { part1, part2, ui ->
        val branchName = part1.selectedBranchId?.let { id ->
            part1.branches.firstOrNull { it.id == id }?.nameAr
        } ?: "جميع الفروع (الموحد)"

        val filteredInventory = part1.inventory.filter { item ->
            val matchesCategory = part2.solarCategory == SolarCategory.ALL || item.category == part2.solarCategory
            val q = part2.query.trim()
            val matchesQuery = q.isEmpty() ||
                item.nameAr.contains(q, ignoreCase = true) ||
                item.sku.contains(q, ignoreCase = true) ||
                item.specLabel.contains(q, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        val filteredSales = part1.sales.filter { sale ->
            ui.paymentFilter == null || sale.paymentMethod == ui.paymentFilter
        }

        val filteredExpenses = part2.expenses.filter { exp ->
            ui.expenseCategory == null || exp.category == ui.expenseCategory
        }

        AccountingUiState(
            branches = part1.branches,
            selectedBranchId = part1.selectedBranchId,
            selectedBranchNameAr = branchName,
            dashboardKpis = part1.kpis,
            inventoryItems = filteredInventory,
            allInventoryItems = part1.inventory,
            stockMovements = part2.movements,
            salesItems = filteredSales,
            purchasesItems = part2.purchases,
            expensesItems = filteredExpenses,
            inventorySearchQuery = part2.query,
            selectedSolarCategory = part2.solarCategory,
            selectedPaymentFilter = ui.paymentFilter,
            selectedExpenseCategory = ui.expenseCategory,
            activeModal = ui.modal,
            activeInventoryItem = ui.activeItem,
            syncStatus = repository.getSyncArchitectureStatus(),
            previewNoticeMessage = ui.notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountingUiState()
    )

    fun selectBranch(branchId: String?) {
        selectedBranchIdFlow.value = branchId
    }

    fun updateInventorySearch(query: String) {
        inventoryQueryFlow.value = query
    }

    fun selectSolarCategory(category: SolarCategory) {
        solarCategoryFlow.value = category
    }

    fun selectPaymentFilter(method: PaymentMethod?) {
        paymentFilterFlow.value = method
    }

    fun selectExpenseCategory(category: ExpenseCategory?) {
        expenseCategoryFlow.value = category
    }

    fun openModal(modal: PreviewModalType) {
        activeModalFlow.value = modal
    }

    fun openEditProduct(item: InventoryItem) {
        activeInventoryItemFlow.value = item
        activeModalFlow.value = PreviewModalType.EDIT_INVENTORY_ITEM
    }

    fun openStockMovement(item: InventoryItem) {
        activeInventoryItemFlow.value = item
        activeModalFlow.value = PreviewModalType.STOCK_MOVEMENT
    }

    fun closeModal() {
        activeModalFlow.value = PreviewModalType.NONE
        activeInventoryItemFlow.value = null
    }

    fun clearNotice() {
        noticeMessageFlow.value = null
    }

    fun submitPreviewSale(
        customerLabel: String,
        summaryAr: String,
        branchId: String,
        paymentMethod: PaymentMethod,
        amountSdg: Long,
        linkedItemId: String? = null,
        linkedQuantity: Int = 0
    ) {
        viewModelScope.launch {
            repository.addPreviewSale(
                customerLabel = customerLabel,
                summaryAr = summaryAr,
                branchId = branchId,
                paymentMethod = paymentMethod,
                amountSdg = amountSdg,
                linkedItemId = linkedItemId,
                linkedQuantity = linkedQuantity
            )
            activeModalFlow.value = PreviewModalType.NONE
            noticeMessageFlow.value = "تم حفظ فاتورة البيع محلياً وتحديث لوحة التحكم"
        }
    }

    fun submitPreviewPurchase(
        supplierLabel: String,
        summaryAr: String,
        branchId: String,
        amountSdg: Long,
        isReceived: Boolean,
        linkedItemId: String? = null,
        linkedQuantity: Int = 0
    ) {
        viewModelScope.launch {
            repository.addPreviewPurchase(
                supplierLabel = supplierLabel,
                summaryAr = summaryAr,
                branchId = branchId,
                amountSdg = amountSdg,
                isReceived = isReceived,
                linkedItemId = linkedItemId,
                linkedQuantity = linkedQuantity
            )
            activeModalFlow.value = PreviewModalType.NONE
            noticeMessageFlow.value = "تم حفظ فاتورة الشراء محلياً وتحديث لوحة التحكم"
        }
    }

    fun submitPreviewExpense(
        titleAr: String,
        category: ExpenseCategory,
        branchId: String,
        amountSdg: Long
    ) {
        viewModelScope.launch {
            repository.addPreviewExpense(titleAr, category, branchId, amountSdg)
            activeModalFlow.value = PreviewModalType.NONE
            noticeMessageFlow.value = "تم حفظ المصروف محلياً وتحديث الرصيد النقدي"
        }
    }

    fun submitPreviewInventoryItem(
        nameAr: String,
        specLabel: String,
        category: SolarCategory,
        branchId: String,
        quantity: Int,
        unitPriceSdg: Long
    ) {
        viewModelScope.launch {
            repository.addPreviewInventoryItem(nameAr, specLabel, category, branchId, quantity, unitPriceSdg)
            activeModalFlow.value = PreviewModalType.NONE
            noticeMessageFlow.value = "تم حفظ الصنف الجديد محلياً في المخزون"
        }
    }

    fun submitEditInventoryItem(
        itemId: String,
        sku: String,
        nameAr: String,
        specLabel: String,
        category: SolarCategory,
        branchId: String,
        minStockAlert: Int,
        unitPriceSdg: Long
    ) {
        viewModelScope.launch {
            repository.updateInventoryItem(
                itemId = itemId,
                sku = sku,
                nameAr = nameAr,
                specLabel = specLabel,
                category = category,
                branchId = branchId,
                minStockAlert = minStockAlert,
                unitPriceSdg = unitPriceSdg
            )
            activeModalFlow.value = PreviewModalType.NONE
            activeInventoryItemFlow.value = null
            noticeMessageFlow.value = "تم تحديث بيانات الصنف وحفظها محلياً"
        }
    }

    fun submitStockMovement(
        itemId: String,
        movementType: StockMovementType,
        quantityValue: Int,
        noteAr: String
    ) {
        viewModelScope.launch {
            repository.recordStockMovement(itemId, movementType, quantityValue, noteAr)
            activeModalFlow.value = PreviewModalType.NONE
            activeInventoryItemFlow.value = null
            noticeMessageFlow.value = "تم تسجيل حركة المخزون وتحديث الكمية والتقييم"
        }
    }

    fun submitPreviewBranch(
        nameAr: String,
        cityAr: String,
        managerLabel: String,
        phoneLabel: String
    ) {
        viewModelScope.launch {
            repository.addPreviewBranch(nameAr, cityAr, managerLabel, phoneLabel)
            activeModalFlow.value = PreviewModalType.NONE
            noticeMessageFlow.value = "تمت إضافة الفرع وحفظه محلياً"
        }
    }

    private data class DataBundlePart1(
        val branches: List<Branch>,
        val selectedBranchId: String?,
        val kpis: DashboardKpis,
        val inventory: List<InventoryItem>,
        val sales: List<SalePreviewItem>
    )

    private data class DataBundlePart2(
        val purchases: List<PurchasePreviewItem>,
        val expenses: List<ExpensePreviewItem>,
        val movements: List<StockMovementRecord>,
        val query: String,
        val solarCategory: SolarCategory
    )

    private data class UiInteractionPart(
        val paymentFilter: PaymentMethod?,
        val expenseCategory: ExpenseCategory?,
        val modal: PreviewModalType,
        val activeItem: InventoryItem?,
        val notice: String?
    )
}
