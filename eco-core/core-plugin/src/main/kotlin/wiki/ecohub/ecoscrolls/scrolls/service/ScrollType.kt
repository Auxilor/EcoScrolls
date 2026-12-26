package wiki.ecohub.ecoscrolls.scrolls.service

import wiki.ecohub.ecoscrolls.api.scroll.ScrollType as ApiScrollType

/** A scroll type from `types.yml`: an item takes at most [limit] scrolls of one type. */
class ScrollType(
    override val id: String,
    override val displayName: String,
    override val limit: Int
) : ApiScrollType {
    override fun equals(other: Any?): Boolean = other is ScrollType && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
