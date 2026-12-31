package wiki.ecohub.ecoscrolls.inscription.integration

import wiki.ecohub.ecoscrolls.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoscrolls.inscription.model.UNLIMITED
import wiki.ecohub.ecoscrolls.inscription.model.freeLimit
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.type.DynamicPlaceholderTemplate
import java.util.regex.Pattern

/** `%ecoscrolls_limit_used%`, `_total%` and `_free%` for the item in context; empty when it has no limit. */
class ScrollLimitPlaceholders(
    private val limits: ScrollLimitService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        object : DynamicPlaceholderTemplate(plugin, PATTERN) {
            override fun getValue(args: String, context: PlaceholderContext): String {
                val item = context.itemStack ?: return ""
                val limit = limits.getLimit(item)
                val used = limits.getUsedLimit(item)

                return when {
                    args == "limit_used" -> used.toString()
                    limit == UNLIMITED -> ""
                    args == "limit_total" -> limit.toString()
                    else -> freeLimit(limit, used).toString()
                }
            }
        }
    )
}

private val PATTERN: Pattern = Pattern.compile("limit_(used|total|free)")
