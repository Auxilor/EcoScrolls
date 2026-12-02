package com.willfp.ecoscrolls.commands

import com.willfp.ecoscrolls.EcoScrollsPlugin
import com.willfp.ecoscrolls.scrolls.Scrolls
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoScrollsPlugin.ecoScrollsCommand() = command(
    name = "ecoscrolls",
    permission = "ecoscrolls.command.ecoscrolls"
) {
    aliases("scrolls")

    reloadSubcommand(
        "ecoscrolls.command.reload",
        "count" to { Scrolls.values().size }
    )
    giveCommand()
    inscribeDirectCommand()
    openCommand()
}
