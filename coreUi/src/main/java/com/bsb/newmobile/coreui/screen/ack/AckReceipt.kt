package com.bsb.newmobile.coreui.screen.ack

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.bsb.newmobile.coreui.R

/**
 * What the reusable ACK screen and its receipt image draw. Each transaction type builds one in its
 * own [AckStrategy]; the screen never knows which type it shows.
 *
 * Add a new [AckSection] type for a new layout need instead of a visibility flag.
 */
data class AckReceipt(
    /** The id the strategy loads with, also used by "Perbarui Status". */
    val id: String,
    val status: AckStatus,
    val title: AckText,
    /** Replaces the status icon, e.g. the scheduled transfer check mark. */
    @param:DrawableRes val iconOverride: Int? = null,
    /** Already formatted for display. */
    val transactedAt: String,
    val reference: String,
    /** Red alert under the reference. */
    val failureMessage: AckText? = null,
    /** Drawn inside the card, with a dashed divider before each one. */
    val sections: List<AckSection>,
    /** "Informasi Tambahan": accordion under the card on screen, last card section in the receipt image. */
    val additionalInfo: AckAdditionalInfo? = null,
    /** Warning banners under the card. Not part of the receipt image. */
    val banners: List<AckText> = emptyList(),
    /** Small centered text under everything else. */
    val footerNote: AckText? = null,
    val footer: AckFooter = AckFooter.ByStatus,
)

sealed interface AckSection {
    /** A titled person or account, e.g. Penerima or Pengirim. */
    data class Party(
        val title: AckText,
        val name: String,
        val subtitle: AckText,
        val note: String? = null,
    ) : AckSection

    /** A titled list of rows with an optional bold total, e.g. Detail Transaksi. */
    data class Details(
        val title: AckText,
        val rows: List<AckRow>,
        val total: AckRow.Amount? = null,
    ) : AckSection
}

sealed interface AckRow {
    val label: AckText

    data class Text(override val label: AckText, val value: AckText) : AckRow
    data class Amount(override val label: AckText, val amount: Long) : AckRow
}

data class AckAdditionalInfo(
    val title: AckText = AckText.Res(R.string.ack_label_additional_info),
    val rows: List<AckRow.Text>,
)

sealed interface AckFooter {
    /** SUCCESS: Simpan + Bagikan + Beranda, PENDING: Perbarui Status + Beranda, FAILED: Beranda. */
    data object ByStatus : AckFooter

    /** Lihat Daftar Jadwal + Beranda. */
    data object Scheduled : AckFooter
}

/**
 * Which buttons the [AckFooter.ByStatus] footer shows on a SUCCESS receipt. It depends on where the
 * ACK was opened from, not on the receipt, so the nav entry passes it to [AckRoute].
 */
data class AckFooterOptions(
    val isShareVisible: Boolean = true,
    val isPayAgainVisible: Boolean = false,
    val isBackToHomeVisible: Boolean = true,
)

/** A label from resources or a raw value from the API. */
sealed interface AckText {
    data class Res(@param:StringRes val id: Int, val args: List<Any> = emptyList()) : AckText
    data class Raw(val value: String) : AckText
}

@Composable
fun AckText.asString(): String = when (this) {
    is AckText.Res -> stringResource(id, *args.toTypedArray())
    is AckText.Raw -> value
}

fun AckText.asString(context: Context): String = when (this) {
    is AckText.Res -> context.getString(id, *args.toTypedArray())
    is AckText.Raw -> value
}

/** A fee row that reads "Gratis" when there is no fee. */
fun ackFeeRow(label: AckText, fee: Long): AckRow =
    if (fee == 0L) {
        AckRow.Text(label, AckText.Res(R.string.ack_label_free))
    } else {
        AckRow.Amount(label, fee)
    }
