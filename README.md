# AE2: Souls

**AE2: Souls** is a NeoForge **1.21.1** addon bridging **Applied Energistics 2** and **Industrial Foregoing: Souls**.

## Features

- **Native AE2 Soul Key (`ae2souls:soul`) & Key Type (`ae2souls:souls`)**
  - Custom soul icon rendering in ME terminals, storage monitors, patterns, and filter slots.
  - Configurable bytes-to-souls density (`soulsPerByte`, default `8`) and bus transfer rate (`soulsPerOperation`, default `4`).
- **ME Soul Storage Cells (`1k`, `4k`, `16k`, `64k`, `256k`) & Cell Housing**
  - Industrial Foregoing-tiered crafting progression:
    - **ME Soul Cell Housing**: Crafted in the **Dissolution Chamber** (`Simple Machine Frame`, `Pink Slime Ingots`, `Soul Pipes`, `Quartz Glass`, `Plastic`, `500 mB Pink Slime`).
    - **1k / 4k / 16k Cells**: Shaped crafting scaling from `Iron Gear` + `Soul Pipe` + `Echo Shard` (`1k`) through `Gold Gear` + `Pink Slime Ingot` (`4k`) to `Simple Machine Frame` + `Diamond Gear` + `Soul Surge` (`16k`).
    - **64k / 256k Cells**: Crafted in the **Dissolution Chamber** using `Advanced Machine Frame` + `Sculk Catalyst` + `1000 mB Pink Slime` (`64k`) and `Supreme Machine Frame` + `Soul Surges` + `500 mB Ether Gas` (`256k`).
  - Supports **Inverter Card**, **Void Card**, **ME Drive** cell indicators, cell disassembly (`Housing + AE2 Component`), and **Creative ME Storage Cell** configuration.
- **Full AE2 Network Transfer & Storage Integration**
  - **ME Import Bus**: Drains souls from `Soul Laser Base` (`UP` face), `SoulCapabilities.BLOCK` handlers, or Titanium `SoulNetwork` blocks.
  - **ME Export Bus**: Inserts souls into `Soul Pipe` networks and `Soul Surge` blocks while respecting network capacity and rejecting `Soul Surge` nozzle faces (`FACING_ALL.getOpposite()`).
  - **ME Storage Bus**: Exposes external `ISoulHandler` blocks and `SoulNetwork` networks directly to AE2 storage (respecting extract-only filters and capacity limits).
  - **ME Interface & ME Pattern Provider**: Exposes `SoulCapabilities.BLOCK` (`ISoulHandler`) adapters via `AECapabilities.GENERIC_INTERNAL_INV` so `Soul Pipe`s and compatible machines can extract or insert souls directly.
  - **Terminal & Filter Slots**: Right-click non-empty Soul Storage Cells onto filter slots or interact in ME Terminals without creating or duplicating souls.
- **Localization**: Includes `en_us` and `ru_ru` translations.

## Screenshots

| World Showcase | Creative Tab |
| --- | --- |
| ![World Showcase](docs/screenshots/01_world_showcase.png) | ![Creative Tab](docs/screenshots/02_creative_tab.png) |

| ME Drive | ME Terminal |
| --- | --- |
| ![ME Drive](docs/screenshots/03_me_drive.png) | ![ME Terminal](docs/screenshots/04_me_terminal.png) |

| 16k ME Soul Storage Cell Recipe | 256k Cell (Dissolution Chamber) |
| --- | --- |
| ![16k ME Soul Storage Cell Recipe](docs/screenshots/05_recipe_cell_16k.png) | ![256k Cell Dissolution Chamber](docs/screenshots/06_recipe_cell_256k_dissolution.png) |

## Installation

Download the latest **`ae2souls-*.jar`** from [GitHub Releases](https://github.com/nightmare-huy/AE2-souls/releases) and place it into your Minecraft `mods/` directory.

### Requirements

- **Minecraft**: `1.21.1`
- **NeoForge**: `21.1.65+` (tested on `21.1.172`)
- **Applied Energistics 2**: `19.2.0+` (`< 20.0.0`)
- **Industrial Foregoing** (with **Titanium**)
- **Industrial Foregoing: Souls**: `1.10+`

## Building & Testing

Requires **Java 21** and Minecraft **1.21.1** / NeoForge **21.1.172**:

```bash
# Generate recipes, item models, tags, and language files
./gradlew runData

# Run JUnit 5 unit tests
./gradlew test

# Run NeoForge in-world GameTests
./gradlew runGametest

# Build the mod JAR
./gradlew build
```
