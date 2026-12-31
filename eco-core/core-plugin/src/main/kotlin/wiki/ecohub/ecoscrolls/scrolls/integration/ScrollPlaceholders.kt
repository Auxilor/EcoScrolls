package wiki.ecohub.ecoscrolls.scrolls.integration

import wiki.ecohub.ecoscrolls.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import wiki.ecohub.ecoscrolls.scrolls.ui.ScrollText
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.type.DynamicPlaceholderTemplate
import java.util.regex.Pattern

/** `%ecoscrolls_scroll_<id>:<identifier>%`: a scroll's `placeholders` entry for the item in context. */
class ScrollPlaceholders(
    private val scrolls: ScrollService,
    private val text: ScrollText
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        object : DynamicPlaceholderTemplate(plugin, PATTERN) {
            override fun getValue(args: String, context: PlaceholderContext): String? {
                val matcher = getPattern().matcher(args)

                return if (matcher.matches()) {
                    scrolls.find(matcher.group(1))?.let { text.placeholder(it, matcher.group(2), context) }.orEmpty()
                } else {
                    null
                }
            }
        }
    )
}

private val PATTERN: Pattern = Pattern.compile("scroll_([a-z0-9_]+):([a-zA-Z0-9_]+)")
