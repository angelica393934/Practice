package com.bsb.newmobile.transfer.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {

    fun formatNumber(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
            decimalSeparator = '.'
        }
        val formatter = DecimalFormat("#,###", symbols)
        return formatter.format(amount)
    }

    fun formatRupiah(amount: Long): String {
        return "Rp ${formatNumber(amount)}"
    }
}
