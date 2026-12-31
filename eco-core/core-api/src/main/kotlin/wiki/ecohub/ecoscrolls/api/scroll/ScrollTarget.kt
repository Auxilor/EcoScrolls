package wiki.ecohub.ecoscrolls.api.scroll

import org.bukkit.inventory.ItemStack

/** A group of items scrolls can be inscribed on, from `targets.yml`, or the built-in `all` target. */
interface ScrollTarget {
    /** The id, from `targets.yml`, or `all`. */
    val id: String

    /** The `display-name`, formatted. */
    val displayName: String

    /** If [itemStack] is one of the target's `items`. */
    fun matches(itemStack: ItemStack): Boolean

    /** The `scroll-limit` this target gives [itemStack], worked out for that item, or null for none. */
    fun scrollLimitFor(itemStack: ItemStack): Int?
}
