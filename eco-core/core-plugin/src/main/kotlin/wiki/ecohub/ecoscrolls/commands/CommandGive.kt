package wiki.ecohub.ecoscrolls.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.itemAmountCompletions
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.text.StringUtils

private const val AMOUNT_ARGS = 3

internal fun CommandBuilder<CommandSender>.giveCommand(services: CommandServices) = subcommand(
    name = "give",
    permission = "ecoscrolls.command.give"
) {
    executes {
        val receiver = player(0, "needs-player")
        val scrollId = argument(1, "needs-scroll")
        val amount = intOrDefault(index = 2, default = 1)

        if (amount <= 0) {
            fail("invalid-amount")
        }

        val scroll = services.scrolls.find(scrollId) ?: fail("invalid-scroll")
        val itemStack = scroll.itemStack.apply { this.amount = amount }

        receiver.runOwned(plugin) {
            receiver.giveOrDrop(itemStack)

            sender.sendMessage(
                plugin.langYml.getMessage("give-success", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace(oldValue = "%scroll%", newValue = scroll.name)
                    .replace(oldValue = "%player%", newValue = receiver.name)
            )
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.scrolls.all().map { it.id }
            AMOUNT_ARGS -> itemAmountCompletions
            else -> emptyList()
        }
    }
}
