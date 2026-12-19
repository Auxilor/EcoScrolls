package wiki.ecohub.ecoscrolls.core.api

import wiki.ecohub.ecoscrolls.api.EcoScrollsApi
import wiki.ecohub.ecoscrolls.api.inscription.InscriptionsManager
import wiki.ecohub.ecoscrolls.api.item.ScrollItemsManager
import wiki.ecohub.ecoscrolls.api.limit.ScrollLimitsManager
import wiki.ecohub.ecoscrolls.api.menu.ScrollMenusManager
import wiki.ecohub.ecoscrolls.api.scroll.ScrollsManager

/** The API, as registered with the services manager. */
class EcoScrollsServices(
    override val scrolls: ScrollsManager,
    override val items: ScrollItemsManager,
    override val inscriptions: InscriptionsManager,
    override val limits: ScrollLimitsManager,
    override val menus: ScrollMenusManager
) : EcoScrollsApi
