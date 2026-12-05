package com.willfp.ecoscrolls.scrolls.service

import com.willfp.ecoscrolls.api.scroll.ScrollsManager
import com.willfp.ecoscrolls.core.registry.ConfigDrivenRegistry

/** The loaded scrolls. */
class ScrollService(
    private val registry: ConfigDrivenRegistry<Scroll>
) : ScrollsManager {
    fun all(): Collection<Scroll> = registry.all()

    fun find(id: String?): Scroll? = registry.find(id)

    override fun getScrolls(): Collection<Scroll> = all()

    override fun getScroll(id: String): Scroll? = find(id)
}
