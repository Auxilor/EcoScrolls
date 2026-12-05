package com.willfp.ecoscrolls.api.scroll

/** A scroll type from `types.yml`: an item takes at most [limit] scrolls of one type. */
interface ScrollType {
    val id: String

    /** The `display-name`, formatted. */
    val displayName: String

    val limit: Int
}
