package com.willfp.ecoscrolls.scrolls.service

/** A scroll type from `types.yml`: an item takes at most [limit] scrolls of one type. */
class ScrollType(
    val id: String,
    val displayName: String,
    val limit: Int
) {
    override fun equals(other: Any?): Boolean = other is ScrollType && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
