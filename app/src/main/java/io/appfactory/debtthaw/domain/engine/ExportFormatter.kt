package io.appfactory.debtthaw.domain.engine

import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.math.BigDecimal

object ExportFormatter {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun scheduleToCsv(schedule: PayoffSchedule): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Month,Date,TotalPayment,PrincipalPaid,InterestPaid,RemainingBalance,CumulativeInterest,PaidOffDebts",
        )
        for (row in schedule.monthlyRows) {
            val paidOff = row.paidOffDebtNames.joinToString(" | ").replace(",", ";")
            sb.appendLine(
                listOf(
                    row.monthIndex.toString(),
                    CurrencyFormat.formatYearMonth(row.yearMonth, java.util.Locale.US),
                    centsToDecimalString(row.totalPaymentCents),
                    centsToDecimalString(row.principalPaidCents),
                    centsToDecimalString(row.interestPaidCents),
                    centsToDecimalString(row.remainingBalanceCents),
                    centsToDecimalString(row.cumulativeInterestCents),
                    "\"$paidOff\"",
                ).joinToString(","),
            )
        }
        return sb.toString()
    }

    fun encodeBackupJson(payload: DebtThawBackupPayload): String = json.encodeToString(payload)

    fun decodeBackupJson(rawJson: String): DebtThawBackupPayload = json.decodeFromString(rawJson)

    private fun centsToDecimalString(cents: Long): String {
        val sign = if (cents < 0L) "-" else ""
        val abs = BigDecimal.valueOf(cents).abs()
        val (dollars, rem) = abs.divideAndRemainder(BigDecimal(100))
        return "$sign$dollars.${rem.toPlainString().padStart(2, '0')}"
    }
}
