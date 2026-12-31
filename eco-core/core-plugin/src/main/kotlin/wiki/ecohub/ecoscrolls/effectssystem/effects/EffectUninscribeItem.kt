package wiki.ecohub.ecoscrolls.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

class EffectUninscribeItem(
    private val scrolls: ScrollService,
    private val inscribed: InscribedScrollStore
) : Effect<NoCompileData>("uninscribe_item") {
    override val description = "Removes or decreases the level of the specified scroll on the found item."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Requires a trigger that provides an item, such as inscribe or try_inscribe.",
        "Does nothing if the item does not have the specified scroll inscribed."
    )

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "scroll",
            message = "You must specify the scroll!",
            description = "The id of the scroll to remove or decrease on the item.",
            type = ArgType.STRING
        )
        optional(
            "type",
            description = "Whether to fully remove the scroll, or decrease its level by one.",
            type = ArgType.STRING,
            default = "remove",
            choices = listOf("remove", "decrease")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val scroll = scrolls.find(config.getString("scroll"))
        val current = scroll?.let { inscribed.levelOf(item, it) } ?: 0

        if (scroll != null && current > 0) {
            val decrease = config.getStringOrNull("type") == "decrease"
            inscribed.setLevel(item, scroll, if (decrease) current - 1 else 0)
        }

        return current > 0
    }
}
