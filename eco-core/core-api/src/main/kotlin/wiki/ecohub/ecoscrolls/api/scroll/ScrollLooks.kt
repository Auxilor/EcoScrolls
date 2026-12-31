package wiki.ecohub.ecoscrolls.api.scroll

/** How a scroll and its inscriptions are shown, as written in the scroll's config. */
data class ScrollLooks(
    /** The `name`, with colour codes. */
    val name: String,
    /** `item.name`. */
    val itemName: String,
    /** `item.lore`. */
    val itemLore: List<String>,
    /** `lore`: the lore added to items inscribed with the scroll. */
    val lore: List<String>,
    /** `placeholders`, by identifier, for `%ecoscrolls_scroll_<id>:<identifier>%`. */
    val placeholders: Map<String, String>
)
