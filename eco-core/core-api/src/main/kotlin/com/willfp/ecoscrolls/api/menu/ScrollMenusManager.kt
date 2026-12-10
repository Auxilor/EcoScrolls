package com.willfp.ecoscrolls.api.menu

import org.bukkit.entity.Player

/** Opens EcoScrolls menus. */
interface ScrollMenusManager {
    /** The inscription table, as `/inscribe` opens. */
    fun openInscriptionTable(player: Player)
}
