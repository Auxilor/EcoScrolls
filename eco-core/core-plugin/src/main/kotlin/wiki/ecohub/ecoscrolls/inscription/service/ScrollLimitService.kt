package wiki.ecohub.ecoscrolls.inscription.service

import wiki.ecohub.ecoscrolls.api.limit.ScrollLimitsManager
import wiki.ecohub.ecoscrolls.inscription.model.UNLIMITED
import wiki.ecohub.ecoscrolls.inscription.model.addedBonus
import wiki.ecohub.ecoscrolls.inscription.model.baseLimit
import wiki.ecohub.ecoscrolls.inscription.model.exceedsLimit
import wiki.ecohub.ecoscrolls.inscription.model.freeLimit
import wiki.ecohub.ecoscrolls.inscription.model.totalLimit
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.targets.service.TargetService
import org.bukkit.inventory.ItemStack

/** How much scroll limit items have, use and have left. */
class ScrollLimitService(
    private val inscribed: InscribedScrollStore,
    private val targets: TargetService,
    private val store: ScrollLimitStore,
    private val globalLimit: () -> Int
) : ScrollLimitsManager {
    override fun getBaseLimit(itemStack: ItemStack): Int = baseLimit(
        stored = store.storedLimit(itemStack),
        targetLimits = targets.targetsOf(itemStack).mapNotNull { it.scrollLimitFor(itemStack) },
        global = globalLimit()
    )

    override fun getStoredLimit(itemStack: ItemStack): Int? = store.storedLimit(itemStack)

    override fun setStoredLimit(itemStack: ItemStack, limit: Int?) {
        store.setStoredLimit(itemStack, limit)
    }

    override fun getBonusLimit(itemStack: ItemStack): Int = store.bonus(itemStack)

    /** The base limit plus effect bonuses; [UNLIMITED] for no limit. */
    override fun getLimit(itemStack: ItemStack): Int =
        totalLimit(base = getBaseLimit(itemStack), bonus = store.bonus(itemStack))

    override fun getUsedLimit(itemStack: ItemStack): Int =
        inscribed.inscribed(itemStack).sumOf { it.scroll.limitCost(it.level) }

    override fun getFreeLimit(itemStack: ItemStack): Int =
        freeLimit(limit = getLimit(itemStack), used = getUsedLimit(itemStack))

    /** If one more level of [scroll], now at [level], would go over the limit of [item]. */
    fun exceeds(item: ItemStack, scroll: Scroll, level: Int): Boolean = exceedsLimit(
        addedCost = scroll.limitCost(level + 1) - scroll.limitCost(level),
        limit = getLimit(item),
        used = getUsedLimit(item)
    )

    override fun addLimit(itemStack: ItemStack, amount: Double): Boolean {
        val base = getBaseLimit(itemStack)

        if (base != UNLIMITED) {
            store.setBonus(itemStack, addedBonus(store.bonus(itemStack), amount, base))
        }

        return base != UNLIMITED
    }
}
