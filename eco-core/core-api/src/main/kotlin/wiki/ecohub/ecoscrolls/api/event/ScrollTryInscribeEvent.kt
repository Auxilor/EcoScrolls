package wiki.ecohub.ecoscrolls.api.event

import wiki.ecohub.ecoscrolls.api.scroll.Scroll
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * Fired when [player] tries to inscribe [itemStack] with [scroll], before any check.
 * Cancelling it stops the attempt with no message, sound or deny effects.
 */
class ScrollTryInscribeEvent(
    player: Player,
    override val scroll: Scroll,
    /** The item being inscribed. */
    val itemStack: ItemStack
) : PlayerEvent(player), Cancellable, ScrollEvent {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Bukkit handler list holder. */
    companion object {
        /** The handlers for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
