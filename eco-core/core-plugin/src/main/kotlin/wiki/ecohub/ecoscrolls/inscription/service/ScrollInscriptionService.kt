package wiki.ecohub.ecoscrolls.inscription.service

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason
import wiki.ecohub.ecoscrolls.api.inscription.InscriptionsManager
import wiki.ecohub.ecoscrolls.api.scroll.Scroll as ApiScroll
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The scrolls inscribed on items, for the API. API scrolls resolve to the loaded scroll with their id. */
class ScrollInscriptionService(
    private val scrolls: ScrollService,
    private val inscribed: InscribedScrollStore,
    private val rules: InscriptionRules,
    private val inscription: InscriptionService
) : InscriptionsManager {
    override fun getInscribed(itemStack: ItemStack): Map<ApiScroll, Int> =
        inscribed.inscribed(itemStack).associateTo(LinkedHashMap()) { it.scroll to it.level }

    override fun getLevel(itemStack: ItemStack, scroll: ApiScroll): Int =
        scrolls.loaded(scroll)?.let { inscribed.levelOf(itemStack, it) } ?: 0

    override fun getDenialReason(itemStack: ItemStack, scroll: ApiScroll): InscriptionDenialReason? {
        val loaded = scrolls.loaded(scroll) ?: return InscriptionDenialReason.OTHER

        return rules.denialReason(itemStack, loaded)
    }

    override fun canInscribe(itemStack: ItemStack, scroll: ApiScroll, player: Player): Boolean =
        scrolls.loaded(scroll)?.let { rules.canInscribe(itemStack, it, player) } == true

    override fun tryInscribe(itemStack: ItemStack, scroll: ApiScroll, player: Player): Boolean =
        scrolls.loaded(scroll)?.let { inscription.tryInscribe(itemStack, it, player) } == true

    override fun inscribe(itemStack: ItemStack, scroll: ApiScroll): Boolean =
        onLoaded(scroll) { inscription.inscribe(itemStack, it) }

    override fun setLevel(itemStack: ItemStack, scroll: ApiScroll, level: Int): Boolean =
        onLoaded(scroll) { inscribed.setLevel(itemStack, it, level) }

    override fun uninscribe(itemStack: ItemStack, scroll: ApiScroll): Boolean =
        getLevel(itemStack, scroll) > 0 && onLoaded(scroll) { inscribed.setLevel(itemStack, it, 0) }

    private fun onLoaded(scroll: ApiScroll, action: (Scroll) -> Unit): Boolean {
        val loaded = scrolls.loaded(scroll) ?: return false
        action(loaded)
        return true
    }
}
