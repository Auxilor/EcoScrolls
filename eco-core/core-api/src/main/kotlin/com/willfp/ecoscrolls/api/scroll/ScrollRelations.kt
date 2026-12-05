package com.willfp.ecoscrolls.api.scroll

/** The other scrolls a scroll needs or cannot sit beside. */
data class ScrollRelations(
    /** `conflicts`: ids of scrolls that cannot be on the same item. */
    val conflicts: List<String>,
    /** `requirements`: scrolls the item must have first. */
    val requirements: List<ScrollRequirement>,
    /** `remove-requirements`: inscribing takes the required scrolls off. */
    val removeRequirements: Boolean
)

/** One `requirements` entry: [scrollId] at [level] or above, at least level 1 when null. */
data class ScrollRequirement(
    val scrollId: String,
    val level: Int?
)
