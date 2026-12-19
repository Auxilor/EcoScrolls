package wiki.ecohub.ecoscrolls.scrolls.model

import wiki.ecohub.ecoscrolls.api.inscription.InscriptionDenialReason

/** What is known about one item and one scroll when checking an inscription. */
class InscriptionCheck(
    val matchesTarget: Boolean,
    val atMaxLevel: Boolean,
    val exceedsLimit: Boolean,
    val conflicts: Boolean,
    val requirementsMet: Boolean,
    val typeFull: Boolean
)

/** The first reason [check] fails, in the order players have always seen them, or null when it passes. */
fun denialReason(check: InscriptionCheck): InscriptionDenialReason? = when {
    !check.matchesTarget -> InscriptionDenialReason.OTHER
    !check.atMaxLevel && check.exceedsLimit -> InscriptionDenialReason.GLOBAL_LIMIT
    check.conflicts || !check.requirementsMet -> InscriptionDenialReason.OTHER
    check.typeFull -> InscriptionDenialReason.TYPE_LIMIT
    check.atMaxLevel -> InscriptionDenialReason.MAX_LEVEL
    else -> null
}
