package dev.ntanda.pesabudget.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun formatsWithGrouping() {
        assertEquals("UGX 1,250,000", Money.format(1_250_000))
        assertEquals("UGX 0", Money.format(0))
        assertEquals("-UGX 5,000", Money.format(-5_000))
    }

    @Test
    fun parsesWhatPeopleType() {
        assertEquals(12_500L, Money.parse("12500"))
        assertEquals(12_500L, Money.parse(" 12,500 "))
        assertEquals(12_500L, Money.parse("12.5k"))
        assertEquals(1_200_000L, Money.parse("1.2M"))
        assertEquals(50_000L, Money.parse("UGX 50,000"))
    }

    @Test
    fun rejectsWhatIsNotAnAmount() {
        assertNull(Money.parse(""))
        assertNull(Money.parse("abc"))
        assertNull(Money.parse("0"))
        assertNull(Money.parse("-500"))
        assertNull(Money.parse("12.5")) // no fractions of a shilling
        assertNull(Money.parse("k"))
    }
}
