package wiki.ecohub.ecoscrolls.commands

import wiki.ecohub.ecoscrolls.inscription.service.InscriptionRules
import wiki.ecohub.ecoscrolls.inscription.service.InscriptionService
import wiki.ecohub.ecoscrolls.inscription.ui.InscriptionTable
import wiki.ecohub.ecoscrolls.scrolls.service.InscribedScrollStore
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollService

/** What the commands call. */
class CommandServices(
    val scrolls: ScrollService,
    val inscribed: InscribedScrollStore,
    val rules: InscriptionRules,
    val inscription: InscriptionService,
    val table: InscriptionTable
)
