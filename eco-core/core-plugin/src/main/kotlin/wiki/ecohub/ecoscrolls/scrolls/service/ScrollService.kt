package wiki.ecohub.ecoscrolls.scrolls.service

import wiki.ecohub.ecoscrolls.api.scroll.Scroll as ApiScroll
import wiki.ecohub.ecoscrolls.core.registry.ConfigDrivenRegistry

/** The loaded scrolls. */
class ScrollService(
    private val registry: ConfigDrivenRegistry<Scroll>
) {
    fun all(): Collection<Scroll> = registry.all()

    fun find(id: String?): Scroll? = registry.find(id)

    /** The loaded scroll with the id of [scroll], which may be one from before a reload. */
    fun loaded(scroll: ApiScroll): Scroll? = find(scroll.id)
}
