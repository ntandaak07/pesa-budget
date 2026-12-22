package dev.ntanda.pesabudget.data

import androidx.room.withTransaction
import dev.ntanda.pesabudget.domain.Category
import dev.ntanda.pesabudget.domain.Entry
import dev.ntanda.pesabudget.domain.ShopItem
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

    /** Deletes an entry; a list item it came from goes back to "to buy". */
    suspend fun delete(id: Long) = db.withTransaction {
        db.shopItems().byEntry(id)?.let { db.shopItems().update(it.copy(paid = null, entryId = null)) }
        db.entries().delete(id)
    }

    /** Corrects an entry; a list item it came from takes the new amount as what was paid. */
    suspend fun updateEntry(id: Long, amount: Long, category: Category, note: String, date: LocalDate) = db.withTransaction {
        val row = db.entries().byId(id) ?: return@withTransaction
        db.entries().update(row.copy(amount = amount, category = category.name, note = note.trim(), epochDay = date.toEpochDay()))
        db.shopItems().byEntry(id)?.let { db.shopItems().update(it.copy(paid = amount)) }
    }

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

    fun shopItems(month: YearMonth): Flow<List<ShopItem>> =
        db.shopItems().forMonth(month.toString()).map { rows -> rows.map { it.toItem() } }

    suspend fun addShopItem(month: YearMonth, name: String, estimate: Long?) {
        db.shopItems().insert(ShopItemRow(month = month.toString(), name = name.trim(), estimate = estimate))
    }

    suspend fun addShopItems(month: YearMonth, names: List<String>) {
        val now = System.currentTimeMillis()
        db.shopItems().insertAll(names.mapIndexed { i, n -> ShopItemRow(month = month.toString(), name = n, estimate = null, createdAt = now + i) })
    }

    /** Moves the month's unbought items to the next month. Returns how many moved. */
    suspend fun moveUnboughtToNext(month: YearMonth): Int =
        db.shopItems().moveOpen(month.toString(), month.plusMonths(1).toString())

    suspend fun updateShopItem(id: Long, name: String, estimate: Long?, month: YearMonth) {
        val row = db.shopItems().byId(id) ?: return
        db.shopItems().update(row.copy(name = name.trim(), estimate = estimate, month = month.toString()))
    }

    /** Corrects a bought item's name or price; its expense changes to match. */
    suspend fun updateBought(id: Long, name: String, paid: Long) = db.withTransaction {
        val row = db.shopItems().byId(id) ?: return@withTransaction
        db.shopItems().update(row.copy(name = name.trim(), paid = paid))
        row.entryId?.let { eid ->
            db.entries().byId(eid)?.let { db.entries().update(it.copy(amount = paid, note = name.trim())) }
        }
    }

    /** Ticks an item off and records what it cost as a Home setup expense, in one go. */
    suspend fun markBought(id: Long, paid: Long, date: LocalDate) = db.withTransaction {
        val row = db.shopItems().byId(id) ?: return@withTransaction
        if (row.paid != null) return@withTransaction
        val entryId = db.entries().insert(
            EntryRow(amount = paid, category = Category.HOME_SETUP.name, note = row.name, epochDay = date.toEpochDay())
        )
        db.shopItems().update(row.copy(paid = paid, entryId = entryId))
    }

    /** Puts an item back on the list and removes the expense ticking it off created. */
    suspend fun unmarkBought(id: Long) = db.withTransaction {
        val row = db.shopItems().byId(id) ?: return@withTransaction
        row.entryId?.let { db.entries().delete(it) }
        db.shopItems().update(row.copy(paid = null, entryId = null))
    }

    /** Removes an item from the list. Money already spent on it stays recorded. */
    suspend fun deleteShopItem(id: Long) = db.shopItems().delete(id)
}
