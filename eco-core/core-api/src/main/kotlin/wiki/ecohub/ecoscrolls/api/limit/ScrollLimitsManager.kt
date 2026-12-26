package wiki.ecohub.ecoscrolls.api.limit

import org.bukkit.inventory.ItemStack

/**
 * Items' scroll limits. Every scroll takes up limit by its `levels-per-limit`; a limit of
 * [UNLIMITED] means no limit.
 */
interface ScrollLimitsManager {
    /**
     * The limit before bonuses: the limit set on the item, else the lowest of its targets'
     * `scroll-limit` and `inscription.scroll-limit` in config.yml.
     */
    fun getBaseLimit(itemStack: ItemStack): Int

    /** The limit set on [itemStack] itself, by the `scroll_limit` item argument, or null for none. */
    fun getStoredLimit(itemStack: ItemStack): Int?

    /** Sets the limit on [itemStack] itself, as the `scroll_limit` item argument does; null clears it. */
    fun setStoredLimit(itemStack: ItemStack, limit: Int?)

    /** The limit added by `add_scroll_limit` effects, negative when taken away. */
    fun getBonusLimit(itemStack: ItemStack): Int

    /** The base limit plus the bonus, never below 0. */
    fun getLimit(itemStack: ItemStack): Int

    /** The limit the scrolls on [itemStack] take up. */
    fun getUsedLimit(itemStack: ItemStack): Int

    /** The limit left, never below 0. */
    fun getFreeLimit(itemStack: ItemStack): Int

    /**
     * Adds [amount] to the limit of [itemStack], as the `add_scroll_limit` effect does. The total
     * never goes below 0.
     *
     * @return False, with nothing changed, when the item has no limit.
     */
    fun addLimit(itemStack: ItemStack, amount: Double): Boolean

    /** Constants for scroll limits. */
    companion object {
        /** The limit of an item with no limit. */
        const val UNLIMITED: Int = Int.MAX_VALUE
    }
}
