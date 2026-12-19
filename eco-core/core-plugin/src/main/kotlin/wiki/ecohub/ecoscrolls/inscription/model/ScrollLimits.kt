package wiki.ecohub.ecoscrolls.inscription.model

import wiki.ecohub.ecoscrolls.api.limit.ScrollLimitsManager

/** The scroll limit of an item with no limit. */
const val UNLIMITED = ScrollLimitsManager.UNLIMITED

/**
 * An item's scroll limit before bonuses: [stored] when set on the item, else the lowest of its
 * targets' [targetLimits] and the [global] limit.
 */
fun baseLimit(stored: Int?, targetLimits: List<Int>, global: Int): Int =
    stored ?: minOf(a = targetLimits.minOrNull() ?: UNLIMITED, b = global)

/** [base] plus [bonus], never below 0; an unlimited base stays unlimited. */
fun totalLimit(base: Int, bonus: Int): Int = if (base == UNLIMITED) {
    UNLIMITED
} else {
    (base.toLong() + bonus).coerceIn(minimumValue = 0L, maximumValue = UNLIMITED.toLong()).toInt()
}

/** The limit left once [used] is taken from [limit], never below 0. */
fun freeLimit(limit: Int, used: Int): Int = (limit - used).coerceAtLeast(0)

/** If adding [addedCost] to [used] goes over [limit]. */
fun exceedsLimit(addedCost: Int, limit: Int, used: Int): Boolean =
    addedCost > 0 && limit != UNLIMITED && used + addedCost > limit

/** The bonus after adding [amount] to [current], kept so the total never drops below 0 of [base]. */
fun addedBonus(current: Int, amount: Double, base: Int): Int =
    amount.coerceIn(minimumValue = Int.MIN_VALUE.toDouble(), maximumValue = Int.MAX_VALUE.toDouble())
        .toLong()
        .plus(current)
        .coerceIn(minimumValue = -base.toLong(), maximumValue = UNLIMITED.toLong())
        .toInt()
