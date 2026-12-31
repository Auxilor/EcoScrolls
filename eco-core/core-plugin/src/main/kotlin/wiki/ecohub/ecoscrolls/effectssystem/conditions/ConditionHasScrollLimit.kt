package wiki.ecohub.ecoscrolls.effectssystem.conditions

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoscrolls.inscription.model.UNLIMITED
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider

class ConditionHasScrollLimit(
    private val limits: ScrollLimitService
) : Condition<NoCompileData>("has_scroll_limit") {
    override val description = "Passes when the item has at least the specified amount of free scroll limit."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Items with no scroll limit always pass.",
        "Needs a holder that provides an item, such as scroll inscription conditions."
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The minimum free scroll limit the item must have.",
            type = ArgType.EXPRESSION,
            example = "1"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val item = holder.getProvider<ItemStack>() ?: return false
        return limits.getLimit(item) == UNLIMITED ||
                limits.getFreeLimit(item) >= config.getDoubleFromExpression("amount", dispatcher.get<Player>())
    }
}
