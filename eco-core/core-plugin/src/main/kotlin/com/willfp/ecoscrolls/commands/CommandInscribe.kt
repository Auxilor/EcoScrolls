package com.willfp.ecoscrolls.commands

import com.willfp.ecoscrolls.inscription.ui.InscriptionTable
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.inscribeCommand(table: InscriptionTable) = playerCommand(
    name = "inscribe",
    permission = "ecoscrolls.command.inscribe"
) {
    executes {
        table.openInscriptionTable(sender)
    }
}
