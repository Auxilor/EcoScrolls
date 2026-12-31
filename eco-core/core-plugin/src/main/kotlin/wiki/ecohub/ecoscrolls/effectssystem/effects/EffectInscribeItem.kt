package wiki.ecohub.ecoscrolls.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

class EffectInscribeItem(
    private val scrolls: ScrollService,
    private val inscription: InscriptionService
) : Effect<NoCompileData>("inscribe_item") {
    override val description = "Inscribes the found item with the specified scroll, increasing its level by one."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Requires a trigger that provides an item, such as inscribe or try_inscribe."
    )

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "scroll",
            message = "You must specify the scroll!",
            description = "The id of the scroll to inscribe onto the item.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val scroll = scrolls.find(config.getString("scroll"))

        scroll?.let { inscription.inscribe(item, it) }

        return scroll != null
    }
}
