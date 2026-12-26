package wiki.ecohub.ecoscrolls.inscription.integration

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollItemStore
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.modules.menus.drag.DragAndDropHandler
import wiki.ecohub.modules.menus.drag.DragAndDropResult

/** Inscribes an item by dropping a scroll on it in an inventory. */
class ScrollDragAndDrop(
    private val itemStore: ScrollItemStore,
    private val rules: InscriptionRules,
    private val inscription: InscriptionService,
    private val settings: InscriptionSettings
) : DragAndDropHandler {
    override val id = "ecoscrolls:inscribe"

    override fun matches(cursor: ItemStack, current: ItemStack): Boolean {
        val scroll = itemStore.scrollOf(cursor)

        return !current.isEcoEmpty && scroll != null && scroll.inscription.dragAndDrop &&
            rules.denialReason(current, scroll) != InscriptionDenialReason.OTHER
    }

    /**
     * [DragAndDropResult.APPLIED] makes eco take one item from the cursor, so the uses are reset
     * first and the next scroll in the stack starts full.
     */
    override fun apply(player: Player, cursor: ItemStack, current: ItemStack): DragAndDropResult {
        val scroll = itemStore.scrollOf(cursor)

        return when {
            scroll == null || !inscription.tryInscribe(current, scroll, player) -> {
                DragAndDropResult.DENIED
            }
            itemStore.usesLeft(cursor) > 1 -> {
                itemStore.useScroll(cursor)
                DragAndDropResult.DENIED
            }
            else -> {
                itemStore.setUsesLeft(cursor, scroll.maxUses)
                applyRestOfStack(player, cursor, current, scroll)
                DragAndDropResult.APPLIED
            }
        }
    }

    private fun applyRestOfStack(player: Player, cursor: ItemStack, current: ItemStack, scroll: Scroll) {
        if (!settings.dragAndDropStack || scroll.maxUses != 1) {
            return
        }

        var applied = 0
        while (
            applied < cursor.amount - 1 &&
            rules.canInscribe(current, scroll) &&
            inscription.tryInscribe(current, scroll, player)
        ) {
            applied++
        }
        cursor.amount -= applied
    }
}
