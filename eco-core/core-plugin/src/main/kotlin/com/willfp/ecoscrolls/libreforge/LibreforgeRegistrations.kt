package com.willfp.ecoscrolls.libreforge

import com.willfp.ecoscrolls.inscription.service.InscriptionRules
import com.willfp.ecoscrolls.inscription.service.InscriptionService
import com.willfp.ecoscrolls.inscription.service.ScrollLimitService
import com.willfp.ecoscrolls.libreforge.conditions.ConditionHasScroll
import com.willfp.ecoscrolls.libreforge.conditions.ConditionHasScrollLimit
import com.willfp.ecoscrolls.libreforge.effects.EffectAddScrollLimit
import com.willfp.ecoscrolls.libreforge.effects.EffectApplyRandomScroll
import com.willfp.ecoscrolls.libreforge.effects.EffectInscribeItem
import com.willfp.ecoscrolls.libreforge.effects.EffectUninscribeItem
import com.willfp.ecoscrolls.libreforge.filters.FilterScroll
import com.willfp.ecoscrolls.libreforge.triggers.TriggerInscribe
import com.willfp.ecoscrolls.libreforge.triggers.TriggerTryInscribe
import com.willfp.ecoscrolls.scrolls.service.InscribedScrollStore
import com.willfp.ecoscrolls.scrolls.service.ScrollService
import com.willfp.ecoscrolls.scrolls.service.ScrollTypeService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoScrolls adds. */
class LibreforgeRegistrations(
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
