package wiki.ecohub.ecoscrolls.api

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionsManager
import wiki.ecohub.ecoscrolls.api.item.ScrollItemsManager
import wiki.ecohub.ecoscrolls.api.limit.ScrollLimitsManager
import wiki.ecohub.ecoscrolls.api.menu.ScrollMenusManager
import wiki.ecohub.ecoscrolls.api.scroll.ScrollsManager
import org.bukkit.Bukkit

/** EcoScrolls' public API, registered with Bukkit's services manager while EcoScrolls is enabled. */
interface EcoScrollsApi {
    /** Every loaded scroll, scroll type and target. */
    val scrolls: ScrollsManager

    /** Scroll items: which scroll an item is and its uses, `/ecoscrolls give`. */
    val items: ScrollItemsManager

    /** The scrolls inscribed on items: the inscription table, drag and drop and `/ecoscrolls inscribe`. */
    val inscriptions: InscriptionsManager

    /** Items' scroll limits: the `scroll_limit` item argument and the `add_scroll_limit` effect. */
    val limits: ScrollLimitsManager

    /** Opening the inscription table: `/inscribe` and `/ecoscrolls open`. */
    val menus: ScrollMenusManager

    /** Lookup of the registered API. */
    companion object {
        /**
         * Gets the API registered by EcoScrolls.
         *
         * @return The API.
         * @throws IllegalStateException If EcoScrolls is not enabled.
         */
        @JvmStatic
        fun get(): EcoScrollsApi =
            Bukkit.getServicesManager().load(EcoScrollsApi::class.java) ?: error("EcoScrolls is not enabled")
    }
}
