package wiki.ecohub.ecoscrolls.inscription.integration

import wiki.ecohub.ecoscrolls.inscription.model.UNLIMITED
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.effect.Effects

/** The config.yml and lang.yml values the inscription slice reads. */
class InscriptionSettings(private val plugin: EcoPlugin) {
    /** `inscription.apply-effects`, run after every inscription. */
    @Volatile
    var applyEffects: Chain? = null
        private set

    /** `inscription.deny-effects`, run after every failed inscription. */
    @Volatile
    var denyEffects: Chain? = null
        private set

    /** `inscription.scroll-limit`, [UNLIMITED] when 0 or less. */
    @Volatile
    var globalScrollLimit: Int = UNLIMITED
        private set

    /** `sounds.inscribe`. */
    val inscribeSound: AbstractPlayableSound<*>?
        get() = PlayableSound.create(plugin.configYml.getSubsection("sounds.inscribe"))

    /** `sounds.inscribe-fail`. */
    val failSound: AbstractPlayableSound<*>?
        get() = PlayableSound.create(plugin.configYml.getSubsection("sounds.inscribe-fail"))

    /** `inscription.drag-and-drop-stack`: one drag applies a whole stack of single-use scrolls. */
    val dragAndDropStack: Boolean
        get() = plugin.configYml.getBool("inscription.drag-and-drop-stack")

    fun reload() {
        globalScrollLimit = plugin.configYml.getInt("inscription.scroll-limit").takeIf { it > 0 } ?: UNLIMITED

        val context = ViolationContext(plugin, "Inscriptions")

        applyEffects = Effects.compileChain(
            plugin.configYml.getSubsections("inscription.apply-effects"),
            context.with("Apply Effects")
        )

        denyEffects = Effects.compileChain(
            plugin.configYml.getSubsections("inscription.deny-effects"),
            context.with("Deny Effects")
        )
    }

    /** The lang.yml message at [key], with the prefix. */
    fun message(key: String): String = plugin.langYml.getMessage(key)
}
