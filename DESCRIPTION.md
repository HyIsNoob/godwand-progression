# God Wand: Progression

Requires **God Wand 1.10.0** or newer. Forge 1.20.1 and NeoForge 1.21.1.

The God Wand no longer comes with every skill. You start with two and earn the rest as **Skill Cards**: loot them from structures and take them from bosses. Use a card to learn its skill for good. You keep it through death, on any wand.

- **Common to find:** Rare cards in Overworld structures.
- **Harder:** Epic cards in the Nether, the End and big structures.
- **Legendary:** cards dropped by bosses, once you already own a God Wand.
- Works with structures from other mods and with Lootr. Modpacks can make any modded boss drop any card.
- Without this addon, the God Wand has every skill unlocked, as before.

<details>
<summary><b>Spoiler: where every skill card comes from</b></summary>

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
| Supernova | Bastion Treasure | 35% |
| Supernova | Ruined Portal | 2% |
| Silent Gate | End City | 8% |
| Block Dominion | Stronghold Library | 20% |
| Block Dominion | Ancient City | 2% |
| Sword Rain | Woodland Mansion | 10% |
| Sword Rain | Pillager Outpost | 12% |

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

Duplicate cards are normal. Trade them with friends.

</details>

<details>
<summary><b>For modpack makers</b></summary>

- **Chest loot:** Global Loot Modifiers in `data/godwand_progression/loot_modifiers/` (type `godwand_progression:add_card`). It works with any loot table id, so it covers modded structures and Lootr.
- **Boss drops:** `data/<namespace>/godwand_boss_drops/*.json`. Each file maps an entity id or entity tag to cards and chances. Example: make a modded boss drop Purple.
- **Starting skills:** set in the server config.
- **Admin commands:** `/godwand_progress unlock|lock|reset <player> <skill>`.

</details>
