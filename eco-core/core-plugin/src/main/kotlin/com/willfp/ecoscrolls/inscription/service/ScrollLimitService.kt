package com.willfp.ecoscrolls.inscription.service

import com.willfp.ecoscrolls.inscription.model.UNLIMITED
import com.willfp.ecoscrolls.inscription.model.addedBonus
import com.willfp.ecoscrolls.inscription.model.baseLimit
import com.willfp.ecoscrolls.inscription.model.exceedsLimit
import com.willfp.ecoscrolls.inscription.model.freeLimit
import com.willfp.ecoscrolls.inscription.model.totalLimit
import com.willfp.ecoscrolls.scrolls.service.InscribedScrollStore
import com.willfp.ecoscrolls.scrolls.service.Scroll
import com.willfp.ecoscrolls.targets.service.TargetService
import org.bukkit.inventory.ItemStack

/** How much scroll limit items have, use and have left. */
class ScrollLimitService(
    private val inscribed: InscribedScrollStore,
    private val targets: TargetService,
    private val store: ScrollLimitStore,
    private val globalLimit: () -> Int
) {
    fun baseLimit(item: ItemStack): Int = baseLimit(
        store.storedLimit(item),
        targets.targetsOf(item).mapNotNull { it.scrollLimitFor(item) },
        globalLimit()
    )

    /** The base limit plus effect bonuses; [UNLIMITED] for no limit. */
    fun limit(item: ItemStack): Int = totalLimit(base = baseLimit(item), bonus = store.bonus(item))

    fun used(item: ItemStack): Int = inscribed.inscribed(item).sumOf { it.scroll.limitCost(it.level) }

    fun free(item: ItemStack): Int = freeLimit(limit = limit(item), used = used(item))

    /** If one more level of [scroll], now at [level], would go over the limit of [item]. */
    fun exceeds(item: ItemStack, scroll: Scroll, level: Int): Boolean =
        exceedsLimit(
            addedCost = scroll.limitCost(level + 1) - scroll.limitCost(level),
            limit = limit(item),
            used = used(item)
        )

    /** Adds [amount] to the limit of [item]; false, with nothing changed, when it has no limit. */
    fun addLimit(item: ItemStack, amount: Double): Boolean {
        val base = baseLimit(item)

        if (base != UNLIMITED) {
            store.setBonus(item, addedBonus(store.bonus(item), amount, base))
        }

        return base != UNLIMITED
    }
}
