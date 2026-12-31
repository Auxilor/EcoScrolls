package wiki.ecohub.ecoscrolls.effectssystem.triggers

import org.bukkit.event.EventHandler
import wiki.ecohub.ecoscrolls.api.event.ScrollTryInscribeEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

object TriggerTryInscribe : Trigger("try_inscribe") {
    override val description =
        "Fires when the player attempts to inscribe an item with a scroll, before the inscription is applied."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "The inscription can still fail or be cancelled after this fires, such as when requirements are not met."
    )

    override val parameters = setOf(
        TriggerParameter.ITEM,
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The item being inscribed with the scroll."
    )

    @EventHandler
    fun handle(event: ScrollTryInscribeEvent) {
        this.dispatch(
            event.player.toDispatcher(),
            TriggerData(
                player = event.player,
                item = event.itemStack,
                event = event
            )
        )
    }
}
