package com.bsb.newmobile.core.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.bsb.newmobile.core.extensions.emptyString
import com.bsb.newmobile.core.model.LanguageEnum
import timber.log.Timber
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.text.ParseException
import java.util.Currency
import java.util.Locale
import kotlin.math.roundToInt

val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")
val localeEnglish: Locale = Locale.forLanguageTag("en-US")
const val CURRENCY_INDONESIA = "IDR"

fun Double.toStringCurrency(locale: Locale = localeIndonesia): String {
    val symbol = Currency.getInstance(locale).symbol
    val numberFormatter = NumberFormat.getNumberInstance(locale)
    val currencyNumber = numberFormatter.format(this)
    return "$symbol$currencyNumber"
}

fun LanguageEnum.getLocaleLanguage(): Locale = if (this == LanguageEnum.ENGLISH) {
    localeEnglish
} else {
    localeIndonesia
}

fun Double.toStringNumber(
    locale: Locale = localeIndonesia,
    minFractionDigit: Int = 0,
    maxFractionDigit: Int = 3,
): String {
    val formatter = NumberFormat.getNumberInstance(locale)
    formatter.apply {
        minimumFractionDigits = minFractionDigit
        maximumFractionDigits = maxFractionDigit
    }
    return formatter.format(this)
}

fun BigDecimal.toCurrencyOrRupiah(
    symbol: String = CURRENCY_INDONESIA,
    locale: Locale = localeIndonesia,
    minFractionDigit: Int = 0,
    maxFractionDigit: Int = 3,
): String = this.toDouble().toCurrencyOrRupiah(symbol, locale, minFractionDigit, maxFractionDigit)

fun Double.toCurrencyOrRupiah(
    symbol: String = CURRENCY_INDONESIA,
    locale: Locale = localeIndonesia,
    minFractionDigit: Int = 0,
    maxFractionDigit: Int = 3,
): String = if (symbol == CURRENCY_INDONESIA) {
    "Rp${this.toStringNumber(locale, minFractionDigit, maxFractionDigit)}"
} else {
    "$symbol ${this.toStringNumber(locale, minFractionDigit, maxFractionDigit)}"
}

fun Double.roundToMultipleOf(multiple: Double): Double = (this / multiple).roundToInt() * multiple

fun String.toCurrencyOrRupiah(symbol: String = CURRENCY_INDONESIA): String = if (symbol == CURRENCY_INDONESIA) {
    "Rp$this"
} else {
    "$symbol $this"
}

/**
 * @param symbol IDR , USD, etc.
 * @return String money formatted ex: Rp12.345,67.
 */
fun BigDecimal.toMoneyFormat(symbol: String = CURRENCY_INDONESIA): String {
    val prefix = if (symbol == CURRENCY_INDONESIA) {
        "Rp"
    } else {
        "$symbol "
    }

    val newDecimal = this.setScale(2, RoundingMode.HALF_EVEN).toPlainString()
    val isNegative = newDecimal.startsWith("-")
    val numeric = if (isNegative) newDecimal.substring(1) else newDecimal

    val integerPart = numeric.split(".")[0]
    val decimalPart = numeric.split(".")[1]

    val fixedIntegerPart = integerPart
        .reversed()
        .mapIndexed { index, c -> if (index % 3 == 0 && index != 0) "$c." else "$c" }
        .reversed()
        .joinToString("")

    return if (isNegative) {
        "$prefix-$fixedIntegerPart,$decimalPart"
    } else {
        "$prefix$fixedIntegerPart,$decimalPart"
    }
}

fun String.parseCurrencyToDouble(symbol: String = emptyString(), locale: Locale = localeIndonesia): Double {
    val formatter = DecimalFormat(
        "#,###.##",
        DecimalFormatSymbols(locale).apply {
            decimalSeparator = if (locale.language == "in" || locale.language == "id") ',' else '.'
        },
    )
    return try {
        formatter.parse(this.replace("$symbol ", ""))?.toDouble() ?: 0.0
    } catch (e: NullPointerException) {
        Timber.e(e)
        0.0
    } catch (e: IllegalArgumentException) {
        Timber.e(e)
        0.0
    } catch (e: ParseException) {
        0.0
    }
}

fun String.parseCurrencyToBigDecimal(symbol: String = emptyString(), locale: Locale = localeIndonesia): BigDecimal = try {
    BigDecimal(this.parseCurrencyToDouble(symbol, locale))
} catch (e: NullPointerException) {
    Timber.e(e)
    BigDecimal.ZERO
} catch (e: IllegalArgumentException) {
    Timber.e(e)
    BigDecimal.ZERO
} catch (e: ParseException) {
    Timber.e(e)
    BigDecimal.ZERO
}

fun Long.toAnnotatedCurrency(
    prefix: String = "Rp ",
    cents: String = "00",
    fontWeight: FontWeight = FontWeight.W500,
    fontSize: TextUnit = 8.sp,
    baselineShift: Float = 0.4f,
    locale: Locale = localeIndonesia,
): AnnotatedString {
    val symbols = DecimalFormatSymbols(locale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    val formatter = DecimalFormat("#,##0", symbols)
    val formatted = formatter.format(this)
    return buildAnnotatedString {
        append("$prefix$formatted")
        if (cents.isNotEmpty()) {
            append(" ")
            withStyle(
                SpanStyle(
                    fontWeight = fontWeight,
                    fontSize = fontSize,
                    baselineShift = BaselineShift(baselineShift),
                )
            ) {
                append(cents)
            }
        }
    }
}

fun Double.toAnnotatedCurrency(
    prefix: String = "Rp ",
    cents: String = "00",
    fontWeight: FontWeight = FontWeight.W500,
    fontSize: TextUnit = 8.sp,
    baselineShift: Float = 0.4f,
    locale: Locale = localeIndonesia,
): AnnotatedString = this.toLong().toAnnotatedCurrency(
    prefix = prefix,
    cents = cents,
    fontWeight = fontWeight,
    fontSize = fontSize,
    baselineShift = baselineShift,
    locale = locale,
)
