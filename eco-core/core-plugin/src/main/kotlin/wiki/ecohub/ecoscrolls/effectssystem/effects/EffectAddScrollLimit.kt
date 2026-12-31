package wiki.ecohub.ecoscrolls.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

class EffectAddScrollLimit(
    private val limits: ScrollLimitService
) : Effect<NoCompileData>("add_scroll_limit") {
    override val description = "Adds to the scroll limit of the found item. A negative amount removes from it."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "The scroll limit of the item never goes below 0. Items with no scroll limit are not changed.",
        "Scrolls already on the item stay if the limit goes below the amount used."
    )

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The amount of scroll limit to add. Use a negative number to remove limit.",
            type = ArgType.EXPRESSION,
            example = "1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        return limits.addLimit(item, config.getDoubleFromExpression("amount", data))
    }
}
