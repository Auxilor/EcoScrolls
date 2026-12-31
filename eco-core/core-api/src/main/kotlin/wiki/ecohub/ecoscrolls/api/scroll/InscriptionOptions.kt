package wiki.ecohub.ecoscrolls.api.scroll

/** Where a scroll can be inscribed, and how its price scales. */
data class InscriptionOptions(
    /** `inscription.drag-and-drop`. */
    val dragAndDrop: Boolean,
    /** `inscription.inscription-table`. */
    val inscriptionTable: Boolean,
    /** `inscription.price-level-multiplier`, an expression in `%level%`, or null for none. */
    val priceLevelMultiplier: String?
)
