<div align="center">

# EcoScrolls

**Scrolls that add new effects to items.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoScrolls?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecoscrolls)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoScrolls/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoScrolls/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/22538?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoScrolls/22538)
[![Players](https://img.shields.io/bstats/players/22538?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoScrolls/22538)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecoscrolls) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Any effect.** Each scroll is one YAML file built on the eco effects system.
- **Two ways to apply.** Drag and drop, or the Inscription Table GUI.
- **Relationships.** Scrolls can require or conflict with each other.
- **Types and limits.** Group scrolls and limit how many of each fit on an item.

## Buy

| | |
| --- | --- |
| **EcoScrolls** | [EcoHub](https://ecohub.wiki/resources/ecoscrolls), [SpigotMC](https://www.spigotmc.org/resources/118132/), [BuiltByBit](https://builtbybit.com/resources/48100/), [VoxelShop](https://polymart.org/resource/6131) or [McModels](https://mcmodels.net/products/16919/ecoscrolls/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoScrolls and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecoscrolls) covers everything. Good places to start:

- [How to Make a Scroll](ecohub/ecoscrolls/how-to-make-a-scroll.md)
- [Scroll Types](ecohub/ecoscrolls/scroll-types.md)
- [Scroll Limits](ecohub/ecoscrolls/scroll-limits.md)
- [Commands and Permissions](ecohub/ecoscrolls/commands-and-permissions.md)
- [Plugin Config](ecohub/ecoscrolls/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoScrolls
cd EcoScrolls
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoScrolls:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoScrolls is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
