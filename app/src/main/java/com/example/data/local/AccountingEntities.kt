package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = LocalSchemaContract.TABLE_BRANCHES)
data class BranchEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val cityAr: String,
    val code: String,
    val managerLabel: String,
    val phoneLabel: String,
    val cashBalanceSdg: Long,
    val isHeadquarters: Boolean,
    val syncStatusName: String,
    val isTestData: Boolean,
    val updatedAtEpochMs: Long
)

@Entity(tableName = LocalSchemaContract.TABLE_INVENTORY)
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val nameAr: String,
    val specLabel: String,
    val categoryName: String,
    val branchId: String,
    val quantity: Int,
    val minStockAlert: Int,
    val unitPriceSdg: Long,
    val syncStatusName: String,
    val isTestData: Boolean,
    val updatedAtEpochMs: Long
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val itemNameAr: String,
    val branchId: String,
    val movementTypeName: String,
    val quantityChange: Int,
    val resultingQuantity: Int,
    val noteAr: String,
    val createdAtEpochMs: Long
)

@Entity(tableName = LocalSchemaContract.TABLE_SALES)
data class SaleEntity(
    @PrimaryKey val id: String,
    val referenceCode: String,
    val customerLabel: String,
    val summaryAr: String,
    val branchId: String,
    val paymentMethodName: String,
    val amountSdg: Long,
    val createdAtEpochMs: Long,
    val syncStatusName: String,
    val isTestData: Boolean
)

@Entity(tableName = LocalSchemaContract.TABLE_PURCHASES)
data class PurchaseEntity(
    @PrimaryKey val id: String,
    val referenceCode: String,
    val supplierLabel: String,
    val summaryAr: String,
    val branchId: String,
    val isReceived: Boolean,
    val amountSdg: Long,
    val createdAtEpochMs: Long,
    val syncStatusName: String,
    val isTestData: Boolean
)

@Entity(tableName = LocalSchemaContract.TABLE_EXPENSES)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val referenceCode: String,
    val titleAr: String,
    val categoryName: String,
    val branchId: String,
    val amountSdg: Long,
    val createdAtEpochMs: Long,
    val syncStatusName: String,
    val isTestData: Boolean
)
