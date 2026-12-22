package dev.ntanda.pesabudget.domain

import java.text.NumberFormat
import java.util.Locale

object Money {
    private val grouping = NumberFormat.getIntegerInstance(Locale.US)

    /** 1250000 → "UGX 1,250,000"; negative amounts get a leading minus. */
    fun format(amount: Long): String = (if (amount < 0) "-" else "") + "UGX " + grouping.format(kotlin.math.abs(amount))

    /** Reads what a person typed: "12,500", " 12500 ", "12.5k" and "1.2m" all work. Null if it isn't a positive amount. */
    fun parse(text: String): Long? {
        val t = text.trim().lowercase().replace(",", "").replace(" ", "").removePrefix("ugx")
        if (t.isEmpty()) return null
        val multiplier = when (t.last()) {
            'k' -> 1_000L
            'm' -> 1_000_000L
            else -> 1L
        }
        val digits = if (multiplier == 1L) t else t.dropLast(1)
        val value = digits.toBigDecimalOrNull() ?: return null
        val amount = value.multiply(multiplier.toBigDecimal())
        if (amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 0) return null
        return amount.toLong()
    }
}
