package com.willfp.ecoscrolls.targets.service

import com.willfp.ecoscrolls.api.scroll.ScrollTarget
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

/** A group of items scrolls can be inscribed on, from `targets.yml`. */
interface Target : ScrollTarget {
    val slot: SlotType
    val items: List<TestableItem>

    override fun matches(itemStack: ItemStack): Boolean = items.any { it.matches(itemStack) }
}
