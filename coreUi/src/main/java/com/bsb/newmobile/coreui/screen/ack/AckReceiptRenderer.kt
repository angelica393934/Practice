package com.bsb.newmobile.coreui.screen.ack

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
import com.bsb.newmobile.coreui.R
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.ceil
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withSave

data class AckRenderOptions(
    /** Draws "Informasi Tambahan" as the last section of the card, when the receipt has any. */
    val includeAdditionalInfo: Boolean = true,
)

/**
 * Draws the shareable receipt image of an [AckReceipt]: header, card with every section, and the
 * "valid receipt" note. The failure alert, banners and footer note are screen-only, because only
 * successful receipts can be saved or shared.
 */
object AckReceiptRenderer {

    fun render(
        context: Context,
        receipt: AckReceipt,
        options: AckRenderOptions = AckRenderOptions(),
    ): Bitmap {
        val painter = ReceiptPainter(context, receipt, options)
        val layout = painter.measure()
        val bitmap = createBitmap(ReceiptPainter.WIDTH, layout.height)
        painter.draw(Canvas(bitmap), layout)
        return bitmap
    }

    suspend fun saveReceipt(context: Context, receipt: AckReceipt): Boolean {
        val uri = render(context, receipt).saveToGallery(
            context = context,
            fileName = receipt.fileName(),
            timestamp = System.currentTimeMillis().toString(),
        )
        return uri != null
    }

    fun shareReceipt(context: Context, receipt: AckReceipt) {
        val uri = render(context, receipt).toUri(
            context = context,
            fileName = receipt.fileName(),
            timestamp = System.currentTimeMillis().toString(),
        )
        uri.shareImage(
            context = context,
            message = context.getString(R.string.ack_message_share_receipt, receipt.reference),
        )
    }

    private fun AckReceipt.fileName(): String = reference.ifEmpty { "Receipt" }
}

private class ReceiptPainter(
    private val context: Context,
    private val receipt: AckReceipt,
    private val options: AckRenderOptions,
) {
    data class Measured(val cardBottom: Float, val height: Int)

    private val scale = WIDTH / 393f
    private fun dp(value: Float): Float = value * scale
    private fun sp(value: Float): Float = value * scale

    private val fontBold = font(R.font.plus_jakarta_sans_bold, Typeface.BOLD)
    private val fontMedium = font(R.font.plus_jakarta_sans_medium, Typeface.NORMAL)

    private val cardLeft = dp(24f)
    private val cardRight = WIDTH - dp(24f)
    private val cardWidth = cardRight - cardLeft
    private val contentLeft = cardLeft + dp(20f)
    private val contentRight = cardRight - dp(20f)
    private val contentWidth = contentRight - contentLeft
    private val logoHeight = dp(32f)
    private val logoTop = dp(24f)
    private val cardTop = logoTop + logoHeight + dp(16f)

    private val titlePaint = textPaint(sp(20f), fontBold, COLOR_GRAY_950, Paint.Align.CENTER)
    private val datePaint = textPaint(sp(10f), fontMedium, COLOR_GRAY_500, Paint.Align.CENTER)
    private val sectionLabelPaint = textPaint(sp(14f), fontBold, COLOR_PRIMARY_1)
    private val boldTextPaint = textPaint(sp(14f), fontBold, COLOR_GRAY_950)
    private val captionPaint = textPaint(sp(10f), fontMedium, COLOR_GRAY_500)
    private val rowLabelPaint = textPaint(sp(12f), fontMedium, COLOR_GRAY_500)
    private val rowValuePaint = textPaint(sp(12f), fontMedium, COLOR_GRAY_500, Paint.Align.RIGHT)
    private val rowValueLayoutPaint = textPaint(sp(12f), fontMedium, COLOR_GRAY_500)
    private val smallCentsPaint = textPaint(sp(8f), fontMedium, COLOR_GRAY_500, Paint.Align.RIGHT)
    private val totalLabelPaint = textPaint(sp(14f), fontBold, COLOR_GRAY_950)
    private val totalValuePaint = textPaint(sp(16f), fontBold, COLOR_GRAY_950, Paint.Align.RIGHT)
    private val totalCentsPaint = textPaint(sp(8f), fontMedium, COLOR_GRAY_950, Paint.Align.RIGHT)
    private val notePaint = textPaint(sp(10f), fontMedium, COLOR_GRAY_950)
    private val footerPaint = textPaint(sp(12f), fontMedium, COLOR_GRAY_500, Paint.Align.CENTER)

    private val noteBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_PRIMARY_8
        style = Paint.Style.FILL
    }
    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_GRAY_200
        strokeWidth = dp(1f)
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(4f)), 0f)
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_CARD_BORDER
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    /** Runs the layout without drawing to find the card and image heights. */
    fun measure(): Measured {
        val cardBottom = drawCardContent(null) + dp(20f)
        val bottom = drawBelowCard(null, cardBottom)
        return Measured(cardBottom = cardBottom, height = bottom.toInt())
    }

    fun draw(canvas: Canvas, measured: Measured) {
        canvas.drawColor(android.graphics.Color.WHITE)
        drawHeader(canvas)
        drawCardBackground(canvas, measured.cardBottom)
        drawCardContent(canvas)
        drawBelowCard(canvas, measured.cardBottom)
    }

    private fun drawHeader(canvas: Canvas) {
        ContextCompat.getDrawable(context, R.drawable.bg_onboarding)?.run {
            setBounds(0, 0, WIDTH, dp(160f).toInt())
            draw(canvas)
        }
        ContextCompat.getDrawable(context, R.drawable.ic_bsb_logo_long)?.run {
            val logoWidth = logoHeight * LOGO_ASPECT_RATIO
            val logoLeft = (WIDTH - logoWidth) / 2f
            setBounds(
                logoLeft.toInt(),
                logoTop.toInt(),
                (logoLeft + logoWidth).toInt(),
                (logoTop + logoHeight).toInt(),
            )
            draw(canvas)
        }
    }

    private fun drawCardBackground(canvas: Canvas, cardBottom: Float) {
        val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)
        val cardHeight = cardBottom - cardTop

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            setShadowLayer(dp(4f), 0f, dp(2f), android.graphics.Color.argb(35, 0, 0, 0))
        }
        canvas.drawRect(cardRect, shadowPaint)
        canvas.drawRect(cardRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE })
        canvas.drawRect(cardRect, borderPaint)

        ContextCompat.getDrawable(context, R.drawable.img_watermark)?.let { watermark ->
            canvas.withClip(cardRect) {
                val drawableWidth = watermark.intrinsicWidth.takeIf { it > 0 } ?: cardWidth.toInt()
                val drawableHeight =
                    watermark.intrinsicHeight.takeIf { it > 0 } ?: cardHeight.toInt()
                val scaleFactor = maxOf(cardWidth / drawableWidth, cardHeight / drawableHeight)
                val scaledWidth = (drawableWidth * scaleFactor).toInt()
                val scaledHeight = (drawableHeight * scaleFactor).toInt()
                val left = (cardLeft + (cardWidth - scaledWidth) / 2f).toInt()
                val top = (cardTop + (cardHeight - scaledHeight) / 2f).toInt()
                watermark.setBounds(left, top, left + scaledWidth, top + scaledHeight)
                watermark.draw(this)
            }
        }
    }

    /** Returns the y of the last drawn line, before the card's bottom padding. */
    private fun drawCardContent(canvas: Canvas?): Float {
        var y = cardTop + dp(20f)

        val badgeSize = dp(60f)
        if (canvas != null) {
            ContextCompat.getDrawable(context, receipt.iconOverride ?: receipt.status.iconRes)?.run {
                val left = (WIDTH - badgeSize) / 2f
                setBounds(left.toInt(), y.toInt(), (left + badgeSize).toInt(), (y + badgeSize).toInt())
                draw(canvas)
            }
        }
        y += badgeSize + dp(16f)

        receipt.title.asString(context).split('\n').forEach { line ->
            y += drawLine(canvas, line, WIDTH / 2f, y, titlePaint)
        }
        y += dp(6f)
        y += drawLine(canvas, receipt.transactedAt, WIDTH / 2f, y, datePaint) + dp(2f)
        val reference = context.getString(R.string.ack_label_reference, receipt.reference.ifEmpty { "-" })
        y += drawLine(canvas, reference, WIDTH / 2f, y, datePaint) + dp(16f)

        receipt.sections.forEachIndexed { index, section ->
            drawDivider(canvas, y)
            y += if (index == 0) dp(16f) else dp(12f)
            y = when (section) {
                is AckSection.Party -> drawParty(canvas, section, y)
                is AckSection.Details -> drawDetails(canvas, section, y)
            }
            if (index != receipt.sections.lastIndex) {
                y += dp(12f)
            }
        }

        val info = receipt.additionalInfo?.takeIf { options.includeAdditionalInfo && it.rows.isNotEmpty() }
        if (info != null) {
            y += dp(12f)
            drawDivider(canvas, y)
            y = drawAdditionalInfo(canvas, info, y + dp(16f))
        }
        return y
    }

    private fun drawParty(canvas: Canvas?, party: AckSection.Party, top: Float): Float {
        var y = top
        y += drawLine(canvas, party.title.asString(context), contentLeft, y, sectionLabelPaint) + dp(6f)
        y += drawLine(canvas, party.name, contentLeft, y, boldTextPaint) + dp(2f)
        y += drawLine(canvas, party.subtitle.asString(context), contentLeft, y, captionPaint)

        val note = party.note?.takeIf { it.isNotBlank() } ?: return y
        y += dp(12f)
        val noteLayout = staticLayout(note, notePaint, contentWidth - 2 * dp(12f))
        val boxBottom = y + noteLayout.height + dp(20f)
        canvas?.run {
            drawRect(RectF(contentLeft, y, contentRight, boxBottom), noteBackgroundPaint)
            withSave {
                translate(contentLeft + dp(12f), y + dp(10f))
                noteLayout.draw(this)
            }
        }
        return boxBottom
    }

    private fun drawDetails(canvas: Canvas?, details: AckSection.Details, top: Float): Float {
        var y = top
        y += drawLine(canvas, details.title.asString(context), contentLeft, y, sectionLabelPaint) + dp(12f)

        details.rows.forEach { row ->
            y += drawRow(canvas, row, y) + dp(8f)
        }

        val total = details.total ?: return y - dp(8f)
        val boxHeight = dp(16f) + totalValuePaint.lineHeight()
        val centerY = y + boxHeight / 2f
        canvas?.run {
            drawText(total.label.asString(context), contentLeft, centerY.baselineFor(totalLabelPaint), totalLabelPaint)
            val valueBaseline = centerY.baselineFor(totalValuePaint)
            val centsWidth = totalCentsPaint.measureText(CENTS)
            drawText("Rp ${formatNumber(total.amount)} ", contentRight - centsWidth, valueBaseline, totalValuePaint)
            drawText(CENTS, contentRight, valueBaseline - dp(4f), totalCentsPaint)
        }
        return y + boxHeight
    }

    /** Returns the row height. A long text value wraps under itself, aligned to the right. */
    private fun drawRow(canvas: Canvas?, row: AckRow, top: Float): Float {
        val label = row.label.asString(context)
        val labelHeight = rowLabelPaint.lineHeight()
        val baseline = top - rowLabelPaint.fontMetrics.ascent
        canvas?.drawText(label, contentLeft, baseline, rowLabelPaint)

        return when (row) {
            is AckRow.Amount -> {
                canvas?.run {
                    val centsWidth = smallCentsPaint.measureText(CENTS)
                    drawText("Rp${formatNumber(row.amount)} ", contentRight - centsWidth, baseline, rowValuePaint)
                    drawText(CENTS, contentRight, baseline - dp(3f), smallCentsPaint)
                }
                labelHeight
            }

            is AckRow.Text -> {
                val valueWidth = contentWidth - rowLabelPaint.measureText(label) - dp(12f)
                val valueLayout = staticLayout(
                    text = row.value.asString(context),
                    paint = rowValueLayoutPaint,
                    width = valueWidth,
                    alignment = Layout.Alignment.ALIGN_OPPOSITE,
                )
                canvas?.run {
                    withSave {
                        translate(contentRight - valueWidth, top)
                        valueLayout.draw(this)
                    }
                }
                maxOf(labelHeight, valueLayout.height.toFloat())
            }
        }
    }

    /** Returns the bottom of the image. */
    private fun drawBelowCard(canvas: Canvas?, cardBottom: Float): Float {
        var y = cardBottom + dp(16f)
        val note = context.getString(R.string.ack_message_valid_receipt)
        y += drawLine(canvas, note, WIDTH / 2f, y, footerPaint)
        return y + dp(24f)
    }

    /** Labels and values come from the API, so both sides wrap; the shorter one is centered on the other. */
    private fun drawAdditionalInfo(canvas: Canvas?, info: AckAdditionalInfo, top: Float): Float {
        val gap = dp(12f)
        var y = top
        y += drawLine(canvas, info.title.asString(context), contentLeft, y, boldTextPaint) + dp(12f)

        info.rows.forEachIndexed { index, row ->
            val labelText = row.label.asString(context)
            val labelWidth = ceil(rowLabelPaint.measureText(labelText)).coerceAtMost((contentWidth - gap) / 2f)
            val valueWidth = contentWidth - gap - labelWidth
            val label = staticLayout(labelText, rowLabelPaint, labelWidth)
            val value = staticLayout(
                text = row.value.asString(context),
                paint = rowValueLayoutPaint,
                width = valueWidth,
                alignment = Layout.Alignment.ALIGN_OPPOSITE,
            )
            val rowHeight = maxOf(label.height, value.height)
            canvas?.run {
                withSave {
                    translate(contentLeft, y + (rowHeight - label.height) / 2f)
                    label.draw(this)
                }
                withSave {
                    translate(contentRight - valueWidth, y + (rowHeight - value.height) / 2f)
                    value.draw(this)
                }
            }
            y += rowHeight
            if (index != info.rows.lastIndex) y += dp(12f)
        }
        return y
    }

    private fun drawDivider(canvas: Canvas?, y: Float) {
        canvas?.drawPath(
            Path().apply {
                moveTo(cardLeft, y)
                lineTo(cardRight, y)
            },
            dividerPaint,
        )
    }

    /** Draws one line whose top is [top] and returns its height. */
    private fun drawLine(canvas: Canvas?, text: String, x: Float, top: Float, paint: Paint): Float {
        canvas?.drawText(text, x, top - paint.fontMetrics.ascent, paint)
        return paint.lineHeight()
    }

    private fun staticLayout(
        text: String,
        paint: TextPaint,
        width: Float,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
    ): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(1))
            .setAlignment(alignment)
            .setLineSpacing(0f, 1.2f)
            .setIncludePad(false)
            .build()

    private fun Paint.lineHeight(): Float = fontMetrics.descent - fontMetrics.ascent

    private fun Float.baselineFor(paint: Paint): Float =
        this - (paint.fontMetrics.ascent + paint.fontMetrics.descent) / 2f

    private fun textPaint(
        size: Float,
        typeface: Typeface,
        color: Int,
        align: Paint.Align = Paint.Align.LEFT,
    ) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        this.typeface = typeface
        textAlign = align
    }

    private fun font(resId: Int, fallbackStyle: Int): Typeface =
        runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull()
            ?: Typeface.create(Typeface.DEFAULT, fallbackStyle)

    private fun formatNumber(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
            decimalSeparator = '.'
        }
        return DecimalFormat("#,###", symbols).format(amount)
    }

    companion object {
        const val WIDTH = 1080
        private const val LOGO_ASPECT_RATIO = 143f / 41f
        private const val CENTS = "00"
        private val COLOR_GRAY_950 = android.graphics.Color.rgb(0x26, 0x26, 0x26)
        private val COLOR_GRAY_500 = android.graphics.Color.rgb(0x6D, 0x6D, 0x6D)
        private val COLOR_GRAY_200 = android.graphics.Color.rgb(0xD1, 0xD1, 0xD1)
        private val COLOR_PRIMARY_1 = android.graphics.Color.rgb(0x03, 0x86, 0xCD)
        private val COLOR_PRIMARY_8 = android.graphics.Color.rgb(0xF0, 0xF9, 0xFF)
        private val COLOR_CARD_BORDER = android.graphics.Color.rgb(0xEB, 0xEE, 0xF2)
    }
}
