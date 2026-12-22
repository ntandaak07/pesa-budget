package dev.ntanda.pesabudget.domain

import java.time.LocalDate

enum class Kind { INCOME, EXPENSE }

enum class Category(val label: String, val kind: Kind) {
    SALARY("Salary", Kind.INCOME),
    SIDE_INCOME("Side income", Kind.INCOME),
    BUSINESS("Business", Kind.INCOME),
    GIFT_IN("Gift received", Kind.INCOME),

    FOOD("Food", Kind.EXPENSE),
    TRANSPORT("Transport", Kind.EXPENSE),
    RENT("Rent", Kind.EXPENSE),
    UTILITIES("Power & water", Kind.EXPENSE),
    AIRTIME("Airtime & data", Kind.EXPENSE),
    SCHOOL_FEES("School fees", Kind.EXPENSE),
    HEALTH("Health", Kind.EXPENSE),
    FAMILY("Family support", Kind.EXPENSE),
    SAVINGS("Savings", Kind.EXPENSE),
    HOME_SETUP("Home setup", Kind.EXPENSE),
    OTHER("Other", Kind.EXPENSE);

    companion object {
        fun of(kind: Kind) = entries.filter { it.kind == kind }
    }
}

/** An amount of money in whole Uganda shillings. */
data class Entry(
    val id: Long,
    val amount: Long,
    val category: Category,
    val note: String,
    val date: LocalDate,
) {
    val kind: Kind get() = category.kind
}
