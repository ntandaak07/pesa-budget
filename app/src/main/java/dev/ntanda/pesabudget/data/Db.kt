package dev.ntanda.pesabudget.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import dev.ntanda.pesabudget.domain.Category
import dev.ntanda.pesabudget.domain.Entry
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "entry", indices = [Index("epochDay")])
data class EntryRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val category: String,
    val note: String,
    val epochDay: Long,
) {
    fun toEntry() = Entry(id, amount, Category.valueOf(category), note, LocalDate.ofEpochDay(epochDay))
}

/** A spending limit for one category in one month ("2026-12"). */
@Entity(tableName = "budget", primaryKeys = ["month", "category"])
data class BudgetRow(
    val month: String,
    val category: String,
    val amount: Long,
)

@Dao
interface EntryDao {
    @Query("SELECT * FROM entry WHERE epochDay BETWEEN :fromDay AND :toDay ORDER BY epochDay DESC, id DESC")
    fun between(fromDay: Long, toDay: Long): Flow<List<EntryRow>>

    @Insert
    suspend fun insert(row: EntryRow): Long

    @Query("DELETE FROM entry WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget WHERE month = :month")
    fun forMonth(month: String): Flow<List<BudgetRow>>

    @Query("SELECT * FROM budget WHERE month = :month")
    suspend fun forMonthOnce(month: String): List<BudgetRow>

    @Upsert
    suspend fun upsert(row: BudgetRow)

    @Upsert
    suspend fun upsertAll(rows: List<BudgetRow>)

    @Query("DELETE FROM budget WHERE month = :month AND category = :category")
    suspend fun delete(month: String, category: String)
}

@Database(entities = [EntryRow::class, BudgetRow::class], version = 1)
abstract class PesaDb : RoomDatabase() {
    abstract fun entries(): EntryDao
    abstract fun budgets(): BudgetDao

    companion object {
        @Volatile private var instance: PesaDb? = null

        fun get(context: Context): PesaDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, PesaDb::class.java, "pesa.db")
                .build()
                .also { instance = it }
        }
    }
}
