package wiki.ecohub.ecoscrolls.targets.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypeAny

/** The built-in `all` target: every item of every other target, in any slot. */
class AllTarget(
    override val displayName: String,
    private val others: () -> Collection<Target>
) : Target {
    override val id = ALL

    override val slot: SlotType = SlotTypeAny

    override val items: List<TestableItem> by lazy { others().flatMap { it.items } }

    override fun scrollLimitFor(itemStack: ItemStack): Int? = null

    override fun equals(other: Any?): Boolean = other is AllTarget

    override fun hashCode(): Int = id.hashCode()

    companion object {
        const val ALL = "all"
    }
}
