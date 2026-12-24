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
import androidx.core.content.FileProvider
import com.example.data.AppLanguage
import com.example.data.BusinessProfile
import com.example.data.DocumentType
import com.example.data.Invoice
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val myrFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(Locale("ms", "MY")).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 2
        }

    fun money(amount: Double): String {
        val safe = if (amount.isFinite()) amount else 0.0
        return myrFormat.format(safe)
    }

    fun todayLabel(): String =
        SimpleDateFormat("dd MMM yyyy", Locale("ms", "MY")).format(Date())

    fun dateTimeLabel(millis: Long): String {
        if (millis <= 0L) return "—"
        return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("ms", "MY")).format(Date(millis))
    }

    fun invoiceCode(invoice: Invoice): String = invoice.displayCode()

    fun refInvoiceCode(invoiceId: Long): String =
        "INV-${invoiceId.toString().padStart(4, '0')}"

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

object DocumentExporter {

    fun buildShareText(invoice: Invoice, profile: BusinessProfile, lang: AppLanguage): String {
        val code = invoice.displayCode()
        val header = buildString {
            append(profile.business.ifBlank { "SATU" })
            if (profile.phone.isNotBlank()) append("\n${profile.phone}")
            if (profile.ssmNumber.isNotBlank()) append("\nSSM: ${profile.ssmNumber}")
        }
        val itemsText = invoice.resolvedItems().mapIndexed { idx, item ->
            "${idx + 1}. ${item.description.ifBlank { "Item" }} — ${trimQty(item.qty)} × ${Formatters.money(item.unitPrice)} = ${Formatters.money(item.qty * item.unitPrice)}"
        }.joinToString("\n")
        val docTitle = invoice.documentType.label(lang)
        val payMethod = invoice.paymentMethod.ifBlank { profile.payment.ifBlank { "—" } }
        val footerDisclaimer = when (lang) {
            AppLanguage.MS -> "Dokumen biasa dijana dengan SATU · Bukan e-Invois LHDN."
            AppLanguage.EN -> "Ordinary document generated with SATU · Not an LHDN-validated e-Invoice."
            AppLanguage.AR -> "مستند عادي أُنشئ باستخدام SATU · ليس فاتورة إلكترونية معتمدة."
        }
        return if (invoice.isPaid) {
            "$header\nSATU $docTitle $code\nRef: ${Formatters.refInvoiceCode(invoice.id)}\n${customerLbl(lang)}: ${invoice.customer}\n$itemsText\n${paidLbl(lang)}: ${Formatters.money(invoice.amount)}\n${dateLbl(lang)}: ${invoice.paidDate.ifBlank { invoice.date }}\n$footerDisclaimer"
        } else {
            val dueLine = if (invoice.dueDate.isNotBlank()) "\nDue: ${invoice.dueDate}" else ""
            "$header\nSATU $docTitle $code\n${customerLbl(lang)}: ${invoice.customer}\n$itemsText\nDiscount: ${Formatters.money(invoice.discount)}\nDelivery: ${Formatters.money(invoice.delivery)}\nTotal: ${Formatters.money(invoice.amount)}\nBalance Due: ${Formatters.money(invoice.balanceDue)}\nPayment: $payMethod$dueLine\n$footerDisclaimer"
        }
    }

    private fun customerLbl(lang: AppLanguage) = when (lang) {
        AppLanguage.MS -> "Pelanggan"; AppLanguage.EN -> "Customer"; AppLanguage.AR -> "العميل"
    }

    private fun paidLbl(lang: AppLanguage) = when (lang) {
        AppLanguage.MS -> "Jumlah dibayar"; AppLanguage.EN -> "Amount paid"; AppLanguage.AR -> "المبلغ المدفوع"
    }

    private fun dateLbl(lang: AppLanguage) = when (lang) {
        AppLanguage.MS -> "Tarikh"; AppLanguage.EN -> "Date"; AppLanguage.AR -> "التاريخ"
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

        val emerald = Color.rgb(11, 93, 59)
        val gold = Color.rgb(199, 154, 43)
        val ink = Color.rgb(23, 34, 28)
        val muted = Color.rgb(100, 115, 106)
        val linePaint = Paint().apply { color = Color.rgb(220, 228, 222); strokeWidth = 1.2f }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald; textSize = 24f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink; textSize = 15f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textSize = 11.5f }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = muted; textSize = 10f }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald; textSize = 15f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val barPaint = Paint().apply { color = emerald }
        canvas.drawRect(0f, 0f, 595f, 14f, barPaint)
        barPaint.color = gold
        canvas.drawRect(0f, 14f, 595f, 18f, barPaint)

        var y = 60f
        canvas.drawText(profile.business.ifBlank { "SATU" }, 44f, y, titlePaint); y += 24f
        val docLabel = when (invoice.documentType) {
            DocumentType.QUOTATION -> "QUOTATION"
            DocumentType.RECEIPT -> "RECEIPT"
            DocumentType.INVOICE -> if (invoice.isPaid) "RECEIPT" else "INVOICE"
        }
        canvas.drawText("$docLabel  ${invoice.displayCode()}", 44f, y, headPaint); y += 18f
        if (profile.owner.isNotBlank()) { canvas.drawText(profile.owner, 44f, y, mutedPaint); y += 14f }
        if (profile.phone.isNotBlank()) { canvas.drawText(profile.phone, 44f, y, mutedPaint); y += 14f }
        if (profile.ssmNumber.isNotBlank()) { canvas.drawText("SSM: ${profile.ssmNumber}", 44f, y, mutedPaint); y += 14f }

        y += 8f; canvas.drawLine(44f, y, 551f, y, linePaint); y += 22f
        canvas.drawText("Customer: ${invoice.customer}", 44f, y, bodyPaint); y += 16f
        if (invoice.phone.isNotBlank()) { canvas.drawText("Tel: ${invoice.phone}", 44f, y, bodyPaint); y += 16f }
        canvas.drawText("Date: ${invoice.date}", 44f, y, bodyPaint); y += 16f
        if (!invoice.isPaid && invoice.dueDate.isNotBlank()) { canvas.drawText("Due: ${invoice.dueDate}", 44f, y, bodyPaint); y += 16f }
        y += 8f

        val tblBg = Paint().apply { color = Color.rgb(231, 243, 236) }
        canvas.drawRect(44f, y - 14f, 551f, y + 8f, tblBg)
        canvas.drawText("Item", 52f, y, headPaint.apply { textSize = 11.5f })
        canvas.drawText("Qty", 360f, y, headPaint)
        canvas.drawText("Total", 445f, y, headPaint)
        y += 24f

        invoice.resolvedItems().forEach { item ->
            if (y > 720f) return@forEach
            canvas.drawText(item.description.ifBlank { "Item" }.take(46), 52f, y, bodyPaint)
            canvas.drawText(trimQty(item.qty), 362f, y, bodyPaint)
            canvas.drawText(Formatters.money(item.qty * item.unitPrice), 445f, y, bodyPaint)
            y += 19f
            canvas.drawLine(44f, y - 7f, 551f, y - 7f, linePaint)
        }

        y += 10f
        if (invoice.discount > 0.0) { canvas.drawText("Discount: -${Formatters.money(invoice.discount)}", 360f, y, mutedPaint); y += 15f }
        if (invoice.delivery > 0.0) { canvas.drawText("Delivery: +${Formatters.money(invoice.delivery)}", 360f, y, mutedPaint); y += 15f }
        val totalLbl = if (invoice.isPaid) "PAID" else "TOTAL"
        canvas.drawText("$totalLbl: ${Formatters.money(invoice.amount)}", 340f, y + 8f, boldPaint); y += 30f
        if (!invoice.isPaid && invoice.balanceDue > 0.0) {
            canvas.drawText("Balance due: ${Formatters.money(invoice.balanceDue)}", 340f, y, mutedPaint); y += 20f
        }
        if (invoice.isPaid) {
            val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald; style = Paint.Style.STROKE; strokeWidth = 2.5f }
            canvas.drawRoundRect(44f, y - 22f, 235f, y + 12f, 8f, 8f, stampPaint)
            canvas.drawText("✓ PAYMENT RECEIVED", 58f, y, boldPaint.apply { textSize = 12f })
            y += 30f
        }
        val payInfo = invoice.paymentMethod.ifBlank { profile.payment }
        if (!invoice.isPaid && payInfo.isNotBlank()) { canvas.drawText("Payment: $payInfo", 44f, y, mutedPaint) }
        canvas.drawText("Ordinary document generated with SATU by TGPU — Not an LHDN-validated e-Invoice.", 44f, 804f, mutedPaint)

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun exportPromoCardImage(
        context: Context,
        title: String,
        subtitle: String,
        priceText: String,
        businessName: String,
        phone: String,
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

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColorInt; textSize = 36f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorInt; textSize = 78f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColorInt; textSize = 44f }
        val priceBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColorInt }
        val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColorInt; textSize = 62f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColorInt; textSize = 34f }

        canvas.drawText(businessName.ifBlank { "SATU" }, 104f, 160f, brandPaint)
        canvas.drawText(title.take(22), 104f, 380f, titlePaint)
        canvas.drawText(subtitle.take(36), 104f, 470f, subPaint)
        if (priceText.isNotBlank()) {
            canvas.drawRoundRect(RectF(104f, 560f, 620f, 690f), 28f, 28f, priceBg)
            canvas.drawText(priceText.take(18), 146f, 646f, pricePaint)
        }
        if (phone.isNotBlank()) {
            canvas.drawText("WhatsApp: $phone", 104f, 890f, footerPaint)
        }
        canvas.drawText("SATU · Bisnes kecil. Impian besar.", 104f, 960f, brandPaint.apply { textSize = 28f })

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
        val url = if (cleanedPhone.isNotBlank()) {
            "https://wa.me/$cleanedPhone?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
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
                        .setPageCount(1).build(), true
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
