package wiki.ecohub.ecoscrolls.api.event

import wiki.ecohub.ecoscrolls.api.scroll.Scroll
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/** Fired after [player] inscribes [itemStack] with [scroll] in the inscription table or by drag and drop. */
class ScrollInscribeEvent(
    player: Player,
    override val scroll: Scroll,
    /** The item that was inscribed. */
    val itemStack: ItemStack
) : PlayerEvent(player), ScrollEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Bukkit handler list holder. */
    companion object {
        /** The handlers for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
