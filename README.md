# Thaumic Energistics (Forge 1.20.1)

A bridge between **Arcane Research** and **Applied Energistics 2**: essentia storage, transport and terminals in an ME network.

## Features

- Essentia storage cells: 1k / 4k / 16k / 64k.
- Essentia import, export and storage buses with aspect filters and upgrades.
- Essentia terminal (ME grid, search, sorting) and arcane terminal (crafting, crystal slots, vis HUD).
- Infusion provider block: feeds essentia from ME into an infusion altar.
- Recipes, research entries and JEI integration.

## Requirements

- Minecraft **1.20.1**, Forge **47.4.x**
- [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) 15.x
- Arcane Research 6.2.0
- Curios 5.14.1+1.20.1 (required by Arcane Research)
- GuideME (required by AE2)
- JEI 15.x (optional)

## Building

```powershell
./gradlew build
```

The finished jar is in `build/libs/`.

## Development

1. Copy the dependency mods into `run/mods/`
2. Start the client:

```powershell
./gradlew runClient
```
