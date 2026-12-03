package io.appfactory.debtthaw.platform

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.engine.ExportFormatter
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import java.io.File
import java.io.FileOutputStream

private data class PdfPaints(val title: Paint, val accent: Paint, val body: Paint, val line: Paint)

private data class PdfPageSpec(val pageIndex: Int, val totalPages: Int, val rowsPerPage: Int)

class PdfScheduleExporter(private val context: Context) {
    fun exportSchedulePdf(schedule: PayoffSchedule): Result<File> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val pdfFile = File(exportDir, "debtthaw_schedule_${schedule.strategy.name.lowercase()}.pdf")
        val document = PdfDocument()
        val paints = createPdfPaints()
        val localized = AppLocaleManager.wrapContext(context)
        val rowsPerPage = 42
        val totalPages = maxOf(1, (schedule.monthlyRows.size + rowsPerPage - 1) / rowsPerPage)

        for (pageIndex in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
            val page = document.startPage(pageInfo)
            drawPdfPage(
                canvas = page.canvas,
                localized = localized,
                schedule = schedule,
                paints = paints,
                pageSpec = PdfPageSpec(pageIndex, totalPages, rowsPerPage),
            )
            document.finishPage(page)
        }

        FileOutputStream(pdfFile).use { out -> document.writeTo(out) }
        document.close()
        pdfFile
    }

    private fun createPdfPaints(): PdfPaints = PdfPaints(
        title =
        Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        },
        accent =
        Paint().apply {
            color = Color.rgb(13, 148, 136)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        },
        body =
        Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 9.5f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        },
        line =
        Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        },
    )

    private fun drawPdfPage(
        canvas: Canvas,
        localized: Context,
        schedule: PayoffSchedule,
        paints: PdfPaints,
        pageSpec: PdfPageSpec,
    ) {
        canvas.drawText(localized.getString(R.string.pdf_title), 36f, 44f, paints.title)
        canvas.drawText(
            localized.getString(
                R.string.pdf_summary,
                localized.getString(schedule.strategy.labelRes),
                CurrencyFormat.formatYearMonth(schedule.debtFreeDate),
                CurrencyFormat.formatCents(schedule.totalInterestCents),
            ),
            36f,
            64f,
            paints.accent,
        )
        canvas.drawLine(36f, 74f, 559f, 74f, paints.line)

        canvas.drawText(localized.getString(R.string.pdf_col_mo), 36f, 92f, paints.accent)
        canvas.drawText(localized.getString(R.string.pdf_col_date), 72f, 92f, paints.accent)
        canvas.drawText(localized.getString(R.string.pdf_col_payment), 150f, 92f, paints.accent)
        canvas.drawText(localized.getString(R.string.pdf_col_principal), 240f, 92f, paints.accent)
        canvas.drawText(localized.getString(R.string.pdf_col_interest), 335f, 92f, paints.accent)
        canvas.drawText(localized.getString(R.string.pdf_col_remaining), 435f, 92f, paints.accent)
        canvas.drawLine(36f, 98f, 559f, 98f, paints.line)

        val start = pageSpec.pageIndex * pageSpec.rowsPerPage
        val end = minOf(start + pageSpec.rowsPerPage, schedule.monthlyRows.size)
        var y = 114f
        for (i in start until end) {
            val row = schedule.monthlyRows[i]
            canvas.drawText(row.monthIndex.toString().padStart(3), 36f, y, paints.body)
            canvas.drawText(CurrencyFormat.formatYearMonth(row.yearMonth), 72f, y, paints.body)
            canvas.drawText(CurrencyFormat.formatCents(row.totalPaymentCents), 150f, y, paints.body)
            canvas.drawText(CurrencyFormat.formatCents(row.principalPaidCents), 240f, y, paints.body)
            canvas.drawText(CurrencyFormat.formatCents(row.interestPaidCents), 335f, y, paints.body)
            canvas.drawText(CurrencyFormat.formatCents(row.remainingBalanceCents), 435f, y, paints.body)
            y += 16.5f
        }

        canvas.drawText(
            localized.getString(R.string.pdf_footer, pageSpec.pageIndex + 1, pageSpec.totalPages),
            36f,
            822f,
            paints.body,
        )
    }

    fun exportScheduleCsv(schedule: PayoffSchedule): Result<File> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val csvFile = File(exportDir, "debtthaw_schedule_${schedule.strategy.name.lowercase()}.csv")
        csvFile.writeText(ExportFormatter.scheduleToCsv(schedule))
        csvFile
    }

    fun exportEncryptedBackupFile(envelope: String): Result<File> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val backupFile = File(exportDir, "debtthaw_vault_backup.dtvault")
        backupFile.writeText(envelope)
        backupFile
    }

    fun shareFile(file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        val chooser =
            Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        runCatching { context.startActivity(chooser) }
    }
}
