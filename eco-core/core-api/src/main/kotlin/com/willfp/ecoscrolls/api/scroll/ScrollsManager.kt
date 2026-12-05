package com.willfp.ecoscrolls.api.scroll

import org.bukkit.inventory.ItemStack

/** Every loaded scroll, scroll type and target. */
interface ScrollsManager {
    /** Every loaded scroll, sorted by id. */
    fun getScrolls(): Collection<Scroll>

    fun getScroll(id: String): Scroll?

    /** Every scroll type in `types.yml`. */
    fun getTypes(): Collection<ScrollType>

    fun getType(id: String): ScrollType?

    /** Every target in `targets.yml`, and the built-in `all` target. */
    fun getTargets(): Collection<ScrollTarget>

    fun getTarget(id: String): ScrollTarget?

    /** The targets in `targets.yml` that [itemStack] is one of, never `all`. */
    fun getTargetsOf(itemStack: ItemStack): List<ScrollTarget>
}
