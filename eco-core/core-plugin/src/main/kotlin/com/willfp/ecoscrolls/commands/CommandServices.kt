package com.willfp.ecoscrolls.commands

import com.willfp.ecoscrolls.inscription.service.InscriptionRules
import com.willfp.ecoscrolls.inscription.service.InscriptionService
import com.willfp.ecoscrolls.inscription.ui.InscriptionTable
import com.willfp.ecoscrolls.scrolls.service.InscribedScrollStore
import com.willfp.ecoscrolls.scrolls.service.ScrollService

/** What the commands call. */
class CommandServices(
    val scrolls: ScrollService,
    val inscribed: InscribedScrollStore,
    val rules: InscriptionRules,
    val inscription: InscriptionService,
    val table: InscriptionTable
)
