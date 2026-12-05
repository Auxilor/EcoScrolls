package com.willfp.ecoscrolls.scrolls.integration

import com.willfp.ecoscrolls.scrolls.service.InscribedScrollStore
import com.willfp.ecoscrolls.scrolls.service.ScrollLevel
import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.holder.slot.ItemHolderFinder
import wiki.ecohub.rules.holder.slot.SlotType

/** Gives every inscribed scroll as a holder, in the slots of its targets. */
class ScrollFinder(
    private val inscribed: InscribedScrollStore
) : ItemHolderFinder<ScrollLevel>() {
    override fun find(item: ItemStack): List<ScrollLevel> = inscribed.inscribed(item).toList()

    override fun isValidInSlot(holder: ScrollLevel, slot: SlotType): Boolean =
        holder.scroll.rules.targets.any { it.slot.isOrContains(slot) }
}
