package wiki.ecohub.ecoscrolls.api.inscription

import wiki.ecohub.ecoscrolls.api.scroll.Scroll
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The scrolls inscribed on items. A scroll that is not loaded is never inscribed. */
interface InscriptionsManager {
    /** The loaded scrolls on [itemStack] and their levels, in inscription order. */
    fun getInscribed(itemStack: ItemStack): Map<Scroll, Int>

    /** The level [scroll] is inscribed at on [itemStack], 0 when it is not. */
    fun getLevel(itemStack: ItemStack, scroll: Scroll): Int

    /** Why [itemStack] cannot take one more level of [scroll], or null when it can. Ignores price and conditions. */
    fun getDenialReason(itemStack: ItemStack, scroll: Scroll): InscriptionDenialReason?

    /** If [player] could inscribe [itemStack] with one more level of [scroll]: no denial reason and conditions met. */
    fun canInscribe(itemStack: ItemStack, scroll: Scroll, player: Player): Boolean

    /**
     * [player] inscribes [itemStack] with one level of [scroll], as the inscription table and drag
     * and drop do: fires `ScrollTryInscribeEvent`, checks, charges the price, runs the inscription
     * and apply or deny effects, and fires `ScrollInscribeEvent` on success. Does not use a scroll item.
     *
     * @return True if the item was inscribed.
     */
    fun tryInscribe(itemStack: ItemStack, scroll: Scroll, player: Player): Boolean

    /**
     * Adds one level of [scroll] to [itemStack] with no checks, price or events, as the
     * `inscribe_item` effect does. Takes the required scrolls off when the scroll removes them.
     *
     * @return False when the scroll is not loaded.
     */
    fun inscribe(itemStack: ItemStack, scroll: Scroll): Boolean

    /**
     * Sets [scroll] on [itemStack] to [level] with no checks or events, taking it off at 0 or
     * below, as `/ecoscrolls inscribe` does to lower a level.
     *
     * @return False when the scroll is not loaded.
     */
    fun setLevel(itemStack: ItemStack, scroll: Scroll, level: Int): Boolean

    /**
     * Takes [scroll] off [itemStack], as the `uninscribe_item` effect does.
     *
     * @return False when the scroll was not on the item.
     */
    fun uninscribe(itemStack: ItemStack, scroll: Scroll): Boolean
}
