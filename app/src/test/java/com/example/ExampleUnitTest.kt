package com.example

import com.example.data.model.InventoryItem
import com.example.data.model.SolarCategory
import com.example.ui.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun currencyFormatter_formatsSdgCorrectly() {
        assertEquals("1,450,000 ج.س", CurrencyFormatter.formatSdg(1_450_000L))
        assertEquals("340,000 ج.س (SDG)", CurrencyFormatter.formatSdg(340_000L, showCode = true))
    }

    @Test
    fun inventoryItem_computesTotalValueAndLowStock() {
        val item = InventoryItem(
            id = "test_1",
            sku = "YW-INV-12K",
            nameAr = "محول 12 كيلو واط",
            specLabel = "12KW Hybrid",
            category = SolarCategory.INVERTERS,
            branchId = "br_khartoum",
            quantity = 4,
            minStockAlert = 5,
            unitPriceSdg = 3_850_000L
        )
        assertEquals(15_400_000L, item.totalValueSdg)
        assertTrue(item.isLowStock)

        val stockedItem = item.copy(quantity = 10)
        assertFalse(stockedItem.isLowStock)
    }
}
