package wiki.ecohub.ecoscrolls.effectssystem

import wiki.ecohub.ecoscrolls.effectssystem.conditions.ConditionHasScroll
import wiki.ecohub.ecoscrolls.effectssystem.conditions.ConditionHasScrollLimit
import wiki.ecohub.ecoscrolls.effectssystem.effects.EffectAddScrollLimit
import wiki.ecohub.ecoscrolls.effectssystem.effects.EffectApplyRandomScroll
import wiki.ecohub.ecoscrolls.effectssystem.effects.EffectInscribeItem
import wiki.ecohub.ecoscrolls.effectssystem.effects.EffectUninscribeItem
import wiki.ecohub.ecoscrolls.effectssystem.filters.FilterScroll
import wiki.ecohub.ecoscrolls.effectssystem.triggers.TriggerInscribe
import wiki.ecohub.ecoscrolls.effectssystem.triggers.TriggerTryInscribe
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.inscription.service.ScrollLimitService
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollTypeService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every effects system node EcoScrolls adds. */
class EffectsSystemRegistrations(
    private val scrolls: ScrollService,
    private val types: ScrollTypeService,
    private val inscribed: InscribedScrollStore,
    private val limits: ScrollLimitService,
    private val rules: InscriptionRules,
    private val inscription: InscriptionService
) {
    fun register() {
        Conditions.register(ConditionHasScroll)
        Conditions.register(ConditionHasScrollLimit(limits))
        Effects.register(EffectAddScrollLimit(limits))
        Effects.register(EffectInscribeItem(scrolls, inscription))
        Effects.register(EffectUninscribeItem(scrolls, inscribed))
        Effects.register(EffectApplyRandomScroll(scrolls, types, rules, inscription))
        Filters.register(FilterScroll)
        Triggers.register(TriggerInscribe)
        Triggers.register(TriggerTryInscribe)
    }
}
