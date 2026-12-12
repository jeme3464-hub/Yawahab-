package com.example.data.local

import com.example.data.model.Branch
import com.example.data.model.ExpensePreviewItem
import com.example.data.model.InventoryItem
import com.example.data.model.PurchasePreviewItem
import com.example.data.model.SalePreviewItem
import com.example.data.model.SyncStatus
import kotlinx.coroutines.flow.Flow

/**
 * Contract prepared for Stage 2 offline-first Room SQLite persistence.
 * Designed for low-connectivity Sudanese field environments:
 * every record carries a branchId, updatedAtEpochMs, and SyncStatus.
 */
interface OfflineAccountingStore {
    fun observeBranches(): Flow<List<Branch>>
    fun observeInventory(branchId: String?): Flow<List<InventoryItem>>
    fun observeSales(branchId: String?): Flow<List<SalePreviewItem>>
    fun observePurchases(branchId: String?): Flow<List<PurchasePreviewItem>>
    fun observeExpenses(branchId: String?): Flow<List<ExpensePreviewItem>>

    suspend fun getPendingSyncCount(): Int
}

data class PendingSyncOperation(
    val operationId: String,
    val collectionPath: String,
    val documentId: String,
    val branchId: String,
    val updatedAtEpochMs: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNC_QUEUED
)

object LocalSchemaContract {
    const val DATABASE_NAME = "ya_wahab_accounting_offline.db"
    const val TABLE_BRANCHES = "branches"
    const val TABLE_INVENTORY = "inventory_items"
    const val TABLE_SALES = "sales_ledger"
    const val TABLE_PURCHASES = "purchases_ledger"
    const val TABLE_EXPENSES = "expenses_ledger"
    const val TABLE_SYNC_QUEUE = "pending_sync_queue"
}
