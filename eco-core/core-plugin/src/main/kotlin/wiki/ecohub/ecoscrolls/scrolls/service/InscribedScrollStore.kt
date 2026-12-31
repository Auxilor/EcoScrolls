package wiki.ecohub.ecoscrolls.scrolls.service

import wiki.ecohub.ecoscrolls.core.persistence.ScrollKeys
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.data.pdc.newPersistentDataContainer
import wiki.ecohub.game.item.fast

/** The scrolls inscribed on an item, and at which level. */
class InscribedScrollStore(
    private val scrolls: ScrollService
) {
    /** The loaded scrolls on [container], in inscription order. */
    fun inscribed(container: PersistentDataContainer): Set<ScrollLevel> {
        val tags = container.get(ScrollKeys.inscribed, PersistentDataType.TAG_CONTAINER_ARRAY) ?: return emptySet()

        return tags.mapNotNullTo(LinkedHashSet()) { tag ->
            val scroll = scrolls.find(tag.get(ScrollKeys.scroll, PersistentDataType.STRING))
            val level = tag.get(ScrollKeys.level, PersistentDataType.INTEGER)

            if (scroll == null || level == null) null else scroll.getLevel(level)
        }
    }

    fun inscribed(item: ItemStack): Set<ScrollLevel> = inscribed(item.fast().persistentDataContainer)

    /** Replaces the scrolls on [item]. Tags of scrolls that are not loaded are kept as they are. */
    fun setInscribed(item: ItemStack, levels: Set<ScrollLevel>) {
        val container = item.fast().persistentDataContainer

        val tags = container.get(ScrollKeys.inscribed, PersistentDataType.TAG_CONTAINER_ARRAY)
            ?.filter { scrolls.find(it.get(ScrollKeys.scroll, PersistentDataType.STRING)) == null }
            .orEmpty() + levels.map { tagOf(it) }

        if (tags.isEmpty()) {
            container.remove(ScrollKeys.inscribed)
        } else {
            container.set(ScrollKeys.inscribed, PersistentDataType.TAG_CONTAINER_ARRAY, tags.toTypedArray())
        }
    }

    /** The level [scroll] is inscribed at on [item], 0 when it is not. */
    fun levelOf(item: ItemStack, scroll: Scroll): Int = inscribed(item).find { it.scroll == scroll }?.level ?: 0

    /** Sets [scroll] on [item] to [level], taking it off at 0 or below. */
    fun setLevel(item: ItemStack, scroll: Scroll, level: Int) {
        val others = inscribed(item).filterTo(LinkedHashSet()) { it.scroll != scroll }
        setInscribed(item, if (level <= 0) others else others + scroll.getLevel(level))
    }

    private fun tagOf(level: ScrollLevel): PersistentDataContainer = newPersistentDataContainer().apply {
        set(ScrollKeys.scroll, PersistentDataType.STRING, level.scroll.id)
        set(ScrollKeys.level, PersistentDataType.INTEGER, level.level)
    }
}
