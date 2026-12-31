package wiki.ecohub.ecoscrolls.scrolls.integration

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

class TypesYml(plugin: EcoPlugin) : BaseConfig("types", plugin, true, ConfigType.YAML)
