package dev.ntanda.pesabudget.domain

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthReportTest {

    private val dec = YearMonth.of(2026, 12)
    private var nextId = 1L
    private fun entry(amount: Long, category: Category, day: Int, month: YearMonth = dec) =
        Entry(nextId++, amount, category, "", month.atDay(day))

    @Test
    fun totalsCountOnlyTheMonth() {
        val entries = listOf(
            entry(2_000_000, Category.SALARY, 1),
            entry(300_000, Category.RENT, 2),
            entry(50_000, Category.FOOD, 10),
            entry(999_999, Category.FOOD, 30, dec.minusMonths(1)),
        )
        val r = MonthReport.build(dec, entries, emptyMap(), LocalDate.of(2027, 1, 5))

        assertEquals(2_000_000, r.income)
        assertEquals(350_000, r.spent)
        assertEquals(1_650_000, r.net)
    }

    @Test
    fun categoriesShowWithSpendingOrABudgetMostSpentFirst() {
        val entries = listOf(entry(20_000, Category.FOOD, 3), entry(80_000, Category.TRANSPORT, 4))
        val budgets = mapOf(Category.FOOD to 100_000L, Category.HEALTH to 50_000L)

        val r = MonthReport.build(dec, entries, budgets, LocalDate.of(2026, 12, 10))

        assertEquals(listOf(Category.TRANSPORT, Category.FOOD, Category.HEALTH), r.rows.map { it.category })
        assertEquals(BudgetStatus.NO_BUDGET, r.rows[0].status)
        assertEquals(80_000L, r.rows[1].remaining)
        assertEquals(150_000, r.totalBudget)
    }

    @Test
    fun statusTurnsAtEightyPercentAndWhenOver() {
        assertEquals(BudgetStatus.ON_TRACK, CategoryRow(Category.FOOD, 79_999, 100_000).status)
        assertEquals(BudgetStatus.NEAR_LIMIT, CategoryRow(Category.FOOD, 80_000, 100_000).status)
        assertEquals(BudgetStatus.NEAR_LIMIT, CategoryRow(Category.FOOD, 100_000, 100_000).status)
        assertEquals(BudgetStatus.OVER, CategoryRow(Category.FOOD, 100_001, 100_000).status)
        assertEquals(-1L, CategoryRow(Category.FOOD, 100_001, 100_000).remaining)
    }

    @Test
    fun incomeBudgetsAreIgnored() {
        val r = MonthReport.build(dec, emptyList(), mapOf(Category.SALARY to 5_000L), LocalDate.of(2026, 12, 1))
        assertEquals(0, r.totalBudget)
        assertEquals(emptyList<CategoryRow>(), r.rows)
    }

    @Test
    fun dailyAllowanceSplitsWhatIsLeftOverTheRemainingDays() {
        // 22 Dec: 10 days left including today. 400,000 left → 40,000 a day.
        assertEquals(40_000L, MonthReport.dailyAllowance(dec, LocalDate.of(2026, 12, 22), 600_000, 200_000))
        // Last day of the month gets everything left.
        assertEquals(15_000L, MonthReport.dailyAllowance(dec, LocalDate.of(2026, 12, 31), 100_000, 85_000))
        // Overspent: nothing, not a negative.
        assertEquals(0L, MonthReport.dailyAllowance(dec, LocalDate.of(2026, 12, 22), 100_000, 150_000))
    }

    @Test
    fun noDailyAllowanceWithoutABudgetOrForAnotherMonth() {
        assertNull(MonthReport.dailyAllowance(dec, LocalDate.of(2026, 12, 22), 0, 0))
        assertNull(MonthReport.dailyAllowance(dec, LocalDate.of(2027, 1, 2), 100_000, 0))
    }

    @Test
    fun overBudgetListsTheCategoriesPastTheirLimit() {
        val entries = listOf(entry(60_000, Category.AIRTIME, 5), entry(10_000, Category.FOOD, 5))
        val budgets = mapOf(Category.AIRTIME to 50_000L, Category.FOOD to 100_000L)

        val r = MonthReport.build(dec, entries, budgets, LocalDate.of(2026, 12, 6))

        assertEquals(listOf(Category.AIRTIME), r.overBudget.map { it.category })
    }
}
