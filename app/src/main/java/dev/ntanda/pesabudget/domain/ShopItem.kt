package dev.ntanda.pesabudget.domain

data class ShopItem(
    val id: Long,
    val name: String,
    /** What it's expected to cost, if known. */
    val estimate: Long?,
    /** What it actually cost; null until bought. */
    val paid: Long?,
    val entryId: Long?,
) {
    val bought: Boolean get() = paid != null
}

data class ShopSummary(
    val toBuy: Int,
    val bought: Int,
    /** Estimates of the items still to buy (items with no estimate count as nothing). */
    val stillNeeded: Long,
    val unpriced: Int,
    val spent: Long,
) {
    companion object {
        fun of(items: List<ShopItem>): ShopSummary {
            val (done, open) = items.partition { it.bought }
            return ShopSummary(
                toBuy = open.size,
                bought = done.size,
                stillNeeded = open.sumOf { it.estimate ?: 0 },
                unpriced = open.count { it.estimate == null },
                spent = done.sumOf { it.paid ?: 0 },
            )
        }

        /** A first-week list for moving into an empty room. */
        val MOVE_IN_STARTER = listOf(
            "Mattress", "Bedsheets", "Pillow", "Blanket",
            "Curtains", "Curtain rod",
            "Extension cable", "Bulbs",
            "Broom", "Mop & bucket", "Soap & detergent",
            "Jerrycan", "Saucepan", "Plate", "Cup", "Cutlery",
        )
    }
}
