package com.willfp.ecoscrolls.core.api

import com.willfp.ecoscrolls.api.EcoScrollsApi
import com.willfp.ecoscrolls.api.inscription.InscriptionsManager
import com.willfp.ecoscrolls.api.item.ScrollItemsManager
import com.willfp.ecoscrolls.api.limit.ScrollLimitsManager
import com.willfp.ecoscrolls.api.menu.ScrollMenusManager
import com.willfp.ecoscrolls.api.scroll.ScrollsManager

/** The API, as registered with the services manager. */
class EcoScrollsServices(
    override val scrolls: ScrollsManager,
    override val items: ScrollItemsManager,
    override val inscriptions: InscriptionsManager,
    override val limits: ScrollLimitsManager,
    override val menus: ScrollMenusManager
) : EcoScrollsApi
