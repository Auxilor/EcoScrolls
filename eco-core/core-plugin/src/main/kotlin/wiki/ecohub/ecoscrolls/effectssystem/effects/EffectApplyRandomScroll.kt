package wiki.ecohub.ecoscrolls.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.scrolls.service.Scroll
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollTypeService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

class EffectApplyRandomScroll(
    private val scrolls: ScrollService,
    private val types: ScrollTypeService,
    private val rules: InscriptionRules,
    private val inscription: InscriptionService
) : Effect<NoCompileData>("apply_random_scroll") {
    override val description = "Inscribes the found item with a randomly chosen scroll that it can be inscribed with."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Requires a trigger that provides an item, such as inscribe or try_inscribe."
    )

    override val isPermanent = false

    override val arguments = arguments {
        optional(
            "scrolls",
            description = "The ids of the scrolls to choose from. If empty, all registered scrolls are considered.",
            type = ArgType.STRING_LIST
        )
        optional(
            "type",
            description = "If specified, only scrolls of this scroll type are considered.",
            type = ArgType.STRING
        )
        optional(
            "allow_unsafe",
            description = "If true, scrolls the item does not meet the requirements for can still be chosen.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val allowUnsafe = config.getBool("allow_unsafe")

        val scrollList = config.getStrings("scrolls")
        var candidates: Collection<Scroll> = if (scrollList.isNotEmpty()) {
            scrollList.mapNotNull { scrolls.find(it) }
        } else {
            scrolls.all()
        }

        val typeId = config.getStringOrNull("type")
        if (typeId != null) {
            val type = types.find(typeId)
            candidates = candidates.filter { type != null && it.rules.type == type }
        }

        val scroll = candidates
            .filter { if (allowUnsafe) rules.matchesTarget(item, it) else rules.canInscribe(item, it) }
            .randomOrNull()

        scroll?.let { inscription.inscribe(item, it) }

        return scroll != null
    }
}
