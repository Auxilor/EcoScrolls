package wiki.ecohub.ecoscrolls.inscription.service

import wiki.ecohub.rules.condition.ConditionBlock

/** The outcome of one inscription, with the conditions that stopped it. */
class InscriptionAttempt(
    val inscribed: Boolean,
    val notMetConditions: List<ConditionBlock<*>> = emptyList()
) {
    /** If a failed condition ran its own not-met effects, so no generic message is needed. */
    val hasConditionFeedback: Boolean
        get() = notMetConditions.any { !it.notMetEffects.isNullOrEmpty() }
}
