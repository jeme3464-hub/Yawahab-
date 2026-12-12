package com.example.data.repository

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
import kotlinx.coroutines.flow.Flow

interface AccountingRepository {
    suspend fun ensureInitialized()

    fun observeBranches(): Flow<List<Branch>>
    fun observeDashboardKpis(selectedBranchId: String?): Flow<DashboardKpis>
    fun observeInventory(selectedBranchId: String?): Flow<List<InventoryItem>>
    fun observeStockMovements(selectedBranchId: String?): Flow<List<StockMovementRecord>>
    fun observeSales(selectedBranchId: String?): Flow<List<SalePreviewItem>>
    fun observePurchases(selectedBranchId: String?): Flow<List<PurchasePreviewItem>>
    fun observeExpenses(selectedBranchId: String?): Flow<List<ExpensePreviewItem>>
    fun getSyncArchitectureStatus(): SyncArchitectureStatus

    suspend fun addPreviewSale(
        customerLabel: String,
        summaryAr: String,
        branchId: String,
        paymentMethod: PaymentMethod,
        amountSdg: Long,
        linkedItemId: String? = null,
        linkedQuantity: Int = 0
    )

    suspend fun addPreviewPurchase(
        supplierLabel: String,
        summaryAr: String,
        branchId: String,
        amountSdg: Long,
        isReceived: Boolean,
        linkedItemId: String? = null,
        linkedQuantity: Int = 0
    )

    suspend fun addPreviewExpense(
        titleAr: String,
        category: ExpenseCategory,
        branchId: String,
        amountSdg: Long
    )

    suspend fun addPreviewInventoryItem(
        nameAr: String,
        specLabel: String,
        category: SolarCategory,
        branchId: String,
        quantity: Int,
        unitPriceSdg: Long
    )

    suspend fun updateInventoryItem(
        itemId: String,
        sku: String,
        nameAr: String,
        specLabel: String,
        category: SolarCategory,
        branchId: String,
        minStockAlert: Int,
        unitPriceSdg: Long
    )

    suspend fun recordStockMovement(
        itemId: String,
        movementType: StockMovementType,
        quantityValue: Int,
        noteAr: String
    )

    suspend fun addPreviewBranch(
        nameAr: String,
        cityAr: String,
        managerLabel: String,
        phoneLabel: String
    )
}
