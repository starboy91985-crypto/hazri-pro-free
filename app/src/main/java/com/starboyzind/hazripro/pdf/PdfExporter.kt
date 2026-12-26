package com.starboyzind.hazripro.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.compose.ui.graphics.toArgb
import com.starboyzind.hazripro.AppConfig
import com.starboyzind.hazripro.data.db.AttendanceEntity
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.domain.MonthlySummary
import com.starboyzind.hazripro.domain.SalaryCalculator
import com.starboyzind.hazripro.ui.theme.StatusColors
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object PdfExporter {

    private const val PAGE_WIDTH = 595   // A4 width in points
    private const val PAGE_HEIGHT = 842  // A4 height in points
    private const val MARGIN = 32f

    fun exportToStream(
        outputStream: OutputStream,
        yearMonth: YearMonth,
        workerName: String,
        records: List<AttendanceEntity>,
        summary: MonthlySummary
    ) {
        val document = PdfDocument()
        try {
            generatePages(document, yearMonth, workerName, records, summary)
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    fun exportToCacheFile(
        context: Context,
        yearMonth: YearMonth,
        workerName: String,
        records: List<AttendanceEntity>,
        summary: MonthlySummary
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "HazriPro_${yearMonth.year}_${"%02d".format(yearMonth.monthValue)}.pdf"
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            exportToStream(out, yearMonth, workerName, records, summary)
        }
        return file
    }

    private fun generatePages(
        document: PdfDocument,
        yearMonth: YearMonth,
        workerName: String,
        records: List<AttendanceEntity>,
        summary: MonthlySummary
    ) {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val headerBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val netPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15803D")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.8f
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val monthLabel = yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN

        // Branded Header
        canvas.drawText(AppConfig.APP_NAME, MARGIN, y + 16f, titlePaint)
        canvas.drawText(
            "By ${AppConfig.DEVELOPER_NAME}  •  $monthLabel",
            MARGIN,
            y + 31f,
            subtitlePaint
        )
        val rightWorker = "Worker: $workerName"
        val workerWidth = labelPaint.measureText(rightWorker)
        canvas.drawText(rightWorker, PAGE_WIDTH - MARGIN - workerWidth, y + 16f, labelPaint)
        y += 42f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
        y += 12f

        // Itemized Monthly Summary Card
        val summaryRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 84f)
        canvas.drawRoundRect(summaryRect, 8f, 8f, headerBoxPaint)

        val col1 = MARGIN + 12f
        val col2 = MARGIN + 195f
        val col3 = MARGIN + 375f

        canvas.drawText("Full Days (${summary.fullDayCount}): ₹${"%.2f".format(summary.fullDayPayTotal)}", col1, y + 20f, valuePaint)
        canvas.drawText("Half Days (${summary.halfDayCount}): ₹${"%.2f".format(summary.halfDayPayTotal)}", col2, y + 20f, valuePaint)
        canvas.drawText("Leaves: ${summary.leaveCount}", col3, y + 20f, valuePaint)

        val otHoursStr = SalaryCalculator.formatMinutesAsHours(summary.totalOtMinutes)
        canvas.drawText("OT ($otHoursStr): ₹${"%.2f".format(summary.otPayTotal)}", col1, y + 40f, valuePaint)
        canvas.drawText("Gross Pay: ₹${"%.2f".format(summary.grossPay)}", col2, y + 40f, valuePaint)
        canvas.drawText("Advance/Udhaar: -₹${"%.2f".format(summary.totalAdvances)}", col3, y + 40f, valuePaint)

        canvas.drawText("Net Payable Salary: ₹${"%.2f".format(summary.netPayable)}", col1, y + 66f, netPaint)
        y += 98f

        fun drawTableHeader(c: Canvas, startY: Float): Float {
            c.drawRect(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + 20f, headerBoxPaint)
            c.drawText("Date", MARGIN + 6f, startY + 13f, labelPaint)
            c.drawText("In / Out", MARGIN + 72f, startY + 13f, labelPaint)
            c.drawText("Status", MARGIN + 148f, startY + 13f, labelPaint)
            c.drawText("Hrs", MARGIN + 236f, startY + 13f, labelPaint)
            c.drawText("OT", MARGIN + 282f, startY + 13f, labelPaint)
            c.drawText("Day Pay", MARGIN + 328f, startY + 13f, labelPaint)
            c.drawText("Note", MARGIN + 394f, startY + 13f, labelPaint)
            return startY + 24f
        }

        y = drawTableHeader(canvas, y)
        val dateFmt = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH)

        for (rec in records) {
            if (y > PAGE_HEIGHT - MARGIN - 28f) {
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = MARGIN
                canvas.drawText("${AppConfig.APP_NAME} — $monthLabel (Page $pageNum)", MARGIN, y + 12f, subtitlePaint)
                y += 22f
                y = drawTableHeader(canvas, y)
            }

            val dateStr = LocalDate.ofEpochDay(rec.dateEpochDay).format(dateFmt)
            val status = AttendanceStatus.fromKey(rec.status)
            val inOut = if (status == AttendanceStatus.LEAVE) {
                "-- / --"
            } else {
                "${SalaryCalculator.formatTime(rec.inTimeMinutes)}-${SalaryCalculator.formatTime(rec.outTimeMinutes)}"
            }

            canvas.drawText(dateStr, MARGIN + 6f, y + 12f, valuePaint)
            canvas.drawText(inOut, MARGIN + 72f, y + 12f, valuePaint)

            // Status color badge
            badgePaint.color = StatusColors.colorFor(status).toArgb()
            val badgeRect = RectF(MARGIN + 148f, y + 2f, MARGIN + 228f, y + 15f)
            canvas.drawRoundRect(badgeRect, 4f, 4f, badgePaint)
            val shortStatus = when (status) {
                AttendanceStatus.FULL_DAY -> "FULL DAY"
                AttendanceStatus.HALF_DAY -> "HALF DAY"
                AttendanceStatus.OVERTIME_ONLY -> "OT ONLY"
                AttendanceStatus.FULL_DAY_OT -> "FULL + OT"
                AttendanceStatus.HALF_DAY_OT -> "HALF + OT"
                AttendanceStatus.LEAVE -> "LEAVE"
            }
            canvas.drawText(shortStatus, MARGIN + 153f, y + 11.5f, badgeTextPaint)

            canvas.drawText(SalaryCalculator.formatMinutesAsHours(rec.workedMinutes), MARGIN + 236f, y + 12f, valuePaint)
            canvas.drawText(SalaryCalculator.formatMinutesAsHours(rec.otMinutes), MARGIN + 282f, y + 12f, valuePaint)
            canvas.drawText("₹${"%.0f".format(rec.totalPay)}", MARGIN + 328f, y + 12f, valuePaint)

            val noteTrimmed = if (rec.note.length > 24) rec.note.take(22) + "…" else rec.note
            canvas.drawText(noteTrimmed, MARGIN + 394f, y + 12f, valuePaint)

            y += 19f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            y += 3f
        }

        document.finishPage(page)
    }
}
