![Paper](https://img.shields.io/badge/Paper-1.21+-blue?style=flat-square) ![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square) ![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

# WarpSystem

Warp and teleport system for Paper 1.21+ with GUI menu, categories, cooldowns and multi-language support.

## Features

- Create and manage warps with custom icons
- GUI menu to browse and teleport to warps
- Teleport delay with cancel-on-move
- Cooldown between teleports
- Particle effects and sounds on teleport
- Per-warp permissions (optional)
- Multi-language support (EN/RU)
- Tab completion for all commands

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/warp <name>` | Teleport to a warp | `warpsystem.use` |
| `/warps` | Open warps GUI | `warpsystem.use` |
| `/setwarp <name> [icon]` | Create a new warp | `warpsystem.admin` |
| `/delwarp <name>` | Delete a warp | `warpsystem.admin` |
| `/warp reload` | Reload configuration | `warpsystem.admin` |

## Configuration

```yaml
gui-title: "&8Warps"
gui-rows: 6
cooldown-seconds: 3
teleport-delay: 3
cancel-on-move: true
particles-on-teleport: true
particle-type: PORTAL
sound: ENTITY_ENDERMAN_TELEPORT
language: en
per-warp-permission: false
```

## Installation

1. Download the latest release
2. Place in `plugins/` folder
3. Start or restart server
4. Use `/setwarp <name>` to create warps
5. Players use `/warps` to open GUI

## Requirements

- Paper 1.21+
- Java 21
