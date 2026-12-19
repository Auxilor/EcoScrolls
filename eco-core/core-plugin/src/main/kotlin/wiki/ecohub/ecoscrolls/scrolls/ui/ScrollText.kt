package wiki.ecohub.ecoscrolls.scrolls.ui

import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.fast
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco
import java.util.concurrent.ConcurrentHashMap

/** Renders scroll text: scroll item names and lore, inscribed lore and scroll placeholders. */
class ScrollText(
    private val itemStore: ScrollItemStore,
    private val inscribed: InscribedScrollStore
) {
    private val injectables = ConcurrentHashMap<String, ScrollItemPlaceholders>()

    /** The lore [scroll] adds to [item] it is inscribed on. */
    fun loreOf(scroll: Scroll, item: ItemStack, player: Player?): List<Component> {
        val context = placeholderContext(player = player, item = item, injectable = placeholdersForLoaded(scroll))

        return scroll.looks.lore.map { StringUtils.formatToRichComponent(it, context) }
    }

    /** Shows the name and lore of the scroll item being displayed. */
    fun displayScrollItem(context: DisplayContext, scroll: Scroll) {
        val placeholderContext = context.getPlaceholderContext().withInjectableContext(placeholdersForLoaded(scroll))

        context.getItemStack().fast().setDisplayName(scroll.looks.itemName.formatEco(placeholderContext))
        context.getLore().prepend(
            scroll.looks.itemLore.map { StringUtils.formatToRichComponent(it, placeholderContext) }
        )
    }

    /** `placeholders.<identifier>` of [scroll] for the context's item, or null when it is not inscribed. */
    fun placeholder(scroll: Scroll, identifier: String, context: PlaceholderContext): String? {
        val item = context.itemStack ?: return null

        return if (inscribed.levelOf(item, scroll) < 1) {
            null
        } else {
            scroll.looks.placeholders[identifier].orEmpty()
                .formatEco(context.withInjectableContext(placeholdersForLoaded(scroll)))
        }
    }

    private fun placeholdersForLoaded(scroll: Scroll): ScrollItemPlaceholders =
        injectables[scroll.id]?.takeIf { it.scroll === scroll }
            ?: ScrollItemPlaceholders(scroll, itemStore, inscribed).also { injectables[scroll.id] = it }
}
