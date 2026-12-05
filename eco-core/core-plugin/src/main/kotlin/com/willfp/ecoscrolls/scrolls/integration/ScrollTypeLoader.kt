package com.willfp.ecoscrolls.scrolls.integration

import com.willfp.ecoscrolls.core.error.LoadReport
import com.willfp.ecoscrolls.scrolls.service.ScrollType
import com.willfp.ecoscrolls.scrolls.service.ScrollTypeService

/** Reads `types.yml` into the [ScrollTypeService]. */
class ScrollTypeLoader(
    private val typesYml: TypesYml,
    private val types: ScrollTypeService,
    private val report: LoadReport
) {
    fun reload() {
        val loaded = typesYml.getSubsections("types").map { section ->
            ScrollType(
                id = section.getString("id"),
                displayName = section.getFormattedString("display-name"),
                limit = section.getInt("limit")
            )
        }

        types.reload(loaded)
        report.recordLoaded("scroll types", loaded.size)
    }
}
