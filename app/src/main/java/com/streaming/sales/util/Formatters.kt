package com.streaming.sales.util

import java.text.NumberFormat
import java.util.Locale

object Formatters {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "CO"))

    fun formatCurrency(amount: Double): String = currencyFormat.format(amount)

    fun formatNumber(value: Int): String = NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)
}
