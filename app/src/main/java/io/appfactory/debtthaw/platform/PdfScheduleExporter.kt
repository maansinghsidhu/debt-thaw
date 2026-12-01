package io.appfactory.debtthaw.platform

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.engine.ExportFormatter
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import java.io.File
import java.io.FileOutputStream

class PdfScheduleExporter(
    private val context: Context,
) {
    fun exportSchedulePdf(schedule: PayoffSchedule): Result<File> =
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pdfFile = File(exportDir, "debtthaw_schedule_${schedule.strategy.name.lowercase()}.pdf")
            val document = PdfDocument()

            val titlePaint =
                Paint().apply {
                    color = Color.rgb(15, 23, 42)
                    textSize = 18f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    isAntiAlias = true
                }
            val accentPaint =
                Paint().apply {
                    color = Color.rgb(13, 148, 136)
                    textSize = 11f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    isAntiAlias = true
                }
            val bodyPaint =
                Paint().apply {
                    color = Color.rgb(30, 41, 59)
                    textSize = 9.5f
                    typeface = Typeface.MONOSPACE
                    isAntiAlias = true
                }
            val linePaint =
                Paint().apply {
                    color = Color.rgb(203, 213, 225)
                    strokeWidth = 1f
                }

            val rowsPerPage = 42
            val totalPages = maxOf(1, (schedule.monthlyRows.size + rowsPerPage - 1) / rowsPerPage)
            for (pageIndex in 0 until totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas

                canvas.drawText("DebtThaw — Amortization Schedule", 36f, 44f, titlePaint)
                canvas.drawText(
                    "Strategy: ${schedule.strategy.displayName}  |  " +
                        "Debt-Free: ${CurrencyFormat.formatYearMonth(schedule.debtFreeDate)}  |  " +
                        "Total Interest: ${CurrencyFormat.formatCents(schedule.totalInterestCents)}",
                    36f,
                    64f,
                    accentPaint,
                )
                canvas.drawLine(36f, 74f, 559f, 74f, linePaint)

                canvas.drawText("Mo", 36f, 92f, accentPaint)
                canvas.drawText("Date", 72f, 92f, accentPaint)
                canvas.drawText("Payment", 150f, 92f, accentPaint)
                canvas.drawText("Principal", 240f, 92f, accentPaint)
                canvas.drawText("Interest", 335f, 92f, accentPaint)
                canvas.drawText("Remaining", 435f, 92f, accentPaint)
                canvas.drawLine(36f, 98f, 559f, 98f, linePaint)

                val start = pageIndex * rowsPerPage
                val end = minOf(start + rowsPerPage, schedule.monthlyRows.size)
                var y = 114f
                for (i in start until end) {
                    val row = schedule.monthlyRows[i]
                    canvas.drawText(row.monthIndex.toString().padStart(3), 36f, y, bodyPaint)
                    canvas.drawText(CurrencyFormat.formatYearMonth(row.yearMonth), 72f, y, bodyPaint)
                    canvas.drawText(CurrencyFormat.formatCents(row.totalPaymentCents), 150f, y, bodyPaint)
                    canvas.drawText(CurrencyFormat.formatCents(row.principalPaidCents), 240f, y, bodyPaint)
                    canvas.drawText(CurrencyFormat.formatCents(row.interestPaidCents), 335f, y, bodyPaint)
                    canvas.drawText(CurrencyFormat.formatCents(row.remainingBalanceCents), 435f, y, bodyPaint)
                    y += 16.5f
                }

                canvas.drawText("Page ${pageIndex + 1} of $totalPages — Offline Nordic Ledger", 36f, 822f, bodyPaint)
                document.finishPage(page)
            }

            FileOutputStream(pdfFile).use { out -> document.writeTo(out) }
            document.close()
            pdfFile
        }

    fun exportScheduleCsv(schedule: PayoffSchedule): Result<File> =
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val csvFile = File(exportDir, "debtthaw_schedule_${schedule.strategy.name.lowercase()}.csv")
            csvFile.writeText(ExportFormatter.scheduleToCsv(schedule))
            csvFile
        }

    fun exportEncryptedBackupFile(envelope: String): Result<File> =
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val backupFile = File(exportDir, "debtthaw_vault_backup.dtvault")
            backupFile.writeText(envelope)
            backupFile
        }

    fun shareFile(
        file: File,
        mimeType: String,
        chooserTitle: String,
    ) {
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
        context.startActivity(chooser)
    }
}
