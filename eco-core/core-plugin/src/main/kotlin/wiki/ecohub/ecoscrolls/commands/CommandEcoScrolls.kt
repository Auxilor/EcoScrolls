package wiki.ecohub.ecoscrolls.commands

import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoScrollsCommand(services: CommandServices) = command(
    name = "ecoscrolls",
    permission = "ecoscrolls.command.ecoscrolls"
) {
    aliases("scrolls")

    reloadSubcommand(
        "ecoscrolls.command.reload",
        "count" to { services.scrolls.all().size }
    )
    giveCommand(services)
    inscribeDirectCommand(services)
    openCommand(services)
}
