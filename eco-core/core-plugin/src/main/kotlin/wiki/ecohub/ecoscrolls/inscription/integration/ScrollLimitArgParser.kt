package wiki.ecohub.ecoscrolls.inscription.integration

import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitStore
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import wiki.ecohub.game.item.editItemMeta
import wiki.ecohub.game.item.lookup.LookupArgParser
import java.util.function.Predicate

/** The `scroll_limit:<amount>` item lookup argument. */
class ScrollLimitArgParser(
    private val store: ScrollLimitStore
) : LookupArgParser {
    override fun parseArguments(
        args: Array<out String>,
        item: ItemStack
    ): Predicate<ItemStack>? {
        val limit = args
            .filter { arg -> arg.substringBefore(':').equals("scroll_limit", ignoreCase = true) }
            .firstNotNullOfOrNull { arg -> arg.substringAfter(':').toIntOrNull()?.takeIf { it >= 0 } }
            ?: return null

        item.editItemMeta<ItemMeta> { store.setStoredLimit(it.persistentDataContainer, limit) }

        return Predicate { true }
    }

    override fun serializeBack(item: ItemStack): String? =
        item.itemMeta?.persistentDataContainer?.let { store.storedLimit(it) }?.let { "scroll_limit:$it" }
}
