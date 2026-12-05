package com.willfp.ecoscrolls.scrolls.service

import com.willfp.ecoscrolls.core.persistence.ScrollKeys
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast

/** Which scroll a scroll item is, and how many uses it has left. */
class ScrollItemStore(
    private val scrolls: ScrollService
) {
    fun scrollOf(container: PersistentDataContainer): Scroll? =
        scrolls.find(container.get(ScrollKeys.scroll, PersistentDataType.STRING))

    fun scrollOf(item: ItemStack): Scroll? = scrollOf(item.fast().persistentDataContainer)

    /** Makes [container] the item of the scroll with [id], or a plain item when null. */
    fun setScroll(container: PersistentDataContainer, id: String?) {
        if (id == null) {
            container.remove(ScrollKeys.scroll)
        } else {
            container.set(ScrollKeys.scroll, PersistentDataType.STRING, id)
        }
    }

    fun usesLeft(container: PersistentDataContainer): Int =
        container.get(ScrollKeys.usesLeft, PersistentDataType.INTEGER) ?: 0

    fun usesLeft(item: ItemStack): Int = usesLeft(item.fast().persistentDataContainer)

    fun setUsesLeft(container: PersistentDataContainer, uses: Int) {
        if (uses == 0) {
            container.remove(ScrollKeys.usesLeft)
        } else {
            container.set(ScrollKeys.usesLeft, PersistentDataType.INTEGER, uses)
        }
    }

    fun setUsesLeft(item: ItemStack, uses: Int) {
        setUsesLeft(item.fast().persistentDataContainer, uses)
    }

    /** Takes one use from a scroll item, and one item off the stack when it runs out. */
    fun useScroll(item: ItemStack) {
        if (scrollOf(item) == null) {
            return
        }

        val left = usesLeft(item) - 1
        setUsesLeft(item, left)

        if (left <= 0) {
            item.amount--
        }
    }
}
