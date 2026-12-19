package wiki.ecohub.ecoscrolls.inscription.service

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason
import wiki.ecohub.ecoscrolls.api.scroll.ScrollRequirement
import wiki.ecohub.ecoscrolls.scrolls.model.InscriptionCheck
import wiki.ecohub.ecoscrolls.scrolls.model.denialReason
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.rules.condition.ConditionBlock
import wiki.ecohub.rules.holder.ItemProvidedHolder
import wiki.ecohub.ui.placeholder.placeholderContext

/** Whether an item can take a scroll, and what it costs. */
class InscriptionRules(
    private val scrolls: ScrollService,
    private val inscribed: InscribedScrollStore,
    private val limits: ScrollLimitService
) {
    /** Why [item] cannot take one more level of [scroll], or null when it can. */
    fun denialReason(item: ItemStack, scroll: Scroll): InscriptionDenialReason? {
        val current = inscribed.inscribed(item)
        val level = current.find { it.scroll == scroll }?.level ?: 0
        val atMaxLevel = level >= scroll.maxLevel
        val type = scroll.rules.type

        return denialReason(
            InscriptionCheck(
                matchesTarget = matchesTarget(item, scroll),
                atMaxLevel = atMaxLevel,
                exceedsLimit = !atMaxLevel && limits.exceeds(item, scroll, level),
                conflicts = current.any { it.scroll.conflictsWith(scroll) },
                requirementsMet = scroll.rules.relations.requirements.all { isMet(it, item) },
                typeFull = type != null && current.none { it.scroll == scroll } &&
                    current.count { it.scroll.rules.type == type } >= type.limit
            )
        )
    }

    fun canInscribe(item: ItemStack, scroll: Scroll): Boolean = denialReason(item, scroll) == null

    /** [canInscribe], and [player] meets the scroll's inscription conditions. */
    fun canInscribe(item: ItemStack, scroll: Scroll, player: Player): Boolean =
        canInscribe(item, scroll) && notMetConditions(item, scroll, player).isEmpty()

    fun matchesTarget(item: ItemStack, scroll: Scroll): Boolean = scroll.rules.targets.any { it.matches(item) }

    /** The inscription conditions [player] does not meet, checked against the next level of [scroll]. */
    fun notMetConditions(item: ItemStack, scroll: Scroll, player: Player): List<ConditionBlock<*>> {
        val holder = ItemProvidedHolder(scroll.getLevel(inscribed.levelOf(item, scroll) + 1), item)

        return scroll.inscription.conditions.filterNot { it.isMet(player.toDispatcher(), holder) }
    }

    fun canAfford(item: ItemStack, scroll: Scroll, player: Player): Boolean =
        scroll.inscription.price.canAfford(player, priceMultiplier(item, scroll))

    /** `price-level-multiplier` for the level [scroll] is at on [item]; 1 with no item or no multiplier. */
    fun priceMultiplier(item: ItemStack?, scroll: Scroll): Double {
        val expression = scroll.inscription.priceLevelMultiplier

        return if (item == null || expression == null) {
            1.0
        } else {
            evaluateExpressionOrNull(
                expression.replace(oldValue = "%level%", newValue = inscribed.levelOf(item, scroll).toString()),
                placeholderContext(item = item)
            ) ?: 1.0
        }
    }

    fun priceDisplay(player: Player, item: ItemStack?, scroll: Scroll): String =
        scroll.inscription.price.getDisplay(player, priceMultiplier(item, scroll))

    private fun isMet(requirement: ScrollRequirement, item: ItemStack): Boolean {
        val required = scrolls.find(requirement.scrollId) ?: return false
        return inscribed.levelOf(item, required) >= requirement.level ?: 1
    }
}
