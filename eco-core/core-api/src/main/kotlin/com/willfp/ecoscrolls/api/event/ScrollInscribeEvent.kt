package com.willfp.ecoscrolls.api.event

import com.willfp.ecoscrolls.api.scroll.Scroll
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/** Fired after [player] inscribes [itemStack] with [scroll] in the inscription table or by drag and drop. */
class ScrollInscribeEvent(
    player: Player,
    override val scroll: Scroll,
    val itemStack: ItemStack
) : PlayerEvent(player), ScrollEvent {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
