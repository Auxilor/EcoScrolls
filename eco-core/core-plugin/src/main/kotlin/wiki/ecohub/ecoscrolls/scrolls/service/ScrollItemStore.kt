package wiki.ecohub.ecoscrolls.scrolls.service

import wiki.ecohub.ecoscrolls.api.item.ScrollItemsManager
import wiki.ecohub.ecoscrolls.api.scroll.Scroll as ApiScroll
import wiki.ecohub.ecoscrolls.core.persistence.ScrollKeys
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast

/** Which scroll a scroll item is, and how many uses it has left. */
class ScrollItemStore(
    private val scrolls: ScrollService
) : ScrollItemsManager {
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

    override fun setUsesLeft(itemStack: ItemStack, uses: Int) {
        setUsesLeft(itemStack.fast().persistentDataContainer, uses)
    }

    /** Takes one use from a scroll item, and one item off the stack when it runs out. */
    override fun useScroll(itemStack: ItemStack) {
        if (scrollOf(itemStack) == null) {
            return
        }

        val left = usesLeft(itemStack) - 1
        setUsesLeft(itemStack, left)

        if (left <= 0) {
            itemStack.amount--
        }
    }

    override fun createItem(scroll: ApiScroll, amount: Int): ItemStack? {
        val stack = scrolls.loaded(scroll)?.itemStack ?: return null
        stack.amount = amount
        return stack
    }

    override fun getScroll(itemStack: ItemStack): Scroll? = scrollOf(itemStack)

    override fun getUsesLeft(itemStack: ItemStack): Int = usesLeft(itemStack)
}
