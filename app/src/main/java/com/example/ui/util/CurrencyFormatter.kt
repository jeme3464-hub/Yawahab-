package com.example.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {
    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
    }
    private val formatter = DecimalFormat("#,##0", symbols)

    fun formatSdg(amount: Long, showCode: Boolean = false): String {
        val formatted = formatter.format(amount)
        return if (showCode) "$formatted ج.س (SDG)" else "$formatted ج.س"
    }

    fun formatNumber(value: Int): String = formatter.format(value)
}
