package com.willfp.ecoscrolls.api.inscription

/** Why an item cannot take a scroll; [messageKey] is the lang.yml key shown, null for none. */
enum class InscriptionDenialReason(val messageKey: String?) {
    /** The item already has as many scrolls of this scroll's type as the type allows. */
    TYPE_LIMIT("denied-type-limit"),

    /** The scroll is at its max level on the item. */
    MAX_LEVEL("denied-max-level"),

    /** One more level would go over the item's scroll limit. */
    GLOBAL_LIMIT("denied-global-limit"),

    /** The item is not a target, a scroll conflicts, a requirement is missing, or the scroll is not loaded. */
    OTHER(null)
}
