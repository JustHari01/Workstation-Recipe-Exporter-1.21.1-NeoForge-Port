# Workstation Recipe Exporter (UNOFFICIAL) — NeoForge 1.21.1

Unofficial NeoForge 1.21.1 port of [Workstation Recipe Exporter](https://www.curseforge.com/minecraft/mc-mods/workstation-recipe-exporter) by Xiaoyu_2009.

## Features

- Open an editor for the crafting table, furnace, blast furnace, smoker, smithing table, or stonecutter with `/re [workstation]` or `/recipeexporter [workstation]`.
- Export shaped and shapeless crafting recipes as vanilla JSON or KubeJS scripts.
- Export recipe item data components when component matching is enabled.
- Set cooking time and experience for furnace, blast furnace, and smoker recipes.
- Left-click an export button to save a file. Ctrl-click to copy the generated text to the clipboard.

Supported workstation names: `crafting`, `furnace`, `blast_furnace`, `smoker`, `smithing`, and `stonecutter`.

JSON files are saved under `<game directory>/exported_recipes/`. KubeJS scripts are written to `<game directory>/kubejs/server_scripts/exported_recipes.js`. KubeJS is required to load those scripts, but not to use JSON export.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Java 21

## Credits and source

- Original project: [Workstation Recipe Exporter on CurseForge](https://www.curseforge.com/minecraft/mc-mods/workstation-recipe-exporter)
- Original source: [Xiaoyu-2009/visual_recipe_editor](https://github.com/Xiaoyu-2009/visual_recipe_editor), branch `1.20.1-Forge`
- Port source: [JustHari01/Workstation-Recipe-Exporter-1.21.1-NeoForge-Port](https://github.com/JustHari01/Workstation-Recipe-Exporter-1.21.1-NeoForge-Port)

This port is distributed under GPL-3.0-or-later. See [`LICENSE`](LICENSE).

AI assistance was used in adapting this unofficial port to NeoForge 1.21.1 and creating its project icon.
