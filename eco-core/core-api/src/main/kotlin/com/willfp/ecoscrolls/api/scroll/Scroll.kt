package com.willfp.ecoscrolls.api.scroll

/** A scroll loaded from `scrolls/<id>.yml`. */
interface Scroll {
    val id: String

    /** The `name`, with colour codes. */
    val name: String

    /** The highest level the scroll can be inscribed to. */
    val maxLevel: Int

    /** How many inscriptions one scroll item gives before it is used up. */
    val maxUses: Int
}
