package dev.ntanda.pesabudget.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShopSummaryTest {

    private fun item(estimate: Long?, paid: Long? = null) = ShopItem(0, "x", estimate, paid, paid?.let { 1L })

    @Test
    fun splitsOpenAndBoughtItems() {
        val s = ShopSummary.of(listOf(item(350_000), item(null), item(40_000, paid = 35_000), item(null, paid = 10_000)))
        assertEquals(2, s.toBuy)
        assertEquals(2, s.bought)
        assertEquals(350_000L, s.stillNeeded)
        assertEquals(1, s.unpriced)
        assertEquals(45_000L, s.spent)
    }

    @Test
    fun emptyListIsAllZero() {
        assertEquals(ShopSummary(0, 0, 0, 0, 0), ShopSummary.of(emptyList()))
    }

    @Test
    fun warnsOnlyWhenTheListWouldPassTheBudget() {
        val s = ShopSummary.of(listOf(item(300_000), item(50_000)))
        assertEquals(50_000L, s.overBudgetBy(alreadySpent = 350_000, budget = 650_000))
        assertNull(s.overBudgetBy(alreadySpent = 300_000, budget = 650_000))
        assertNull(s.overBudgetBy(alreadySpent = 900_000, budget = null))
    }
}
