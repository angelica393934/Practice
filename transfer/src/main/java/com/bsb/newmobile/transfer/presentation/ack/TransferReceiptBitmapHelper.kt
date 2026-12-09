package com.bsb.newmobile.transfer.presentation.ack

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.bsb.newmobile.core.utils.saveToGallery
import com.bsb.newmobile.core.utils.shareImage
import com.bsb.newmobile.core.utils.toUri
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.util.CurrencyFormatter
import com.bsb.newmobile.transfer.util.TransferAckStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TransferReceiptBitmapHelper {

    fun generateWatermarkedReceiptBitmap(
        context: Context,
        receipt: TransferReceipt,
    ): Bitmap {
        val width = 1080
        val scale = width / 393f

        fun dp(value: Float): Float = value * scale
        fun sp(value: Float): Float = value * scale

        // Typefaces
        val fontBold = try {
            ResourcesCompat.getFont(context, com.bsb.newmobile.coreui.R.font.plus_jakarta_sans_bold)
        } catch (_: Exception) {
            null
        } ?: Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

        val fontMedium = try {
            ResourcesCompat.getFont(context, com.bsb.newmobile.coreui.R.font.plus_jakarta_sans_medium)
        } catch (_: Exception) {
            null
        } ?: Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        val fontRegular = try {
            ResourcesCompat.getFont(context, com.bsb.newmobile.coreui.R.font.plus_jakarta_sans_regular)
        } catch (_: Exception) {
            null
        } ?: Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        // Colors
        val colorWhite = android.graphics.Color.WHITE
        val colorGray950 = android.graphics.Color.rgb(0x26, 0x26, 0x26)
        val colorGray500 = android.graphics.Color.rgb(0x6D, 0x6D, 0x6D)
        val colorGray200 = android.graphics.Color.rgb(0xD1, 0xD1, 0xD1)
        val colorPrimary1 = android.graphics.Color.rgb(0x03, 0x86, 0xCD)
        val colorPrimary8 = android.graphics.Color.rgb(0xF0, 0xF9, 0xFF)

        // Card and content bounds
        val cardLeft = dp(24f)
        val cardRight = width - dp(24f)
        val cardWidth = cardRight - cardLeft
        val contentLeft = cardLeft + dp(20f)
        val contentRight = cardRight - dp(20f)
        val contentWidth = contentRight - contentLeft

        val logoHeight = dp(32f)
        val logoTop = dp(24f)
        val cardTop = logoTop + logoHeight + dp(16f)

        // Note measurement
        val noteText = receipt.note.ifBlank { "-" }
        val showNote = noteText.isNotBlank()
        val noteTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray950
            textSize = sp(10f)
            typeface = fontMedium
        }
        val noteInnerWidth = (contentWidth - 2 * dp(12f)).toInt().coerceAtLeast(1)
        val noteLayout = if (showNote) {
            StaticLayout.Builder.obtain(noteText, 0, noteText.length, noteTextPaint, noteInnerWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.2f)
                .setIncludePad(false)
                .build()
        } else {
            null
        }

        // Calculate card content height
        var cardInnerHeight = dp(20f) // top padding
        cardInnerHeight += dp(60f) // badge size
        cardInnerHeight += dp(16f) // space
        cardInnerHeight += sp(20f) * 1.3f // title
        cardInnerHeight += dp(6f) // space
        cardInnerHeight += sp(10f) * 1.3f // date
        cardInnerHeight += dp(2f) // space
        cardInnerHeight += sp(10f) * 1.3f // ref
        cardInnerHeight += dp(16f) // space
        cardInnerHeight += dp(1f) // divider 1
        cardInnerHeight += dp(16f) // space
        // Recipient
        cardInnerHeight += sp(14f) * 1.3f // "Penerima"
        cardInnerHeight += dp(6f) // space
        cardInnerHeight += sp(14f) * 1.3f // name
        cardInnerHeight += dp(2f) // space
        cardInnerHeight += sp(12f) * 1.3f // bank & acc
        cardInnerHeight += dp(12f) // space
        cardInnerHeight += dp(1f) // divider 2
        cardInnerHeight += dp(12f) // space
        // Transaction Detail
        cardInnerHeight += sp(14f) * 1.3f // "Detail Transaksi"
        cardInnerHeight += dp(12f) // space
        cardInnerHeight += sp(12f) * 1.3f + dp(8f) // row 1
        cardInnerHeight += sp(12f) * 1.3f + dp(8f) // row 2
        cardInnerHeight += sp(12f) * 1.3f + dp(8f) // row 3
        val totalBoxHeight = dp(16f) + sp(16f) * 1.3f // total box
        cardInnerHeight += totalBoxHeight
        cardInnerHeight += dp(12f) // space
        cardInnerHeight += dp(1f) // divider 3
        cardInnerHeight += dp(12f) // space
        // Sender
        cardInnerHeight += sp(14f) * 1.3f // "Pengirim"
        cardInnerHeight += dp(12f) // space
        cardInnerHeight += sp(14f) * 1.3f // name
        cardInnerHeight += dp(2f) // space
        cardInnerHeight += sp(10f) * 1.3f // bank & acc
        if (noteLayout != null) {
            cardInnerHeight += dp(12f) // space
            val noteBoxHeight = noteLayout.height + dp(20f)
            cardInnerHeight += noteBoxHeight
        }
        cardInnerHeight += dp(20f) // bottom padding of card

        val cardBottom = cardTop + cardInnerHeight

        // Below card: spacer 16dp + footer 12sp + spacer 24dp
        val footerHeight = sp(12f) * 1.4f
        val finalHeight = (cardBottom + dp(16f) + footerHeight + dp(24f)).toInt()

        // Create bitmap and canvas
        val bitmap = Bitmap.createBitmap(width, finalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Solid White Background
        canvas.drawColor(colorWhite)

        // 2. Top Header Background (bg_onboarding)
        val bgOnboardingDrawable = ContextCompat.getDrawable(
            context,
            com.bsb.newmobile.coreui.R.drawable.bg_onboarding,
        )
        val bgHeight = dp(160f).toInt()
        bgOnboardingDrawable?.setBounds(0, 0, width, bgHeight)
        bgOnboardingDrawable?.draw(canvas)

        // 3. Bank SumselBabel Logo
        val logoDrawable = ContextCompat.getDrawable(
            context,
            com.bsb.newmobile.coreui.R.drawable.ic_bsb_logo_long,
        )
        if (logoDrawable != null) {
            val logoW = logoHeight * 143f / 41f
            val logoL = (width - logoW) / 2f
            logoDrawable.setBounds(
                logoL.toInt(),
                logoTop.toInt(),
                (logoL + logoW).toInt(),
                (logoTop + logoHeight).toInt(),
            )
            logoDrawable.draw(canvas)
        }

        // 4. White Receipt Card Container
        val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)

        // Draw shadow
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorWhite
            setShadowLayer(dp(4f), 0f, dp(2f), android.graphics.Color.argb(35, 0, 0, 0))
        }
        canvas.drawRect(cardRect, shadowPaint)

        // White card background
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorWhite
            style = Paint.Style.FILL
        }
        canvas.drawRect(cardRect, cardPaint)

        // Card border (subtle)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(0xEB, 0xEE, 0xF2)
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
        }
        canvas.drawRect(cardRect, borderPaint)

        // Watermark decoration inside card
        val watermarkDrawable = ContextCompat.getDrawable(
            context,
            com.bsb.newmobile.coreui.R.drawable.img_watermark,
        )
        if (watermarkDrawable != null) {
            canvas.save()
            canvas.clipRect(cardRect)
            val dWidth = watermarkDrawable.intrinsicWidth.takeIf { it > 0 } ?: cardWidth.toInt()
            val dHeight = watermarkDrawable.intrinsicHeight.takeIf { it > 0 } ?: cardInnerHeight.toInt()
            val scaleFactor = maxOf(cardWidth / dWidth.toFloat(), cardInnerHeight / dHeight.toFloat())
            val scaledW = (dWidth * scaleFactor).toInt()
            val scaledH = (dHeight * scaleFactor).toInt()
            val drawLeft = (cardLeft + (cardWidth - scaledW) / 2f).toInt()
            val drawTop = (cardTop + (cardInnerHeight - scaledH) / 2f).toInt()
            watermarkDrawable.setBounds(drawLeft, drawTop, drawLeft + scaledW, drawTop + scaledH)
            watermarkDrawable.draw(canvas)
            canvas.restore()
        }

        // Paints for content
        val ackStatus = TransferAckStatus.from(receipt.status)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray950
            textSize = sp(20f)
            typeface = fontBold
            textAlign = Paint.Align.CENTER
        }

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(10f)
            typeface = fontMedium
            textAlign = Paint.Align.CENTER
        }

        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(10f)
            typeface = fontMedium
            textAlign = Paint.Align.CENTER
        }

        val sectionLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorPrimary1
            textSize = sp(14f)
            typeface = fontBold
            textAlign = Paint.Align.LEFT
        }

        val boldTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray950
            textSize = sp(14f)
            typeface = fontBold
            textAlign = Paint.Align.LEFT
        }

        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(12f)
            typeface = fontRegular
            textAlign = Paint.Align.LEFT
        }

        val rowLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(12f)
            typeface = fontMedium
            textAlign = Paint.Align.LEFT
        }

        val rowValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(12f)
            typeface = fontMedium
            textAlign = Paint.Align.RIGHT
        }

        val smallCentsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(8f)
            typeface = fontMedium
            textAlign = Paint.Align.RIGHT
        }

        val totalLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray950
            textSize = sp(14f)
            typeface = fontBold
            textAlign = Paint.Align.LEFT
        }

        val totalValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray950
            textSize = sp(16f)
            typeface = fontBold
            textAlign = Paint.Align.RIGHT
        }

        val totalCentsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray950
            textSize = sp(8f)
            typeface = fontMedium
            textAlign = Paint.Align.RIGHT
        }

        val text7Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(10f)
            typeface = fontMedium
            textAlign = Paint.Align.LEFT
        }

        val primary8Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorPrimary8
            style = Paint.Style.FILL
        }

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray200
            strokeWidth = dp(1f)
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(4f)), 0f)
        }

        fun drawDivider(y: Float) {
            val path = Path().apply {
                moveTo(cardLeft, y)
                lineTo(cardRight, y)
            }
            canvas.drawPath(path, dividerPaint)
        }

        // Draw Card Content
        var currentY = cardTop + dp(20f)

        // Status Badge
        val badgeDrawable = ContextCompat.getDrawable(context, ackStatus.illustrationRes)
        val badgeSize = dp(60f)
        val badgeLeft = (width - badgeSize) / 2f
        badgeDrawable?.setBounds(
            badgeLeft.toInt(),
            currentY.toInt(),
            (badgeLeft + badgeSize).toInt(),
            (currentY + badgeSize).toInt(),
        )
        badgeDrawable?.draw(canvas)
        currentY += badgeSize + dp(16f)

        // Status Title
        val titleBaseline = currentY - titlePaint.fontMetrics.ascent
        canvas.drawText(context.getString(ackStatus.titleRes), width / 2f, titleBaseline, titlePaint)
        currentY += titlePaint.fontMetrics.descent - titlePaint.fontMetrics.ascent + dp(6f)

        // Date & Time
        val formattedDate = if (receipt.transactedAt.isNotBlank() && receipt.transactedAt.all { it.isDigit() }) {
            val epochSeconds = receipt.transactedAt.toLongOrNull() ?: 0L
            val sdf = SimpleDateFormat(
                "dd MMMM yyyy - HH:mm 'WIB'",
                Locale.Builder().setLanguage("id").setRegion("ID").build(),
            )
            sdf.format(Date(epochSeconds * 1000))
        } else {
            receipt.transactedAt
        }
        val dateBaseline = currentY - datePaint.fontMetrics.ascent
        canvas.drawText(formattedDate, width / 2f, dateBaseline, datePaint)
        currentY += datePaint.fontMetrics.descent - datePaint.fontMetrics.ascent + dp(2f)

        // Reference Number
        val refText = "Ref - ${receipt.reference.ifEmpty { "-" }}"
        val refBaseline = currentY - refPaint.fontMetrics.ascent
        canvas.drawText(refText, width / 2f, refBaseline, refPaint)
        currentY += refPaint.fontMetrics.descent - refPaint.fontMetrics.ascent + dp(16f)

        // Dashed Divider 1
        drawDivider(currentY)
        currentY += dp(16f)

        // 1. Recipient Section ("Penerima")
        val recipLabelBaseline = currentY - sectionLabelPaint.fontMetrics.ascent
        canvas.drawText(context.getString(R.string.label_recipient), contentLeft, recipLabelBaseline, sectionLabelPaint)
        currentY += sectionLabelPaint.fontMetrics.descent - sectionLabelPaint.fontMetrics.ascent + dp(6f)

        val destName = receipt.destination.name.uppercase()
        val destNameBaseline = currentY - boldTextPaint.fontMetrics.ascent
        canvas.drawText(destName, contentLeft, destNameBaseline, boldTextPaint)
        currentY += boldTextPaint.fontMetrics.descent - boldTextPaint.fontMetrics.ascent + dp(2f)

        val destBank = receipt.destination.bankName.ifBlank { "Bank Sumsel Babel" }
        val destAcc = receipt.destination.accountNumber
        val destInfo = "$destBank - $destAcc"
        val destInfoBaseline = currentY - captionPaint.fontMetrics.ascent
        canvas.drawText(destInfo, contentLeft, destInfoBaseline, captionPaint)
        currentY += captionPaint.fontMetrics.descent - captionPaint.fontMetrics.ascent + dp(12f)

        // Dashed Divider 2
        drawDivider(currentY)
        currentY += dp(12f)

        // 2. Transaction Detail Section ("Detail Transaksi")
        val detailLabelBaseline = currentY - sectionLabelPaint.fontMetrics.ascent
        canvas.drawText(context.getString(R.string.label_transaction_detail), contentLeft, detailLabelBaseline, sectionLabelPaint)
        currentY += sectionLabelPaint.fontMetrics.descent - sectionLabelPaint.fontMetrics.ascent + dp(12f)

        // Row Layanan
        val row1Baseline = currentY - rowLabelPaint.fontMetrics.ascent
        canvas.drawText(context.getString(R.string.label_transfer_service), contentLeft, row1Baseline, rowLabelPaint)
        canvas.drawText(receipt.serviceLabel, contentRight, row1Baseline, rowValuePaint)
        currentY += rowLabelPaint.fontMetrics.descent - rowLabelPaint.fontMetrics.ascent + dp(8f)

        // Row Nominal
        val row2Baseline = currentY - rowLabelPaint.fontMetrics.ascent
        canvas.drawText(context.getString(R.string.label_transfer_amount), contentLeft, row2Baseline, rowLabelPaint)
        val amountMain = "Rp${CurrencyFormatter.formatNumber(receipt.amount)} "
        val centsText = "00"
        val centsW = smallCentsPaint.measureText(centsText)
        canvas.drawText(amountMain, contentRight - centsW, row2Baseline, rowValuePaint)
        canvas.drawText(centsText, contentRight, row2Baseline - dp(3f), smallCentsPaint)
        currentY += rowLabelPaint.fontMetrics.descent - rowLabelPaint.fontMetrics.ascent + dp(8f)

        // Row Biaya
        val row3Baseline = currentY - rowLabelPaint.fontMetrics.ascent
        canvas.drawText(context.getString(R.string.label_service_fee), contentLeft, row3Baseline, rowLabelPaint)
        if (receipt.fee == 0L) {
            canvas.drawText(context.getString(R.string.label_free), contentRight, row3Baseline, rowValuePaint)
        } else {
            val feeMain = "Rp${CurrencyFormatter.formatNumber(receipt.fee)} "
            canvas.drawText(feeMain, contentRight - centsW, row3Baseline, rowValuePaint)
            canvas.drawText(centsText, contentRight, row3Baseline - dp(3f), smallCentsPaint)
        }
        currentY += rowLabelPaint.fontMetrics.descent - rowLabelPaint.fontMetrics.ascent + dp(8f)

        // Total Transfer Box
        val totalBoxTop = currentY
        val totalBoxBottom = totalBoxTop + totalBoxHeight
        val totalBoxCenterY = (totalBoxTop + totalBoxBottom) / 2f
        val totalLabelBaseline = totalBoxCenterY - (totalLabelPaint.fontMetrics.ascent + totalLabelPaint.fontMetrics.descent) / 2f
        canvas.drawText(context.getString(R.string.label_total_transfer), contentLeft, totalLabelBaseline, totalLabelPaint)

        val totalMain = "Rp ${CurrencyFormatter.formatNumber(receipt.total)} "
        val totalValueBaseline = totalBoxCenterY - (totalValuePaint.fontMetrics.ascent + totalValuePaint.fontMetrics.descent) / 2f
        val totalCentsW = totalCentsPaint.measureText(centsText)
        canvas.drawText(totalMain, contentRight - totalCentsW, totalValueBaseline, totalValuePaint)
        canvas.drawText(centsText, contentRight, totalValueBaseline - dp(4f), totalCentsPaint)
        currentY = totalBoxBottom + dp(12f)

        // Dashed Divider 3
        drawDivider(currentY)
        currentY += dp(12f)

        // 3. Sender Section ("Pengirim")
        val senderLabelBaseline = currentY - sectionLabelPaint.fontMetrics.ascent
        canvas.drawText(context.getString(R.string.label_sender), contentLeft, senderLabelBaseline, sectionLabelPaint)
        currentY += sectionLabelPaint.fontMetrics.descent - sectionLabelPaint.fontMetrics.ascent + dp(12f)

        val senderName = receipt.source.ownerName.uppercase()
        val senderNameBaseline = currentY - boldTextPaint.fontMetrics.ascent
        canvas.drawText(senderName, contentLeft, senderNameBaseline, boldTextPaint)
        currentY += boldTextPaint.fontMetrics.descent - boldTextPaint.fontMetrics.ascent + dp(2f)

        val sourceBankName = receipt.source.bankName.ifBlank { "Bank Sumsel Babel" }
        val sourceAccNumber = receipt.source.accountNumber
        val maskedAccountNumber = if (sourceAccNumber.length > 4) {
            sourceAccNumber.take(5) + "****" + sourceAccNumber.takeLast(2)
        } else {
            sourceAccNumber
        }
        val sourceInfo = "$sourceBankName - $maskedAccountNumber"
        val sourceInfoBaseline = currentY - text7Paint.fontMetrics.ascent
        canvas.drawText(sourceInfo, contentLeft, sourceInfoBaseline, text7Paint)
        currentY += text7Paint.fontMetrics.descent - text7Paint.fontMetrics.ascent

        // Note Box (if any)
        if (noteLayout != null) {
            currentY += dp(12f)
            val noteBoxTop = currentY
            val noteBoxH = noteLayout.height + dp(20f)
            val noteBoxBottom = noteBoxTop + noteBoxH
            val noteBoxRect = RectF(contentLeft, noteBoxTop, contentRight, noteBoxBottom)
            canvas.drawRect(noteBoxRect, primary8Paint)

            canvas.save()
            canvas.translate(contentLeft + dp(12f), noteBoxTop + dp(10f))
            noteLayout.draw(canvas)
            canvas.restore()
            currentY = noteBoxBottom
        }

        // 4. Message Below Card ("Resi ini merupakan bukti transaksi yang sah")
        currentY = cardBottom + dp(16f)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGray500
            textSize = sp(12f)
            typeface = fontMedium
            textAlign = Paint.Align.CENTER
        }
        val footerBaseline = currentY - footerPaint.fontMetrics.ascent
        canvas.drawText(
            context.getString(R.string.message_valid_transaction_receipt),
            width / 2f,
            footerBaseline,
            footerPaint,
        )

        return bitmap
    }

    suspend fun saveReceipt(context: Context, receipt: TransferReceipt): Boolean {
        val bitmap = generateWatermarkedReceiptBitmap(context, receipt)
        return saveReceiptBitmap(context, bitmap, receipt.reference)
    }

    suspend fun saveReceiptBitmap(context: Context, bitmap: Bitmap, reference: String): Boolean {
        val uri = bitmap.saveToGallery(
            context = context,
            fileName = reference.ifEmpty { "TransferReceipt" },
            timestamp = System.currentTimeMillis().toString(),
        )
        return uri != null
    }

    fun shareReceipt(context: Context, receipt: TransferReceipt) {
        val bitmap = generateWatermarkedReceiptBitmap(context, receipt)
        shareReceiptBitmap(context, bitmap, receipt.reference)
    }

    fun shareReceiptBitmap(context: Context, bitmap: Bitmap, reference: String) {
        val uri = bitmap.toUri(
            context = context,
            fileName = reference.ifEmpty { "TransferReceipt" },
            timestamp = System.currentTimeMillis().toString(),
        )
        uri.shareImage(
            context = context,
            message = "Bukti Transfer Bank Sumsel Babel - Ref: $reference",
        )
    }
}
