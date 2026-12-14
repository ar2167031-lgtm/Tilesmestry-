package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.example.data.local.BillEntity
import com.example.data.local.BillLineItem
import com.example.data.local.UserEntity
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToLong

object PdfBillGenerator {

    fun generateBillPdf(
        context: Context,
        mason: UserEntity,
        bill: BillEntity
    ): File {
        val dir = File(context.cacheDir, "bills").apply { mkdirs() }
        val file = File(dir, "Bill_${bill.billNumber}.pdf")

        val pageWidth = 595 // A4 at 72 dpi
        val pageHeight = 842
        val margin = 36f

        val pdf = PdfDocument()
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdf.startPage(pageInfo)
        var canvas = page.canvas

        val teal = Color.parseColor("#0F766E")
        val dark = Color.parseColor("#0F172A")
        val muted = Color.parseColor("#475569")
        val lineCol = Color.parseColor("#CBD5E1")
        val lightBg = Color.parseColor("#F1F5F9")
        val danger = Color.parseColor("#DC2626")
        val success = Color.parseColor("#15803D")

        val headerBgPaint = Paint().apply { color = teal }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCFBF1")
            textSize = 11f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dark
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dark
            textSize = 11f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 10.5f
        }
        val rightBoldPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightTextPaint = Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }
        val borderPaint = Paint().apply {
            color = lineCol
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val fillRowPaint = Paint().apply { color = lightBg }

        // Header Box
        canvas.drawRect(margin, margin, pageWidth - margin, margin + 74f, headerBgPaint)
        canvas.drawText(mason.name, margin + 14f, margin + 28f, titlePaint)
        canvas.drawText("टाइल व ग्रेनाइट कार्य • Tile & Granite Contractor", margin + 14f, margin + 45f, subWhitePaint)
        canvas.drawText(
            "📞 ${mason.phone}" + if (mason.city.isNotBlank()) "  |  📍 ${mason.city}" else "",
            margin + 14f,
            margin + 61f,
            subWhitePaint
        )

        val rightHeader = Paint(titlePaint).apply {
            textAlign = Paint.Align.RIGHT
            textSize = 16f
        }
        val rightSub = Paint(subWhitePaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("BILL / रसीद", pageWidth - margin - 14f, margin + 28f, rightHeader)
        canvas.drawText("No: ${bill.billNumber}", pageWidth - margin - 14f, margin + 45f, rightSub)
        canvas.drawText("Date: ${bill.workDate}", pageWidth - margin - 14f, margin + 61f, rightSub)

        var y = margin + 96f

        // Customer Section
        canvas.drawText("ग्राहक विवरण (Customer Details):", margin, y, boldPaint)
        y += 16f
        canvas.drawText("नाम: ${bill.customerName}", margin, y, textPaint)
        y += 15f
        if (bill.customerPhone.isNotBlank()) {
            canvas.drawText("मोबाइल: ${bill.customerPhone}", margin, y, textPaint)
            y += 15f
        }
        if (bill.customerAddress.isNotBlank()) {
            canvas.drawText("पता: ${bill.customerAddress}", margin, y, textPaint)
            y += 15f
        }
        y += 10f

        // Table Header
        val colNo = margin + 6f
        val colDesc = margin + 32f
        val colQty = pageWidth - margin - 165f
        val colRate = pageWidth - margin - 90f
        val colAmt = pageWidth - margin - 8f

        fun drawTableHeader(c: Canvas, topY: Float) {
            c.drawRect(margin, topY, pageWidth - margin, topY + 24f, fillRowPaint)
            c.drawRect(margin, topY, pageWidth - margin, topY + 24f, borderPaint)
            c.drawText("#", colNo, topY + 16f, boldPaint)
            c.drawText("काम का विवरण (Work Item)", colDesc, topY + 16f, boldPaint)
            c.drawText("नाप / Qty", colQty, topY + 16f, rightBoldPaint)
            c.drawText("रेट (₹)", colRate, topY + 16f, rightBoldPaint)
            c.drawText("राशि (₹)", colAmt, topY + 16f, rightBoldPaint)
        }

        drawTableHeader(canvas, y)
        y += 24f

        val items = BillLineItem.listFromJson(bill.itemsJson)
        items.forEachIndexed { idx, item ->
            if (y > pageHeight - 150f) {
                pdf.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdf.startPage(pageInfo)
                canvas = page.canvas
                y = margin
                drawTableHeader(canvas, y)
                y += 24f
            }

            canvas.drawRect(margin, y, pageWidth - margin, y + 24f, borderPaint)
            canvas.drawText("${idx + 1}", colNo, y + 16f, textPaint)
            val desc = if (item.description.length > 34) item.description.take(32) + "…" else item.description
            canvas.drawText(desc, colDesc, y + 16f, textPaint)
            val qtyStr = if (item.qty % 1.0 == 0.0) item.qty.toInt().toString() else String.format("%.2f", item.qty)
            canvas.drawText("$qtyStr ${item.unit}", colQty, y + 16f, rightTextPaint)
            canvas.drawText("₹${item.rate.roundToLong()}", colRate, y + 16f, rightTextPaint)
            canvas.drawText("₹${item.amount.roundToLong()}", colAmt, y + 16f, rightBoldPaint)
            y += 24f
        }

        y += 20f
        val due = (bill.totalAmount - bill.paidAmount).coerceAtLeast(0.0)
        val sumX = pageWidth - margin

        canvas.drawText("उप-योग (Subtotal): ₹${bill.subtotal.roundToLong()}", sumX, y, rightTextPaint)
        y += 16f
        if (bill.discount > 0) {
            canvas.drawText("छूट (Discount): -₹${bill.discount.roundToLong()}", sumX, y, rightTextPaint)
            y += 16f
        }
        val totalBigPaint = Paint(rightBoldPaint).apply { textSize = 14f }
        canvas.drawText("कुल बिल (Total): ₹${bill.totalAmount.roundToLong()}", sumX, y, totalBigPaint)
        y += 18f

        val paidPaint = Paint(rightTextPaint).apply { color = success }
        canvas.drawText("जमा राशि (Paid): ₹${bill.paidAmount.roundToLong()}", sumX, y, paidPaint)
        y += 18f

        val duePaint = Paint(rightBoldPaint).apply {
            textSize = 14f
            color = if (due > 0) danger else success
        }
        canvas.drawText("बाकी राशि (Balance Due): ₹${due.roundToLong()}", sumX, y, duePaint)
        y += 24f

        if (bill.notes.isNotBlank()) {
            canvas.drawText("नोट: ${bill.notes}", margin, y, mutedPaint)
            y += 20f
        }

        y += 28f
        canvas.drawText("हस्ताक्षर (Signature): ${mason.name}", sumX, y, rightBoldPaint)

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun getShareUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun viewPdf(context: Context, file: File) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "PDF बिल खोलें / Open PDF"))
        }.onFailure {
            sharePdf(context, file)
        }
    }

    fun sharePdf(context: Context, file: File) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "PDF बिल भेजें / Share PDF"))
    }

    fun shareBillOnWhatsApp(context: Context, mason: UserEntity, bill: BillEntity) {
        val items = BillLineItem.listFromJson(bill.itemsJson)
        val due = (bill.totalAmount - bill.paidAmount).coerceAtLeast(0.0)
        val text = buildString {
            appendLine("*${mason.name} - काम का बिल (${bill.billNumber})*")
            appendLine("ग्राहक: ${bill.customerName}")
            appendLine("तारीख: ${bill.workDate}")
            appendLine("----------------")
            items.forEach {
                val q = if (it.qty % 1.0 == 0.0) it.qty.toInt().toString() else String.format("%.2f", it.qty)
                appendLine("• ${it.description}: $q ${it.unit} × ₹${it.rate.roundToLong()} = ₹${it.amount.roundToLong()}")
            }
            appendLine("----------------")
            appendLine("कुल बिल: ₹${bill.totalAmount.roundToLong()}")
            appendLine("जमा: ₹${bill.paidAmount.roundToLong()}")
            appendLine("*बाकी राशि: ₹${due.roundToLong()}*")
        }
        val cleanPhone = bill.customerPhone.filter { it.isDigit() }.takeLast(10)
        val url = if (cleanPhone.length == 10) {
            "https://wa.me/91$cleanPhone?text=${Uri.encode(text)}"
        } else {
            "https://wa.me/?text=${Uri.encode(text)}"
        }
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun printBillHtml(context: Context, mason: UserEntity, bill: BillEntity) {
        val items = BillLineItem.listFromJson(bill.itemsJson)
        val due = (bill.totalAmount - bill.paidAmount).coerceAtLeast(0.0)
        val rows = items.mapIndexed { idx, it ->
            "<tr><td>${idx + 1}</td><td>${escHtml(it.description)}</td><td style='text-align:right'>${it.qty} ${escHtml(it.unit)}</td><td style='text-align:right'>₹${it.rate.roundToLong()}</td><td style='text-align:right'>₹${it.amount.roundToLong()}</td></tr>"
        }.joinToString("")
        val html = """
            <html><body style="font-family:sans-serif;padding:24px;">
            <h2 style="color:#0F766E;margin:0;">${escHtml(mason.name)}</h2>
            <div>📞 ${escHtml(mason.phone)} • ${escHtml(mason.city)}</div>
            <hr/>
            <div><b>Bill No:</b> ${escHtml(bill.billNumber)} | <b>Date:</b> ${escHtml(bill.workDate)}</div>
            <div><b>ग्राहक:</b> ${escHtml(bill.customerName)} (${escHtml(bill.customerPhone)})</div>
            <table border="1" cellspacing="0" cellpadding="6" style="width:100%;border-collapse:collapse;margin-top:12px;">
            <tr style="background:#F1F5F9;"><th>#</th><th>काम</th><th>नाप</th><th>रेट</th><th>राशि</th></tr>
            $rows
            </table>
            <h3 style="text-align:right;">कुल: ₹${bill.totalAmount.roundToLong()} | जमा: ₹${bill.paidAmount.roundToLong()} | बाकी: ₹${due.roundToLong()}</h3>
            </body></html>
        """.trimIndent()
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val adapter = webView.createPrintDocumentAdapter("Bill_${bill.billNumber}")
                pm.print("TileMistri_Bill_${bill.billNumber}", adapter, null)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escHtml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
