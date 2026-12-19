package wiki.ecohub.ecoscrolls.api.item

import wiki.ecohub.ecoscrolls.api.scroll.Scroll
import org.bukkit.inventory.ItemStack

/** Scroll items: the items players inscribe with. */
interface ScrollItemsManager {
    /**
     * A new stack of [amount] items of [scroll], each with full uses, as `/ecoscrolls give` makes;
     * null when the scroll is not loaded.
     */
    fun createItem(scroll: Scroll, amount: Int): ItemStack?

    /** The scroll [itemStack] is the item of, or null when it is not a scroll item of a loaded scroll. */
    fun getScroll(itemStack: ItemStack): Scroll?

    /** How many inscriptions [itemStack] has left, 0 when it is not a scroll item. */
    fun getUsesLeft(itemStack: ItemStack): Int

    /** Sets the inscriptions [itemStack] has left. */
    fun setUsesLeft(itemStack: ItemStack, uses: Int)

    /**
     * Takes one use from a scroll item, and one item off the stack when it runs out, as the
     * inscription table does after an inscription. Does nothing to other items.
     */
    fun useScroll(itemStack: ItemStack)
}
