package wiki.ecohub.ecoscrolls.api.inscription

/** Why an item cannot take a scroll. */
enum class InscriptionDenialReason(
    /** The `lang.yml` key of the message shown, or null for none. */
    val messageKey: String?
) {
    /** The item already has as many scrolls of this scroll's type as the type allows. */
    TYPE_LIMIT("denied-type-limit"),

    /** The scroll is at its max level on the item. */
    MAX_LEVEL("denied-max-level"),

    /** One more level would go over the item's scroll limit. */
    GLOBAL_LIMIT("denied-global-limit"),

    /** The item is not a target, a scroll conflicts, a requirement is missing, or the scroll is not loaded. */
    OTHER(null)
}
