package wiki.ecohub.ecoscrolls.inscription.service

import wiki.ecohub.ecoscrolls.core.persistence.ScrollKeys
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast

/** The scroll limit set on an item, and the bonus effects added to it. */
class ScrollLimitStore {
    fun storedLimit(container: PersistentDataContainer): Int? =
        container.get(ScrollKeys.scrollLimit, PersistentDataType.INTEGER)

    fun storedLimit(item: ItemStack): Int? = storedLimit(item.fast().persistentDataContainer)

    /** Sets the limit on [container], or clears it when null. */
    fun setStoredLimit(container: PersistentDataContainer, limit: Int?) {
        if (limit == null) {
            container.remove(ScrollKeys.scrollLimit)
        } else {
            container.set(ScrollKeys.scrollLimit, PersistentDataType.INTEGER, limit)
        }
    }

    fun setStoredLimit(item: ItemStack, limit: Int?) {
        setStoredLimit(item.fast().persistentDataContainer, limit)
    }

    fun bonus(item: ItemStack): Int =
        item.fast().persistentDataContainer.get(ScrollKeys.scrollLimitBonus, PersistentDataType.INTEGER) ?: 0

    fun setBonus(item: ItemStack, bonus: Int) {
        val container = item.fast().persistentDataContainer

        if (bonus == 0) {
            container.remove(ScrollKeys.scrollLimitBonus)
        } else {
            container.set(ScrollKeys.scrollLimitBonus, PersistentDataType.INTEGER, bonus)
        }
    }
}
