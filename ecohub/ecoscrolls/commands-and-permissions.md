---
title: "Commands and Permissions"
sidebar_position: 4
---

Every EcoScrolls command and the permission node that gates it. Everyone has `/inscribe` by default. Op players have the rest; grant the individual nodes to give non-op players access.

| Command | Description | Permission |
| --- | --- | --- |
| `/ecoscrolls reload` | Reloads the plugin | `ecoscrolls.command.reload` |
| `/inscribe` | Opens the Inscription Table GUI | `ecoscrolls.command.inscribe` |
| `/ecoscrolls open <player>` | Opens the Inscription Table GUI for another player | `ecoscrolls.command.open` |
| `/ecoscrolls inscribe <scroll> [level]` | Inscribes your held item. From the console: `/ecoscrolls inscribe <player> <scroll> [level]` | `ecoscrolls.command.inscribedirect` |
| `/ecoscrolls give <player> <scroll> [quantity]` | Gives the player a scroll | `ecoscrolls.command.give` |

`/ecoscrolls` can also be run as `/scrolls`. Its base permission is `ecoscrolls.command.ecoscrolls`. `ecoscrolls.command.*` grants every command, and `ecoscrolls.*` every permission. The old misspelt node `ecoscrolls.command.incscribedirect` still grants `ecoscrolls.command.inscribedirect`.

<hr/>

## Where to go next

- **Make a scroll:** build a scroll to give or inscribe in [How to Make a Scroll](how-to-make-a-scroll).