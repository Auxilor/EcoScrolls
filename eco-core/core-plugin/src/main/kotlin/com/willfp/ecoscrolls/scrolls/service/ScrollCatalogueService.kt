package com.willfp.ecoscrolls.scrolls.service

import com.willfp.ecoscrolls.api.scroll.ScrollsManager
import com.willfp.ecoscrolls.targets.service.Target
import com.willfp.ecoscrolls.targets.service.TargetService
import org.bukkit.inventory.ItemStack

/** The loaded scrolls, scroll types and targets, for the API. */
class ScrollCatalogueService(
    private val scrolls: ScrollService,
    private val types: ScrollTypeService,
    private val targets: TargetService
) : ScrollsManager {
    override fun getScrolls(): Collection<Scroll> = scrolls.all()

    override fun getScroll(id: String): Scroll? = scrolls.find(id)

    override fun getTypes(): Collection<ScrollType> = types.all()

    override fun getType(id: String): ScrollType? = types.find(id)

    override fun getTargets(): Collection<Target> = targets.all()

    override fun getTarget(id: String): Target? = targets.find(id)

    override fun getTargetsOf(itemStack: ItemStack): List<Target> = targets.targetsOf(itemStack)
}
