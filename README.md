# Create Deco Legacy (Unofficial 1.12.2 port) — PREVIEW

**Create Deco** — industrial building blocks for Create — ported to **Minecraft 1.12.2** as an add-on for
**[Create Legacy+](https://github.com/crunkazcanbe/Create-Legacy-Plus)**. Original Create Deco textures and models.

> **PREVIEW / beta.** Play-tested in survival, but expect bugs. Please
> **[report them here](../../issues/new?template=bug_report.md)** — not to the Create Deco authors.

![Deco Works hall](docs/images/01_front.png)

## Features
In every Create metal (andesite, brass, copper, iron, zinc, industrial iron, gold where it exists):
- **Catwalks**, catwalk stairs and **railings** (connected grate textures)
- **Metal bars**, **mesh fences**, **hulls**, **supports**, **wedges**, **sheet metal** (connected textures)
- **Windows and panes** (connected), **metal doors** + **locked doors**, trapdoors, ladders
- **Cage lamps** (redstone, with inverted variants)
- **Placards** in every dye colour and **decals** (hazard signs, arrows, symbols)
- **Coins** and coin stacks
- **Shipping containers** in 16 colours — they work as storage (vault-style: containers in a row or box share one
  inventory)
- **Coloured bricks**: 8 colours × 7 styles, each with stairs, slabs and walls
- Stonecutting is done with Create's **Mechanical Saw**; JEI shows the saw / press recipes

## Screenshots
| | |
|---|---|
| ![Mezzanine](docs/images/04_hall_mezzanine.png) | ![Catwalks and railings](docs/images/05_catwalk_railings.png) |
| ![Cage lamps](docs/images/06_cage_lamps.png) | ![Every metal](docs/images/11_every_metal.png) |
| ![Brick colours](docs/images/12_bricks.png) | ![Placards and decals](docs/images/13_placards_decals.png) |
| ![Shipping containers](docs/images/14_container_colours.png) | |

## Requirements
- Minecraft **1.12.2** with **Forge 14.23.5.2860+** or **[Cleanroom](https://github.com/CleanroomMC/Cleanroom)**
- **[Create Legacy+](https://github.com/crunkazcanbe/Create-Legacy-Plus/releases)** 26w50a or newer (and its
  requirements: MelonLib, CTM, MixinBooter)
- Optional: JEI / HEI

## Known issues
- About **414 new block ids** — big packs should use RoughlyEnoughIDs / JustEnoughIDs.
- No netherite variants (1.12 has no netherite).
- Not yet tested on a dedicated multiplayer server.

## Please report bugs!
**[Open an issue](../../issues/new?template=bug_report.md)** with `logs/latest.log`, any crash report and your mod list.

## Building
Build [Create Legacy+](https://github.com/crunkazcanbe/Create-Legacy-Plus) (`./gradlew compileJava`), pack its
`build/classes/java/main` into `libs/create-legacy-plus-dev.jar` (`tools/make-dev-jar.sh`), then `./gradlew build`.

## Credits & license
- **[Create Deco](https://github.com/talrey/CreateDeco)** by **talrey** and contributors — CC0 1.0 (repository) /
  MIT (Modrinth). Its textures, models and lang are used (converted to 1.12); the code is a 1.12.2 re-implementation.
- Builds on **[Create](https://github.com/Creators-of-Create/Create)** by simibubi & the Creators of Create (MIT).
- This port is **MIT** (`LICENSE`, `NOTICE.md`). The Create Deco authors are not affiliated with it.
- Made with AI (Claude Opus 5.5), directed by Josie. Built with Claude Code and Blockbench.
