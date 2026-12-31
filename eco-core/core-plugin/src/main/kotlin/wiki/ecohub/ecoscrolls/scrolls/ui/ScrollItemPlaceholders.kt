package wiki.ecohub.ecoscrolls.scrolls.ui

import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import org.bukkit.inventory.ItemStack
import wiki.ecohub.math.toNumeral
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import wiki.ecohub.ui.placeholder.type.DynamicInjectablePlaceholder
import java.util.regex.Pattern

/** `%level%`, `%uses_left%`, `%type%` and the rest, in one scroll's item name, lore and placeholders. */
class ScrollItemPlaceholders(
    val scroll: Scroll,
    private val itemStore: ScrollItemStore,
    private val inscribed: InscribedScrollStore
) : PlaceholderInjectable {
    private val placeholders = listOf(
        placeholder("level") { item -> level(item)?.toString() },
        placeholder("level_numeral") { item -> level(item)?.toNumeral() },
        placeholder("uses_left") { item -> item?.let { itemStore.usesLeft(it).toString() } },
        placeholder("uses") { item -> onScroll(item) { scroll, uses -> (scroll.maxUses - uses).toString() } },
        placeholder("max_uses") { item -> onScroll(item) { scroll, _ -> scroll.maxUses.toString() } },
        placeholder("type_limit") { scroll.rules.type?.run { limit.toString() }.orEmpty() },
        placeholder("type_used") { item -> typeUsed(item) },
        placeholder("type") { scroll.rules.type?.displayName.orEmpty() }
    )

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> = placeholders

    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) = Unit

    override fun clearInjectedPlaceholders() = Unit

    private fun level(item: ItemStack?): Int? =
        item?.let { stack -> inscribed.inscribed(stack).find { it.scroll == scroll }?.level }

    private fun onScroll(item: ItemStack?, value: (Scroll, Int) -> String): String? {
        val stack = item ?: return null
        return itemStore.scrollOf(stack)?.let { value(it, itemStore.usesLeft(stack)) }
    }

    private fun typeUsed(item: ItemStack?): String {
        val type = scroll.rules.type ?: return ""
        return item?.let { stack -> inscribed.inscribed(stack).count { it.scroll.rules.type == type }.toString() }
            .orEmpty()
    }

    private fun placeholder(name: String, value: (ItemStack?) -> String?): InjectablePlaceholder =
        object : DynamicInjectablePlaceholder(Pattern.compile(name)) {
            override fun getValue(p0: String, p1: PlaceholderContext): String? = value(p1.itemStack)
        }
}
