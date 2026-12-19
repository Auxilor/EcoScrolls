package wiki.ecohub.ecoscrolls.scrolls.model

/**
 * The scroll limit a scroll at [level] takes up: one for the whole scroll by default, one per
 * [levelsPerLimit] levels when set, nothing when that is zero or less.
 */
fun limitCost(level: Int, levelsPerLimit: Int?): Int = when {
    level <= 0 -> 0
    levelsPerLimit == null -> 1
    levelsPerLimit <= 0 -> 0
    else -> 1 + (level - 1) / levelsPerLimit
}
