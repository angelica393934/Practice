package com.bsb.newmobile.transfer.presentation.detail.model

import androidx.annotation.StringRes
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferService
import com.bsb.newmobile.transfer.util.CurrencyFormatter

enum class TransferServiceStatus {
    AVAILABLE,
    COMING_SOON,
    MAINTENANCE,
}

sealed interface TransferServiceValue {
    /** Rendered as "Rp10,000" with the small "00" suffix. */
    data class Amount(val amount: Long) : TransferServiceValue
    data class Text(@StringRes val res: Int, val formatArgs: List<String> = emptyList()) : TransferServiceValue
    data class Raw(val text: String) : TransferServiceValue
}

data class TransferServiceInfoRow(
    @StringRes val labelRes: Int,
    val value: TransferServiceValue,
)

/**
 * A transfer service the user can pick for an interbank transfer.
 * Rows are a list because services use different labels (RTGS shows "Nominal Transfer" / "Waktu Pemrosesan").
 */
data class TransferServiceOption(
    val code: String,
    val name: String,
    val fee: Long,
    val rows: List<TransferServiceInfoRow>,
    val status: TransferServiceStatus,
    val minAmount: Long = 0L,
    val maxAmount: Long = 0L,
    val availableMaxAmount: Long = 0L,
) {
    val isSelectable: Boolean
        get() = status == TransferServiceStatus.AVAILABLE
}

/**
 * Display info the API does not send (name, service time), keyed by `serviceCode`.
 * TODO(transfer-services): confirm the interbank service codes with the backend; only INHOUSE is confirmed.
 */
object TransferServiceCatalog {

    const val CODE_INHOUSE = "INHOUSE"
    const val CODE_ONLINE = "ONLINE"
    const val CODE_BI_FAST = "BI_FAST"
    const val CODE_BI_RTGS = "BI_RTGS"

    private data class Info(val name: String, @StringRes val serviceTimeRes: Int?)

    private val known = mapOf(
        CODE_INHOUSE to Info("Transfer Sesama", R.string.value_service_time_24_hours),
        CODE_ONLINE to Info("Transfer Online", R.string.value_service_time_24_hours),
        CODE_BI_FAST to Info("BI-FAST", R.string.value_service_time_24_hours),
        CODE_BI_RTGS to Info("BI-RTGS", R.string.value_bsb_service_hours),
    )

    fun nameOf(code: String): String =
        known[code.uppercase()]?.name ?: code.replace('_', ' ')

    @StringRes
    fun serviceTimeOf(code: String): Int? = known[code.uppercase()]?.serviceTimeRes

    fun isRtgs(code: String): Boolean = code.uppercase() == CODE_BI_RTGS
}

/**
 * Every service the API returns can be used, so it is AVAILABLE.
 * The API does not report COMING_SOON / MAINTENANCE yet; those states stay ready for when it does.
 */
fun TransferService.toOption(): TransferServiceOption {
    val amountRow = if (TransferServiceCatalog.isRtgs(serviceCode)) {
        // RTGS is for large amounts, so the design shows "Di atas Rp…" instead of a minimum
        TransferServiceInfoRow(
            R.string.label_transfer_nominal,
            TransferServiceValue.Text(R.string.format_above_amount, listOf(CurrencyFormatter.formatNumber(minAmount))),
        )
    } else {
        TransferServiceInfoRow(R.string.label_min_transaction, TransferServiceValue.Amount(minAmount))
    }
    val serviceTimeRes = TransferServiceCatalog.serviceTimeOf(serviceCode)
    val timeLabelRes = if (TransferServiceCatalog.isRtgs(serviceCode)) {
        R.string.label_processing_time
    } else {
        R.string.label_service_time
    }
    return TransferServiceOption(
        code = serviceCode,
        name = TransferServiceCatalog.nameOf(serviceCode),
        fee = fee,
        rows = listOfNotNull(
            amountRow,
            TransferServiceInfoRow(R.string.label_fee, TransferServiceValue.Amount(fee)),
            serviceTimeRes?.let { TransferServiceInfoRow(timeLabelRes, TransferServiceValue.Text(it)) },
        ),
        status = TransferServiceStatus.AVAILABLE,
        minAmount = minAmount,
        maxAmount = maxAmount,
        availableMaxAmount = availableMaxAmount,
    )
}

/** Sample data for previews and tests, matching the design. */
internal object TransferServicePreviewData {
    val options: List<TransferServiceOption> = listOf(
        TransferService(serviceCode = TransferServiceCatalog.CODE_ONLINE, fee = 6_500L, minAmount = 10_000L, maxAmount = 50_000_000L)
            .toOption(),
        TransferService(serviceCode = TransferServiceCatalog.CODE_BI_RTGS, fee = 30_000L, minAmount = 100_000_000L)
            .toOption()
            .copy(status = TransferServiceStatus.COMING_SOON),
        TransferService(serviceCode = TransferServiceCatalog.CODE_BI_FAST, fee = 2_500L, minAmount = 10_000L, maxAmount = 250_000_000L)
            .toOption()
            .copy(status = TransferServiceStatus.MAINTENANCE),
    )
}
