package dev.ntanda.pesabudget.domain

import java.time.LocalDate
import java.time.YearMonth

enum class BudgetStatus { NO_BUDGET, ON_TRACK, NEAR_LIMIT, OVER }

data class CategoryRow(
    val category: Category,
    val spent: Long,
    val budget: Long?,
) {
    val remaining: Long? get() = budget?.let { it - spent }

    /** Share of the budget used, 0.0 and up (can pass 1.0 when overspent). */
    val used: Float get() = if (budget == null || budget == 0L) 0f else spent.toFloat() / budget

    val status: BudgetStatus
        get() = when {
            budget == null -> BudgetStatus.NO_BUDGET
            spent > budget -> BudgetStatus.OVER
            spent * 100 >= budget * NEAR_LIMIT_PERCENT -> BudgetStatus.NEAR_LIMIT
            else -> BudgetStatus.ON_TRACK
        }

    companion object {
        const val NEAR_LIMIT_PERCENT = 80
    }
}

data class MonthReport(
    val month: YearMonth,
    val income: Long,
    val spent: Long,
    val totalBudget: Long,
    val rows: List<CategoryRow>,
    /** What can still be spent per day for the rest of the month while staying in budget; null outside the month. */
    val dailyAllowance: Long?,
) {
    val net: Long get() = income - spent
    val overBudget: List<CategoryRow> get() = rows.filter { it.status == BudgetStatus.OVER }

    companion object {
        /**
         * Builds the month's picture from its entries and budgets. Entries outside [month] are ignored,
         * so callers can pass a wider list. Categories appear if they have spending or a budget,
         * most spent first.
         */
        fun build(month: YearMonth, entries: List<Entry>, budgets: Map<Category, Long>, today: LocalDate): MonthReport {
            val inMonth = entries.filter { YearMonth.from(it.date) == month }
            val income = inMonth.filter { it.kind == Kind.INCOME }.sumOf { it.amount }
            val expenses = inMonth.filter { it.kind == Kind.EXPENSE }
            val spentBy = expenses.groupBy { it.category }.mapValues { (_, list) -> list.sumOf { it.amount } }

            val rows = (spentBy.keys + budgets.keys.filter { it.kind == Kind.EXPENSE })
                .distinct()
                .map { CategoryRow(it, spentBy[it] ?: 0, budgets[it]) }
                .sortedWith(compareByDescending<CategoryRow> { it.spent }.thenBy { it.category.ordinal })

            val totalBudget = budgets.filterKeys { it.kind == Kind.EXPENSE }.values.sum()
            val spent = expenses.sumOf { it.amount }
            return MonthReport(month, income, spent, totalBudget, rows, dailyAllowance(month, today, totalBudget, spent))
        }

        /**
         * Left in the budget, split over the days remaining (today included). Zero once the budget is gone,
         * and null when there is no budget or [today] is not in [month].
         */
        fun dailyAllowance(month: YearMonth, today: LocalDate, totalBudget: Long, spent: Long): Long? {
            if (totalBudget <= 0 || YearMonth.from(today) != month) return null
            val daysLeft = month.lengthOfMonth() - today.dayOfMonth + 1
            return maxOf(0, totalBudget - spent) / daysLeft
        }
    }
}
