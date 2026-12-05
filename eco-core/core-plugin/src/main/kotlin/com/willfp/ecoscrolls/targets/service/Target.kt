package com.willfp.ecoscrolls.targets.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

/** A group of items scrolls can be inscribed on, from `targets.yml`. */
interface Target {
    val id: String
    val displayName: String
    val slot: SlotType
    val items: List<TestableItem>

    /** The scroll limit this target gives [itemStack], or null for none. */
    fun scrollLimitFor(itemStack: ItemStack): Int?

    fun matches(itemStack: ItemStack): Boolean = items.any { it.matches(itemStack) }
}
