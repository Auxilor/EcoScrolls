package com.willfp.ecoscrolls.scrolls.service

import com.willfp.ecoscrolls.api.scroll.Scroll as ApiScroll
import com.willfp.ecoscrolls.core.registry.ConfigDrivenRegistry

/** The loaded scrolls. */
class ScrollService(
    private val registry: ConfigDrivenRegistry<Scroll>
) {
    fun all(): Collection<Scroll> = registry.all()

    fun find(id: String?): Scroll? = registry.find(id)

    /** The loaded scroll with the id of [scroll], which may be one from before a reload. */
    fun loaded(scroll: ApiScroll): Scroll? = find(scroll.id)
}
