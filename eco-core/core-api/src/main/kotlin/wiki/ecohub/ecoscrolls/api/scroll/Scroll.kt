package wiki.ecohub.ecoscrolls.api.scroll

/** A scroll loaded from `scrolls/<id>.yml`. */
interface Scroll {
    /** The id, from the file name. */
    val id: String

    /** The `name`, with colour codes. */
    val name: String

    /** The scroll item's name and lore, and the lore and placeholders it adds to inscribed items. */
    val looks: ScrollLooks

    /** The highest level the scroll can be inscribed to. */
    val maxLevel: Int

    /** How many inscriptions one scroll item gives before it is used up. */
    val maxUses: Int

    /** `levels-per-limit`: how many levels share one point of scroll limit, null for one point per scroll. */
    val levelsPerLimit: Int?

    /** The `type`, or null for none. */
    val type: ScrollType?

    /** The `targets`: the items the scroll can be inscribed on. */
    val targets: List<ScrollTarget>

    /** The scrolls this one needs or cannot be inscribed beside. */
    val relations: ScrollRelations

    /** Where the scroll can be inscribed, and how its price scales. */
    val inscriptionOptions: InscriptionOptions
}
