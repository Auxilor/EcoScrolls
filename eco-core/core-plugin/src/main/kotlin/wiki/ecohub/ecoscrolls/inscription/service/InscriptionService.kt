package wiki.ecohub.ecoscrolls.inscription.service

import wiki.ecohub.ecoscrolls.api.event.ScrollInscribeEvent
import wiki.ecohub.ecoscrolls.api.event.ScrollTryInscribeEvent
import wiki.ecohub.ecoscrolls.core.event.EventDispatcher
import wiki.ecohub.ecoscrolls.inscription.integration.InscriptionSettings
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.TriggerData

/** Inscribes items with scrolls. */
class InscriptionService(
    private val rules: InscriptionRules,
    private val inscribed: InscribedScrollStore,
    private val settings: InscriptionSettings,
    private val events: EventDispatcher
) {
    /** Adds one level of [scroll] to [item] with no checks, taking off its requirements if it removes them. */
    fun inscribe(item: ItemStack, scroll: Scroll) {
        val next = scroll.getLevel(inscribed.levelOf(item, scroll) + 1)
        val levels = inscribed.inscribed(item).filterTo(LinkedHashSet()) { it.scroll != scroll } + next
        val requirements = scroll.rules.relations.requirements.map { it.scrollId }

        inscribed.setInscribed(
            item,
            if (scroll.rules.relations.removeRequirements) {
                levels.filterTo(LinkedHashSet()) { it.scroll.id !in requirements }
            } else {
                levels
            }
        )
    }

    /**
     * [player] inscribes [item] with [scroll], as in the inscription table and drag and drop: fires
     * [ScrollTryInscribeEvent], checks, charges, runs the apply or deny effects and fires
     * [ScrollInscribeEvent] on success.
     */
    fun tryInscribe(item: ItemStack, scroll: Scroll, player: Player): Boolean {
        if (!events.dispatch(ScrollTryInscribeEvent(player, scroll, item))) {
            return false
        }

        val attempt = attempt(item, scroll, player)

        if (attempt.inscribed) {
            settings.applyEffects?.trigger(trigger(item, scroll, player))
            events.dispatch(ScrollInscribeEvent(player, scroll, item))
        } else {
            deny(item, scroll, player, attempt)
        }

        return attempt.inscribed
    }

    /** Checks and charges for one inscription, then inscribes, with no events or deny feedback. */
    fun attempt(item: ItemStack, scroll: Scroll, player: Player): InscriptionAttempt {
        val notMet = if (rules.canInscribe(item, scroll)) rules.notMetConditions(item, scroll, player) else null

        return when {
            notMet == null -> {
                InscriptionAttempt(false)
            }
            notMet.isNotEmpty() -> {
                val trigger = TriggerData(player = player, item = item).dispatch(player.toDispatcher())
                notMet.forEach { it.notMetEffects?.trigger(trigger) }
                InscriptionAttempt(false, notMet)
            }
            !rules.canAfford(item, scroll, player) -> {
                InscriptionAttempt(false)
            }
            else -> {
                complete(item, scroll, player)
                InscriptionAttempt(true)
            }
        }
    }

    private fun complete(item: ItemStack, scroll: Scroll, player: Player) {
        scroll.inscription.price.pay(player, rules.priceMultiplier(item, scroll))

        inscribe(item, scroll)

        scroll.inscription.effects?.trigger(
            player.toDispatcher(),
            TriggerData(player = player, item = item, value = levelOrOne(item, scroll).toDouble())
        )

        settings.inscribeSound?.playTo(player)
    }

    private fun deny(item: ItemStack, scroll: Scroll, player: Player, attempt: InscriptionAttempt) {
        settings.denyEffects?.trigger(trigger(item, scroll, player))
        settings.failSound?.playTo(player)

        val reason = rules.denialReason(item, scroll)
        val messageKey = when {
            reason != null -> reason.messageKey
            !rules.canAfford(item, scroll, player) -> "denied-cannot-afford"
            attempt.hasConditionFeedback -> null
            else -> "denied-conditions"
        }

        messageKey?.let { player.sendMessage(settings.message(it)) }
    }

    private fun trigger(item: ItemStack, scroll: Scroll, player: Player): DispatchedTrigger {
        val level = levelOrOne(item, scroll)

        return TriggerData(player = player, item = item, text = scroll.name, value = level.toDouble())
            .dispatch(player.toDispatcher())
            .apply {
                addPlaceholder(NamedValue(identifier = "scroll", value = scroll.name))
                addPlaceholder(NamedValue(identifier = "scroll_id", value = scroll.id))
                addPlaceholder(NamedValue(identifier = "level", value = level.toString()))
            }
    }

    private fun levelOrOne(item: ItemStack, scroll: Scroll): Int =
        inscribed.levelOf(item, scroll).takeIf { it > 0 } ?: 1
}
