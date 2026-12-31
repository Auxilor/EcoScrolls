package wiki.ecohub.ecoscrolls.scrolls.integration

import wiki.ecohub.core.plugin.EcoPlugin

/** The config.yml values the scrolls slice reads. */
class ScrollSettings(private val plugin: EcoPlugin) {
    /** `lore-order`: scroll type ids, and `other`, in the order inscribed lore is shown. */
    @Volatile
    var loreOrder: List<String> = emptyList()
        private set

    fun reload() {
        loreOrder = plugin.configYml.getStrings("lore-order")
    }
}
