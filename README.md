# God Wand: Progression

An optional addon for God Wand 1.10.0+ (Forge 1.20.1, NeoForge 1.21.1). With it installed, players start with a few skills and learn the rest from Skill Cards found in chests and dropped by bosses. God Wand itself does not depend on this addon.

## How it works

- `SkillGateBridge` registers a `SkillGate` through God Wand API 4 (by reflection, so it builds against older jars). The gate allows a skill if it is in the `startingSkills` server config or the player has learned it.
- Learned skills are stored in the player's persistent data under `godwand_progression`, and copied on respawn.
- Chest cards come from the `godwand_progression:add_card` global loot modifier:
  ```json
  { "type": "godwand_progression:add_card", "conditions": [],
    "tables": ["*:chests/*"], "exclude": ["*:chests/village/*"], "chance": 0.01, "cards": ["singularity"] }
  ```
  `tables` and `exclude` take loot table ids with `*` wildcards. Fabric has no global loot modifiers: `FabricShared` reads the same files from the jar at startup and adds a pool to each matching table. A file of the same name in `config/godwand_progression/loot_modifiers/` replaces a rule, and a new name adds one (Fabric loot tables are built before datapack reload listeners, so datapacks cannot do this there).
- Boss cards come from `data/<namespace>/godwand_boss_drops/*.json`:
  ```json
  { "entities": ["minecraft:wither", "#mypack:bosses"], "chance": 0.6, "cards": ["atomic"], "requires_advancement": "godwand:root" }
  ```
  The card goes straight to the player who got the kill. `requires_advancement` defaults to `godwand:root`; `""` means no requirement. Any mob works, not only bosses.
- Skill ids: `spatial_path`, `stone_cannon`, `singularity`, `earth_drill`, `supernova`, `fuga`, `silent_gate`, `block_dominion`, `sword_rain`, `atomic`, `purple`, `ice_domain`, `crimson_shrine`.

## Build

```powershell
.\gradlew.bat test build --no-daemon --max-workers=1 --console=plain
```

It compiles against God Wand jars from `libs/` or `-PgodWandDir=<folder>` (default `D:/fileluu/Tools/GodWand/releases/<godWandVersion>`).
Item textures are made by `tools/make_icons.py` from God Wand's `skill_wheel.png`. Minecraft 1.21.4+ also needs `assets/godwand_progression/items/card_<id>.json` for each card.
