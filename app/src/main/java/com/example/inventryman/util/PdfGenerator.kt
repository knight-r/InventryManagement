package com.example.inventryman.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.inventryman.data.model.BillWithItems
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    private const val PAGE_WIDTH = 595   // A4 points
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f
    private const val LINE_HEIGHT = 20f

    fun generateBillPdf(
        context: Context,
        billWithItems: BillWithItems,
        language: BillLanguage = BillLanguage.ENGLISH
    ): Uri {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        drawBill(page.canvas, billWithItems, language)
        document.finishPage(page)

        val file = File(context.cacheDir, "bill_${billWithItems.bill.id}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }

    private fun drawBill(canvas: Canvas, bwi: BillWithItems, language: BillLanguage) {
        val bill = bwi.bill
        val labels = HospitalInfo.labels(language)
        val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(bill.date))

        val boldPaint  = Paint().apply { color = Color.BLACK; textSize = 13f; isFakeBoldText = true; isAntiAlias = true }
        val titlePaint = Paint().apply { color = Color.BLACK; textSize = 20f; isFakeBoldText = true; isAntiAlias = true }
        val bodyPaint  = Paint().apply { color = Color.BLACK; textSize = 11f; isAntiAlias = true }
        val smallPaint = Paint().apply { color = Color.DKGRAY; textSize = 10f; isAntiAlias = true }
        val linePaint  = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        val contentWidth = PAGE_WIDTH - 2 * MARGIN
        var y = MARGIN + 24f

        // ── Hospital header ──────────────────────────────────────────────
        titlePaint.textAlign = Paint.Align.CENTER
        canvas.drawText(HospitalInfo.name(language), PAGE_WIDTH / 2f, y, titlePaint)
        y += LINE_HEIGHT + 4f

        smallPaint.textAlign = Paint.Align.CENTER
        // address may be long — split at comma after "Pump)" for two lines
        val address = HospitalInfo.address(language)
        val splitIdx = address.indexOf("),") + 1
        if (splitIdx > 0 && splitIdx < address.length) {
            canvas.drawText(address.substring(0, splitIdx).trim(), PAGE_WIDTH / 2f, y, smallPaint); y += LINE_HEIGHT
            canvas.drawText(address.substring(splitIdx).trim(), PAGE_WIDTH / 2f, y, smallPaint); y += LINE_HEIGHT
        } else {
            canvas.drawText(address, PAGE_WIDTH / 2f, y, smallPaint); y += LINE_HEIGHT
        }

        y += 6f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint); y += 10f

        // Bill title + number + date
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(labels.hospitalBill, PAGE_WIDTH / 2f, y, boldPaint); y += LINE_HEIGHT

        smallPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(bill.billNumber, PAGE_WIDTH / 2f, y, smallPaint); y += LINE_HEIGHT
        canvas.drawText(dateStr, PAGE_WIDTH / 2f, y, smallPaint); y += LINE_HEIGHT + 4f

        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint); y += 12f

        // ── Patient info ─────────────────────────────────────────────────
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(labels.patientInfo, MARGIN, y, boldPaint); y += LINE_HEIGHT + 2f

        bodyPaint.textAlign = Paint.Align.LEFT
        fun infoRow(label: String, value: String) {
            canvas.drawText("$label: $value", MARGIN, y, bodyPaint); y += LINE_HEIGHT
        }
        infoRow(labels.name, bill.patientName)
        if (bill.patientPhone.isNotBlank()) infoRow(labels.phone, bill.patientPhone)
        if (bill.doctorName.isNotBlank()) infoRow(labels.doctor, "Dr. ${bill.doctorName}")
        if (bill.wardRoom.isNotBlank()) infoRow(labels.wardRoom, bill.wardRoom)

        y += 4f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint); y += 12f

        // ── Medicine table ───────────────────────────────────────────────
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(labels.medicines, MARGIN, y, boldPaint); y += LINE_HEIGHT + 4f

        val col = floatArrayOf(
            MARGIN,
            MARGIN + contentWidth * 0.35f,
            MARGIN + contentWidth * 0.52f,
            MARGIN + contentWidth * 0.69f,
            MARGIN + contentWidth * 0.82f
        )

        // Table header row
        smallPaint.textAlign = Paint.Align.LEFT
        arrayOf(labels.medicine, labels.qty, labels.price, labels.disc, labels.total)
            .forEachIndexed { i, text -> canvas.drawText(text, col[i], y, smallPaint) }
        y += 4f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint); y += 12f

        // Item rows
        bwi.items.forEach { item ->
            bodyPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(item.medicineName.take(22), col[0], y, bodyPaint)
            canvas.drawText("${item.quantity}",                    col[1], y, bodyPaint)
            canvas.drawText(currency.format(item.unitPrice),       col[2], y, bodyPaint)
            canvas.drawText("${item.discount.toInt()}%",           col[3], y, bodyPaint)
            canvas.drawText(currency.format(item.itemTotal),       col[4], y, bodyPaint)
            y += LINE_HEIGHT
        }

        y += 4f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint); y += 12f

        // ── Totals ───────────────────────────────────────────────────────
        val rightEdge = PAGE_WIDTH - MARGIN
        val totalsLeft = MARGIN + contentWidth * 0.50f

        fun totalRow(label: String, value: String, bold: Boolean = false) {
            val p = if (bold) boldPaint else bodyPaint
            p.textAlign = Paint.Align.LEFT
            canvas.drawText(label, totalsLeft, y, p)
            p.textAlign = Paint.Align.RIGHT
            canvas.drawText(value, rightEdge, y, p)
        }

        totalRow(labels.medicineTotal, currency.format(bill.subtotal))
        y += LINE_HEIGHT
        if (bill.discountTotal > 0) {
            totalRow(labels.discount, "- ${currency.format(bill.discountTotal)}")
            y += LINE_HEIGHT
        }

        // Service charges (non-zero only)
        listOf(
            labels.consultationCharge to bill.consultationCharge,
            labels.bloodTestCharge    to bill.bloodTestCharge,
            labels.bedCharge          to bill.bedCharge,
            labels.nursingCharge      to bill.nursingCharge,
            labels.surgeryCharge      to bill.surgeryCharge
        ).filter { it.second > 0.0 }.forEach { (label, amount) ->
            totalRow(label, currency.format(amount))
            y += LINE_HEIGHT
        }

        canvas.drawLine(totalsLeft, y, rightEdge, y, linePaint)
        y += 8f
        totalRow(labels.grandTotal, currency.format(bill.grandTotal), bold = true)
        y += 28f

        // ── Footer ───────────────────────────────────────────────────────
        smallPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(labels.thankYou, PAGE_WIDTH / 2f, y, smallPaint)
    }
}
