package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountingDao {

    // Branches
    @Query("SELECT * FROM branches ORDER BY isHeadquarters DESC, nameAr ASC")
    fun observeBranches(): Flow<List<BranchEntity>>

    @Query("SELECT COUNT(*) FROM branches")
    suspend fun getBranchCount(): Int

    @Query("SELECT * FROM branches WHERE id = :branchId LIMIT 1")
    suspend fun getBranchById(branchId: String): BranchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranches(branches: List<BranchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranch(branch: BranchEntity)

    @Query("UPDATE branches SET cashBalanceSdg = cashBalanceSdg + :deltaSdg, updatedAtEpochMs = :now WHERE id = :branchId")
    suspend fun adjustBranchCash(branchId: String, deltaSdg: Long, now: Long)

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY updatedAtEpochMs DESC")
    fun observeAllInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE branchId = :branchId ORDER BY updatedAtEpochMs DESC")
    fun observeBranchInventory(branchId: String): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE id = :itemId LIMIT 1")
    suspend fun getInventoryItemById(itemId: String): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItems(items: List<InventoryItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity)

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Query("UPDATE inventory_items SET quantity = :newQuantity, updatedAtEpochMs = :now WHERE id = :itemId")
    suspend fun updateInventoryQuantity(itemId: String, newQuantity: Int, now: Long)

    // Stock Movements
    @Query("SELECT * FROM stock_movements ORDER BY createdAtEpochMs DESC")
    fun observeAllStockMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements WHERE branchId = :branchId ORDER BY createdAtEpochMs DESC")
    fun observeBranchStockMovements(branchId: String): Flow<List<StockMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovement(movement: StockMovementEntity)

    // Sales
    @Query("SELECT * FROM sales_ledger ORDER BY createdAtEpochMs DESC")
    fun observeAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales_ledger WHERE branchId = :branchId ORDER BY createdAtEpochMs DESC")
    fun observeBranchSales(branchId: String): Flow<List<SaleEntity>>

    @Query("SELECT COUNT(*) FROM sales_ledger")
    suspend fun getSalesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSales(sales: List<SaleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity)

    // Purchases
    @Query("SELECT * FROM purchases_ledger ORDER BY createdAtEpochMs DESC")
    fun observeAllPurchases(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases_ledger WHERE branchId = :branchId ORDER BY createdAtEpochMs DESC")
    fun observeBranchPurchases(branchId: String): Flow<List<PurchaseEntity>>

    @Query("SELECT COUNT(*) FROM purchases_ledger")
    suspend fun getPurchasesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchases(purchases: List<PurchaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: PurchaseEntity)

    // Expenses
    @Query("SELECT * FROM expenses_ledger ORDER BY createdAtEpochMs DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses_ledger WHERE branchId = :branchId ORDER BY createdAtEpochMs DESC")
    fun observeBranchExpenses(branchId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT COUNT(*) FROM expenses_ledger")
    suspend fun getExpensesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)
}
