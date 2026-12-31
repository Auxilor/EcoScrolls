package wiki.ecohub.ecoscrolls.targets.integration

import wiki.ecohub.ecoscrolls.core.error.LoadContext
import wiki.ecohub.ecoscrolls.core.error.LoadReport
import wiki.ecohub.ecoscrolls.targets.service.ConfiguredTarget
import wiki.ecohub.ecoscrolls.targets.service.ScrollLimitSetting
import wiki.ecohub.ecoscrolls.targets.service.TargetService
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.slot.SlotTypes

/** Reads `targets.yml` into the [TargetService]. */
class TargetLoader(
    private val plugin: EcoPlugin,
    private val targetsYml: TargetsYml,
    private val targets: TargetService,
    private val report: LoadReport
) {
    fun reload() {
        val context = LoadContext(ViolationContext(plugin, "targets.yml"), report)

        val loaded = targetsYml.getSubsections("targets").mapNotNull { load(it, context) }
        targets.reload(loaded, plugin.langYml.getFormattedString("all"))
        report.recordLoaded("targets", loaded.size)
    }

    private fun load(config: Config, context: LoadContext): ConfiguredTarget? {
        val id = config.getString("id")
        val slot = SlotTypes[config.getString("slot")]

        if (slot == null) {
            context.violation(
                param = "targets.$id.slot",
                message = "Invalid slot type: ${config.getString("slot")}, " +
                    "options are ${SlotTypes.values().map { it.id }}"
            )
            return null
        }

        return ConfiguredTarget(
            id = id,
            displayName = config.getFormattedString("display-name"),
            slot = slot,
            lookups = config.getStrings("items"),
            scrollLimit = ScrollLimitSetting(
                fixed = config.getIntOrNull("scroll-limit"),
                expression = config.getStringOrNull("scroll-limit")
            ),
            logger = plugin.logger
        )
    }
}
