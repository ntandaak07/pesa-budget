package dev.ntanda.pesabudget.data

import dev.ntanda.pesabudget.domain.Category
import dev.ntanda.pesabudget.domain.Entry
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class Repository(private val db: PesaDb) {

    fun entries(month: YearMonth): Flow<List<Entry>> =
        db.entries().between(month.atDay(1).toEpochDay(), month.atEndOfMonth().toEpochDay())
            .map { rows -> rows.map { it.toEntry() } }

    fun budgets(month: YearMonth): Flow<Map<Category, Long>> =
        db.budgets().forMonth(month.toString())
            .map { rows -> rows.associate { Category.valueOf(it.category) to it.amount } }

    suspend fun add(amount: Long, category: Category, note: String, date: LocalDate) {
        db.entries().insert(EntryRow(amount = amount, category = category.name, note = note.trim(), epochDay = date.toEpochDay()))
    }

    suspend fun delete(id: Long) = db.entries().delete(id)

    /** A null or zero amount removes the category's budget for the month. */
    suspend fun setBudget(month: YearMonth, category: Category, amount: Long?) {
        if (amount == null || amount == 0L) db.budgets().delete(month.toString(), category.name)
        else db.budgets().upsert(BudgetRow(month.toString(), category.name, amount))
    }

    /** Copies last month's budgets into [month], leaving any already set alone. Returns how many were copied. */
    suspend fun copyBudgetsFromPrevious(month: YearMonth): Int {
        val existing = db.budgets().forMonthOnce(month.toString()).map { it.category }.toSet()
        val copied = db.budgets().forMonthOnce(month.minusMonths(1).toString())
            .filter { it.category !in existing }
            .map { it.copy(month = month.toString()) }
        db.budgets().upsertAll(copied)
        return copied.size
    }
}
