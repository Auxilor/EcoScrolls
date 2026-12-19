package wiki.ecohub.ecoscrolls.api.scroll

/** A scroll type from `types.yml`: an item takes at most [limit] scrolls of one type. */
interface ScrollType {
    /** The id, from `types.yml`. */
    val id: String

    /** The `display-name`, formatted. */
    val displayName: String

    /** The `limit`: the most scrolls of this type one item can hold. */
    val limit: Int
}
