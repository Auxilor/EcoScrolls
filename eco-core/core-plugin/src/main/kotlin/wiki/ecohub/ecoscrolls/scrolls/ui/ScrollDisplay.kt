package wiki.ecohub.ecoscrolls.scrolls.ui

import wiki.ecohub.ecoscrolls.scrolls.integration.ScrollSettings
import wiki.ecohub.ecoscrolls.scrolls.model.sortByLoreOrder
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayPriority

/** Shows scroll items, and the lore of every scroll inscribed on an item. */
class ScrollDisplay(
    plugin: EcoPlugin,
    private val itemStore: ScrollItemStore,
    private val inscribed: InscribedScrollStore,
    private val text: ScrollText,
    private val settings: ScrollSettings
) : DisplayModule(plugin, DisplayPriority.HIGHEST) {
    override fun display(context: DisplayContext) {
        val itemStack = context.getItemStack()
        val container = itemStack.fast().persistentDataContainer

        itemStore.scrollOf(container)?.let { text.displayScrollItem(context, it) }

        val sorted = sortByLoreOrder(inscribed.inscribed(container), settings.loreOrder) { it.scroll.rules.type?.id }

        for (level in sorted) {
            context.getLore().append(text.loreOf(level.scroll, itemStack, context.getPlayer()))
        }
    }
}
