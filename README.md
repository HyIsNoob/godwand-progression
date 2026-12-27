# God Wand: Progression

An optional addon for God Wand 1.10.0+ (Enuma Elish needs 1.11.0, Radiant Ki needs 1.12.0). Forge 1.20.1, NeoForge 1.21.1 / 1.21.11 / 26.1.2 / 26.3 and Fabric 1.20.1 / 1.21.1 / 1.21.11 / 26.1.2 / 26.3. With it installed, players start with a few skills and learn the rest from Skill Cards found in chests and dropped by bosses. God Wand itself does not depend on this addon.

## How it works

- `SkillGateBridge` registers a `SkillGate` through God Wand API 4 (by reflection, so it builds against older jars). The gate allows a skill if it is in the `startingSkills` server config or the player has learned it.
- `scrollCasts` server config (default `false`; on Fabric in `config/godwand_progression.properties`): the gate also allows a skill the player has not learned while a card for it is in their inventory. `Scrolls` spends one card on the first cast reported by God Wand's `SkillCastListener`; `ScrollUse` keeps that use open so the sub-casts of one use (Block Dominion, the Purple combo, domain moves) and the Ea shot are not cut off or charged again.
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
- Skill ids: `spatial_path`, `stone_cannon`, `singularity`, `earth_drill`, `supernova`, `fuga`, `silent_gate`, `block_dominion`, `sword_rain`, `atomic`, `purple`, `ice_domain`, `crimson_shrine`, `enuma_elish`, `ki`.

## Build

```powershell
.\gradlew.bat test build --no-daemon --max-workers=1 --console=plain
```

It compiles against God Wand jars from `libs/` or `-PgodWandDir=<folder>` (default `D:/fileluu/Tools/GodWand/releases/<godWandVersion>`).
Item textures are made by `tools/make_icons.py` from God Wand's `skill_wheel.png` (Ea's card: the same `item()` frame on row 0 of God Wand's `ea_wheel.png`). Minecraft 1.21.4+ also needs `assets/godwand_progression/items/card_<id>.json` for each card.
