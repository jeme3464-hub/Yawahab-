package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BranchEntity::class,
        InventoryItemEntity::class,
        StockMovementEntity::class,
        SaleEntity::class,
        PurchaseEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class YaWahabDatabase : RoomDatabase() {
    abstract fun accountingDao(): AccountingDao

    companion object {
        @Volatile
        private var INSTANCE: YaWahabDatabase? = null

        fun getInstance(context: Context): YaWahabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YaWahabDatabase::class.java,
                    LocalSchemaContract.DATABASE_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
