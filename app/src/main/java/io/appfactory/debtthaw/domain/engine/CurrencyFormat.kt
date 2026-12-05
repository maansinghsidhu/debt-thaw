package io.appfactory.debtthaw.domain.engine

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object CurrencyFormat {
    private val monthYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)

    fun formatCents(cents: Long, includeCents: Boolean = true): String {
        val sign = if (cents < 0L) "-" else ""
        val absDollars = BigDecimal.valueOf(cents).abs().divide(BigDecimal(100), 2, RoundingMode.HALF_EVEN)
        val formatter =
            NumberFormat.getCurrencyInstance(Locale.US).apply {
                maximumFractionDigits = if (includeCents) 2 else 0
                minimumFractionDigits = if (includeCents) 2 else 0
            }
        return sign + formatter.format(absDollars)
    }

    fun formatCompactCents(cents: Long): String {
        val sign = if (cents < 0L) "-" else ""
        val absBd = BigDecimal.valueOf(cents).abs()
        return when {
            absBd >= BigDecimal(100_000_000L) -> {
                val millions = absBd.divide(BigDecimal(100_000_000L), 1, RoundingMode.HALF_EVEN)
                "$sign\$${millions}M"
            }
            absBd >= BigDecimal(100_000L) -> {
                val thousands = absBd.divide(BigDecimal(100_000L), 1, RoundingMode.HALF_EVEN)
                "$sign\$${thousands}k"
            }
            else -> formatCents(cents, includeCents = false)
        }
    }

    fun formatApr(aprBasisPoints: Int): String {
        val pct = aprBasisPoints / 100.0
        return "${"%.2f".format(Locale.US, pct)}%"
    }

    fun formatYearMonth(yearMonth: YearMonth): String = yearMonth.format(monthYearFormatter)

    fun formatMonthsDuration(months: Int): String {
        if (months <= 0) return "Debt-Free"
        val years = months / 12
        val remMonths = months % 12
        return when {
            years > 0 && remMonths > 0 -> "${years}y ${remMonths}m"
            years > 0 -> "${years}y"
            else -> "${remMonths}m"
        }
    }

    private val maxDollars = BigDecimal("1000000000")

    fun parseDollarsToCents(input: String): Long? {
        val cleaned = input.trim().replace(",", "").replace("$", "")
        val parsed = if (cleaned.isEmpty()) null else runCatching { BigDecimal(cleaned) }.getOrNull()
        return parsed
            ?.takeIf { it >= BigDecimal.ZERO && it <= maxDollars }
            ?.multiply(BigDecimal(100))
            ?.setScale(0, RoundingMode.HALF_EVEN)
            ?.longValueExact()
    }

    fun parseAprToBasisPoints(input: String): Int? {
        val cleaned = input.trim().replace("%", "")
        val parsed = if (cleaned.isEmpty()) null else runCatching { BigDecimal(cleaned) }.getOrNull()
        return parsed
            ?.takeIf { it >= BigDecimal.ZERO && it <= BigDecimal(100) }
            ?.multiply(BigDecimal(100))
            ?.setScale(0, RoundingMode.HALF_EVEN)
            ?.intValueExact()
    }
}
