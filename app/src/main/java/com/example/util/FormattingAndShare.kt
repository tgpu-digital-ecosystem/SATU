package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.*
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.URLEncoder
import java.math.RoundingMode
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private const val LRI = "\u2066"
    private const val PDI = "\u2069"

    private fun myrNumberFormat(): NumberFormat =
        NumberFormat.getNumberInstance(Locale("en", "MY")).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 2
            roundingMode = RoundingMode.HALF_UP
        }

    /** Formats RM currency safely and isolates LTR direction so values never flip inside Arabic RTL sentences. */
    fun money(amount: Double, isolateLtr: Boolean = true): String {
        val safe = if (amount.isFinite()) amount else 0.0
        val sign = if (safe < 0) "-" else ""
        val formatted = "${sign}RM ${myrNumberFormat().format(kotlin.math.abs(safe))}"
        return if (isolateLtr) "$LRI$formatted$PDI" else formatted
    }

    fun todayLabel(lang: AppLanguage = AppLanguage.MS): String =
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag(lang.bcp47)).format(Date())

    fun dateTimeLabel(millis: Long, lang: AppLanguage = AppLanguage.MS): String {
        if (millis <= 0L) return "—"
        return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag(lang.bcp47)).format(Date(millis))
    }

    fun invoiceCode(invoice: Invoice): String = invoice.displayCode()
    fun refInvoiceCode(invoiceId: Long): String = "INV-${invoiceId.toString().padStart(4, '0')}"

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

object DocumentExporter {

    private fun resolveTypeface(context: Context, text: String, lang: AppLanguage, bold: Boolean): Typeface {
        val hasArabic = lang == AppLanguage.AR || text.any {
            it.code in 0x0600..0x06FF || it.code in 0xFB50..0xFDFF || it.code in 0xFE70..0xFEFF
        }
        val hasTamil = lang == AppLanguage.TA || text.any { it.code in 0x0B80..0x0BFF }
        val hasCjk = lang == AppLanguage.ZH || text.any { it.code in 0x4E00..0x9FFF }
        val resId = when {
            hasArabic -> if (bold) R.font.noto_kufi_arabic_bold else R.font.noto_kufi_arabic_regular
            hasTamil -> if (bold) R.font.noto_sans_tamil_bold else R.font.noto_sans_tamil_regular
            hasCjk -> if (bold) R.font.noto_sans_sc_bold else R.font.noto_sans_sc_regular
            else -> if (bold) R.font.outfit_bold else R.font.plus_jakarta_sans_regular
        }
        return runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull()
            ?: Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun drawShapedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        paint: TextPaint,
        isRtl: Boolean,
        alignEnd: Boolean = false
    ): Float {
        // ALIGN_NORMAL follows paragraph direction; explicit bidi heuristics prevent
        // Arabic content from defaulting to a Latin paragraph direction.
        val alignment = if (alignEnd) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(40))
            .setAlignment(alignment)
            .setTextDirection(if (isRtl) TextDirectionHeuristics.FIRSTSTRONG_RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR)
            .setIncludePad(true)
            .setLineSpacing(2f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    fun buildShareText(invoice: Invoice, profile: BusinessProfile, lang: AppLanguage): String {
        val code = invoice.displayCode()
        val header = buildString {
            append(profile.business.ifBlank { "SATU" })
            if (profile.phone.isNotBlank()) append("\n${profile.phone}")
            if (profile.ssmNumber.isNotBlank()) append("\nSSM: ${profile.ssmNumber}")
        }
        val itemsText = invoice.resolvedItems().mapIndexed { idx, item ->
            "${idx + 1}. ${item.description.ifBlank { SatuStrings.get("docs_item", lang) }} — ${trimQty(item.qty)} × ${Formatters.money(item.unitPrice)} = ${Formatters.money(MoneyMath.toDouble(MoneyMath.lineTotal(item.qty, item.unitPrice)))}"
        }.joinToString("\n")
        val docTitle = invoice.documentType.label(lang)
        val payMethod = invoice.paymentMethod.ifBlank { profile.payment.ifBlank { "—" } }
        val disclaimer = SatuStrings.get("doc_disclaimer", lang)
        val custLbl = SatuStrings.get("docs_customer", lang)
        val dateLbl = SatuStrings.get("docs_date_label", lang)
        return if (invoice.isPaid) {
            "$header\nSATU $docTitle $code\nRef: ${Formatters.refInvoiceCode(invoice.id)}\n$custLbl: ${invoice.customer}\n$itemsText\n${SatuStrings.get("docs_paid_label", lang)}: ${Formatters.money(invoice.amount)}\n$dateLbl: ${invoice.paidDate.ifBlank { invoice.date }}\n$disclaimer"
        } else {
            "$header\nSATU $docTitle $code\n$custLbl: ${invoice.customer}\n$itemsText\n${SatuStrings.get("docs_discount", lang)}: ${Formatters.money(invoice.discount)}\n${SatuStrings.get("docs_delivery", lang)}: ${Formatters.money(invoice.delivery)}\n${SatuStrings.get("docs_balance", lang)}: ${Formatters.money(invoice.balanceDue)}\n${SatuStrings.get("docs_pay_method", lang)}: $payMethod\n$disclaimer"
        }
    }

    private fun trimQty(qty: Double): String =
        if (qty % 1.0 == 0.0) qty.toInt().toString() else String.format(Locale.US, "%.2f", qty)

    fun createInvoicePdf(context: Context, invoice: Invoice, profile: BusinessProfile, lang: AppLanguage): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "${invoice.displayCode()}.pdf")
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        val isRtl = lang.isRtl

        val allTextSample = "${profile.business} ${invoice.customer} ${invoice.resolvedItems().joinToString(" ") { it.description }} ${SatuStrings.get("doc_disclaimer", lang)}"
        val boldTf = resolveTypeface(context, allTextSample, lang, bold = true)
        val regTf = resolveTypeface(context, allTextSample, lang, bold = false)

        val emerald = Color.rgb(11, 93, 59)
        val champagne = Color.rgb(197, 160, 89)
        val ink = Color.rgb(20, 31, 26)
        val muted = Color.rgb(90, 104, 97)

        val barPaint = Paint().apply { color = emerald }
        canvas.drawRect(0f, 0f, 595f, 16f, barPaint)
        barPaint.color = champagne
        canvas.drawRect(0f, 16f, 595f, 20f, barPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald; textSize = 22f; typeface = boldTf }
        val headPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textSize = 14f; typeface = boldTf }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textSize = 11.5f; typeface = regTf }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = muted; textSize = 9.5f; typeface = regTf }
        val totalPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald; textSize = 15f; typeface = boldTf }
        val linePaint = Paint().apply { color = Color.rgb(225, 229, 223); strokeWidth = 1.2f }

        var y = 44f
        y += drawShapedText(canvas, profile.business.ifBlank { "SATU" }, 44f, y, 507, titlePaint, isRtl) + 4f
        val docLabel = "${invoice.documentType.label(lang)}  ${invoice.displayCode()}"
        y += drawShapedText(canvas, docLabel, 44f, y, 507, headPaint, isRtl) + 4f
        if (profile.owner.isNotBlank()) y += drawShapedText(canvas, profile.owner, 44f, y, 507, mutedPaint, isRtl)
        if (profile.phone.isNotBlank()) y += drawShapedText(canvas, profile.phone, 44f, y, 507, mutedPaint, isRtl)
        if (profile.ssmNumber.isNotBlank()) y += drawShapedText(canvas, "SSM: ${profile.ssmNumber}", 44f, y, 507, mutedPaint, isRtl)

        y += 10f; canvas.drawLine(44f, y, 551f, y, linePaint); y += 14f
        y += drawShapedText(canvas, "${SatuStrings.get("docs_customer", lang)}: ${invoice.customer}", 44f, y, 507, bodyPaint, isRtl)
        if (invoice.phone.isNotBlank()) y += drawShapedText(canvas, "${SatuStrings.get("notes_phone_field", lang)}: ${invoice.phone}", 44f, y, 507, bodyPaint, isRtl)
        y += drawShapedText(canvas, "${SatuStrings.get("docs_date_label", lang)}: ${invoice.date}", 44f, y, 507, bodyPaint, isRtl)
        y += 10f

        val tblBg = Paint().apply { color = Color.rgb(233, 243, 238) }
        canvas.drawRect(44f, y, 551f, y + 26f, tblBg)
        drawShapedText(canvas, SatuStrings.get("docs_item", lang), 52f, y + 3f, 280, headPaint.apply { textSize = 11f }, isRtl)
        drawShapedText(canvas, SatuStrings.get("docs_qty", lang), 340f, y + 3f, 70, headPaint, false)
        drawShapedText(canvas, SatuStrings.get("docs_price", lang), 420f, y + 3f, 120, headPaint, false, alignEnd = true)
        y += 32f

        var overflow = false
        invoice.resolvedItems().forEach { item ->
            if (y > 700f) { overflow = true; return@forEach }
            val h = drawShapedText(canvas, item.description.ifBlank { SatuStrings.get("docs_item", lang) }, 52f, y, 280, bodyPaint, isRtl)
            drawShapedText(canvas, trimQty(item.qty), 340f, y, 70, bodyPaint, false)
            drawShapedText(canvas, Formatters.money(MoneyMath.toDouble(MoneyMath.lineTotal(item.qty, item.unitPrice)), isolateLtr = false), 420f, y, 120, bodyPaint, false, alignEnd = true)
            y += h.coerceAtLeast(18f) + 6f
            canvas.drawLine(44f, y - 3f, 551f, y - 3f, linePaint)
        }

        y += 14f
        if (invoice.discount > 0.0) {
            y += drawShapedText(canvas, "${SatuStrings.get("docs_discount", lang)}: -${Formatters.money(invoice.discount, false)}", 260f, y, 290, mutedPaint, isRtl)
        }
        if (invoice.delivery > 0.0) {
            y += drawShapedText(canvas, "${SatuStrings.get("docs_delivery", lang)}: +${Formatters.money(invoice.delivery, false)}", 260f, y, 290, mutedPaint, isRtl)
        }
        val totalLbl = if (invoice.isPaid) SatuStrings.get("docs_paid_label", lang) else invoice.documentType.label(lang)
        y += drawShapedText(canvas, "$totalLbl: ${Formatters.money(invoice.amount, false)}", 44f, y + 6f, 507, totalPaint, isRtl) + 10f
        if (!invoice.isPaid && invoice.balanceDue > 0.0) {
            y += drawShapedText(canvas, "${SatuStrings.get("docs_balance", lang)}: ${Formatters.money(invoice.balanceDue, false)}", 44f, y, 507, bodyPaint, isRtl) + 8f
        }
        val payInfo = invoice.paymentMethod.ifBlank { profile.payment }
        if (!invoice.isPaid && payInfo.isNotBlank()) {
            y += drawShapedText(canvas, "${SatuStrings.get("docs_pay_method", lang)}: $payInfo", 44f, y, 507, mutedPaint, isRtl)
        }
        val footerHeight = drawShapedText(canvas, SatuStrings.get("doc_disclaimer", lang), 44f, 796f, 507, mutedPaint, isRtl)
        pdf.finishPage(page)
        // Do not silently issue a financial document that dropped line items or overlaps its totals.
        if (overflow || y > 780f || footerHeight > 40f) {
            pdf.close()
            throw java.io.IOException("Complete PDF exceeds the current one-page layout.")
        }
        try {
            FileOutputStream(file).use { pdf.writeTo(it) }
        } finally {
            pdf.close()
        }
        return file
    }

    fun exportPromoCardImage(
        context: Context,
        title: String,
        subtitle: String,
        priceText: String,
        businessName: String,
        phone: String,
        lang: AppLanguage,
        bgColorInt: Int,
        accentColorInt: Int,
        textColorInt: Int,
        asJpeg: Boolean = false
    ): File {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val ext = if (asJpeg) "jpg" else "png"
        val file = File(dir, "SATU-promo-${System.currentTimeMillis()}.$ext")
        val bmp = Bitmap.createBitmap(1080, 1080, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(bgColorInt)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColorInt
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        canvas.drawRoundRect(RectF(48f, 48f, 1032f, 1032f), 44f, 44f, borderPaint)

        val sample = "$title $subtitle $priceText $businessName"
        val boldTf = resolveTypeface(context, sample, lang, bold = true)
        val regTf = resolveTypeface(context, sample, lang, bold = false)
        val isRtl = lang.isRtl

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColorInt; textSize = 36f; typeface = boldTf }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = textColorInt; textSize = 72f; typeface = boldTf }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = textColorInt; textSize = 42f; typeface = regTf }
        val priceBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColorInt }
        val pricePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColorInt; textSize = 56f; typeface = boldTf }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = textColorInt; textSize = 32f; typeface = regTf }

        drawShapedText(canvas, businessName.ifBlank { "SATU" }, 104f, 120f, 872, brandPaint, isRtl)
        val th = drawShapedText(canvas, title, 104f, 300f, 872, titlePaint, isRtl)
        drawShapedText(canvas, subtitle, 104f, 320f + th, 872, subPaint, isRtl)
        if (priceText.isNotBlank()) {
            canvas.drawRoundRect(RectF(104f, 600f, 640f, 730f), 28f, 28f, priceBg)
            drawShapedText(canvas, priceText, 134f, 622f, 480, pricePaint, isRtl)
        }
        if (phone.isNotBlank()) {
            drawShapedText(canvas, "WhatsApp: $phone", 104f, 850f, 872, footerPaint, isRtl)
        }
        drawShapedText(canvas, "SATU · ${SatuStrings.get("tagline", lang)}", 104f, 920f, 872, brandPaint.apply { textSize = 24f }, isRtl)

        FileOutputStream(file).use { out ->
            bmp.compress(if (asJpeg) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG, 92, out)
        }
        bmp.recycle()
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, file.name))
    }

    fun sharePdf(context: Context, file: File) = shareFile(context, file, "application/pdf")

    fun shareViaWhatsApp(context: Context, text: String, phoneDigitsOnly: String = "") {
        val encoded = URLEncoder.encode(text, "UTF-8")
        val cleanedPhone = phoneDigitsOnly.replace(Regex("[^\\d]"), "")
        val url = if (cleanedPhone.isNotBlank()) "https://wa.me/$cleanedPhone?text=$encoded" else "https://wa.me/?text=$encoded"
        openUrl(context, url)
    }

    fun printPdf(context: Context, file: File) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?, callback: LayoutResultCallback?, extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) { callback?.onLayoutCancelled(); return }
                callback?.onLayoutFinished(
                    PrintDocumentInfo.Builder(file.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1).build(), true,
                )
            }
            override fun onWrite(
                pages: Array<out PageRange>?, destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?, callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination!!.fileDescriptor).use { output -> input.copyTo(output) }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(file.name, adapter, PrintAttributes.Builder().build())
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun openUrl(context: Context, url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }
}
