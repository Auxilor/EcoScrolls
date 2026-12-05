package com.willfp.ecoscrolls.api.menu

import org.bukkit.entity.Player

interface ScrollMenusManager {
    /** The inscription table, as `/inscribe` opens. */
    fun openInscriptionTable(player: Player)
}
