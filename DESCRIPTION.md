# God Wand: Progression

Requires **God Wand 1.10.0** or newer. The Enuma Elish card needs **God Wand 1.11.0**, the Radiant Ki card **God Wand 1.12.0**. Forge 1.20.1, NeoForge 1.21.1 / 1.21.11 / 26.1.2 / 26.3, and Fabric 1.20.1 / 1.21.1 / 1.21.11 / 26.1.2 / 26.3 (Fabric needs Fabric API).

The God Wand no longer comes with every skill. You start with two and earn the rest as **Skill Cards**: loot them from structures and take them from bosses. Use a card to learn its skill for good. You keep it through death, on any wand.

- **Common to find:** Rare cards in Overworld structures.
- **Harder:** Epic cards in the Nether, the End and big structures.
- **Legendary:** cards dropped by bosses once you own a God Wand, the rare Enuma Elish card in End City chests, and the rare Radiant Ki card in Ancient City chests.
- Works with structures from other mods and with Lootr. Modpacks can make any modded boss drop any card.
- Without this addon, the God Wand has every skill unlocked, as before.

**How to use a card:** hold it and right-click. The skill unlocks right away on every God Wand you hold. A card you already know stays in your hand, so you can give it to a friend. Picking a locked skill in the Skill Wheel tells you it is not unlocked yet.

**Cards as one-time scrolls (optional):** a server can turn on `scrollCasts`. You can then cast a skill you have not learned while you carry its card, and each use spends one card. It is off by default.

**Servers:** install the addon on the server and on every client, next to God Wand. Each player learns skills separately.

## Where every skill card comes from (spoilers)

**Starting skills** (unlocked when you first hold the wand)
- Spatial Path
- Stone Cannon

**Rare** (blue cards)

| Skill | Where | Chance per chest |
| --- | --- | --- |
| Singularity | Dungeon | 8% |
| Singularity | Desert Pyramid | 6% |
| Singularity | Jungle Temple | 10% |
| Earth Drill | Mineshaft | 3% |
| Earth Drill | Trial Chambers reward chests (1.21.1) | 4% |

**Epic** (purple cards)

| Skill | Where | Chance per chest |
| --- | --- | --- |
| Fuga | Nether Fortress | 8% |
| Fuga | Bastion (other chests) | 4% |
| Supernova | Bastion Treasure | 20% |
| Supernova | Ruined Portal | 2% |
| Silent Gate | End City | 8% |
| Block Dominion | Stronghold Library | 10% |
| Block Dominion | Ancient City | 2% |
| Sword Rain | Woodland Mansion | 10% |
| Sword Rain | Pillager Outpost | 5% |

**Any other chest**, including chests from other mods' structures:
- 1% chance of a random Rare card.
- 0.3% chance of a random Epic card.

**Legendary** (gold cards). A boss only drops a card if the player who kills it already has a God Wand (the *God Wand* advancement). The first Dragon and Wither you kill for the wand recipe drop nothing.

| Skill | Boss | Chance per kill |
| --- | --- | --- |
| Purple | Ender Dragon (respawned) | 60% |
| Atomic or Crimson Shrine | Wither | 60%, one of the two at random |
| Ice Domain | Warden | 25% |
| Ice Domain | Elder Guardian | 20% |

| Skill | Where | Chance per chest |
| --- | --- | --- |
| Enuma Elish | End City | 5% (God Wand 1.11.0+) |
| Radiant Ki | Ancient City | 3% (God Wand 1.12.0+) |

Duplicate cards are normal. Trade them with friends.

## For modpack makers

Every drop can be changed: which chests and mobs give cards, which cards, and how often.

**Chest rules.** One JSON file per rule. The built-in files are in the jar under `data/godwand_progression/loot_modifiers/`:
`any_chest_rare`, `any_chest_epic`, `singularity_dungeon`, `singularity_desert_pyramid`, `singularity_jungle_temple`, `earth_drill_mineshaft`, `earth_drill_trial_chambers`, `fuga_fortress`, `fuga_bastion`, `supernova_bastion_treasure`, `supernova_ruined_portal`, `silent_gate_end_city`, `enuma_elish_end_city`, `ki_ancient_city`, `block_dominion_stronghold`, `block_dominion_ancient_city`, `sword_rain_mansion`, `sword_rain_outpost`.

```json
{ "type": "godwand_progression:add_card", "conditions": [],
  "tables": ["*:chests/*"], "exclude": ["*:chests/village/*"], "chance": 0.01, "cards": ["singularity", "earth_drill"] }
```

- `tables` and `exclude` take loot table ids, with `*` as a wildcard, so modded structures work too (`mymod:chests/tower_*`).
- `chance` is per chest, from 0 to 1. When it hits, one card from `cards` is picked at random. Any card works, from any tier.
- **Change or turn off a rule:** add a file with the same name. Set `"chance": 0` to turn it off.
- **Add a rule:** add a file with a new name.
- **Where the files go:**
  - Forge and NeoForge: in a datapack, at `data/godwand_progression/loot_modifiers/<name>.json`. On Forge 1.20.1 and NeoForge 1.21.1, list a new rule in `data/forge/loot_modifiers/global_loot_modifiers.json` (Forge) or `data/neoforge/loot_modifiers/global_loot_modifiers.json` (NeoForge), with `"replace": false`. NeoForge 1.21.11 and 26.x load every file in the folder.
  - Fabric: in `config/godwand_progression/loot_modifiers/<name>.json`, read when the game starts. Fabric cannot change chest loot from a datapack.

**Mob and boss drops.** A datapack file at `data/<namespace>/godwand_boss_drops/<name>.json`. This works on every loader, Fabric included.

```json
{ "entities": ["minecraft:wither", "#mypack:bosses", "minecraft:zombie"], "chance": 0.6,
  "cards": ["atomic", "crimson_shrine"], "requires_advancement": "godwand:root" }
```

- `entities` takes entity ids or `#tags`. Any mob works, not only bosses.
- `cards` can be any card, of any tier. One of them is picked at random.
- `chance` is per kill. The card goes straight to the player who got the kill.
- `requires_advancement`: the killer must have this advancement. The default is `godwand:root` (owns a God Wand). Use `""` to let anyone get the card.
- Several files can name the same mob. Each one rolls on its own.
- To change or turn off a built-in drop, add a file with the same path: `data/godwand_progression/godwand_boss_drops/wither.json`, `ender_dragon.json`, `warden.json` or `elder_guardian.json`. Set `"chance": 0` to turn it off.

**Starting skills:** `startingSkills` in `config/godwand_progression-server.toml` (NeoForge), `world/serverconfig/godwand_progression-server.toml` (Forge) or `config/godwand_progression.properties` (Fabric). Default: `spatial_path`, `stone_cannon`.

**One-time scrolls:** `scrollCasts` in the same file. Default: `false`. With `true`, a card also works as a scroll for a player who has not learned the skill: one card per use. Block Dominion stays open until about 10 seconds after your last action, and a domain lasts its full time. Creative players do not spend cards.

**Admin commands** (op level 2): `/godwand_progress unlock|lock <players> <skill>`, `/godwand_progress reset <players>`, `/godwand_progress list <players>`.

**Skill ids:** `spatial_path`, `stone_cannon`, `singularity`, `earth_drill`, `supernova`, `fuga`, `silent_gate`, `block_dominion`, `sword_rain`, `atomic`, `purple`, `ice_domain`, `crimson_shrine`, `enuma_elish`, `ki`.
