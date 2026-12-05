package com.willfp.ecoscrolls.core.api

import com.willfp.ecoscrolls.api.EcoScrollsApi
import com.willfp.ecoscrolls.api.scroll.ScrollsManager

/** The API, as registered with the services manager. */
class EcoScrollsServices(
    override val scrolls: ScrollsManager
) : EcoScrollsApi
