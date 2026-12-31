package wiki.ecohub.ecoscrolls.scrolls.integration

import wiki.ecohub.ecoscrolls.core.error.LoadReport
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollType
import wiki.ecohub.ecoscrolls.scrolls.service.ScrollTypeService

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
