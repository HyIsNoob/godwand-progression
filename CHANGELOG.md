## 1.2.0

- New Skill Card: Radiant Ki. It needs God Wand 1.12.0 and is found in Ancient City chests (3%).
- With `scrollCasts` on, one Radiant Ki card covers a whole chain of Ki moves. The use ends 31 seconds after the last move.

## 1.1.0

- New Skill Card: Enuma Elish. It needs God Wand 1.11.0 and is found in End City chests (5%).
- New server option `scrollCasts` (off by default). When it is on, you can cast a skill you have not learned if you carry its card. Each use spends one card. Right-clicking a card still teaches the skill for good.

## 1.0.1

- Fixed: Skill Cards showed as a missing texture on Minecraft 1.21.11, 26.1.2 and 26.3.
- Lower chances: Supernova in Bastion Treasure 35% to 20%, Block Dominion in Stronghold Library 20% to 10%, Sword Rain in Pillager Outposts 12% to 5%.
- Fabric: chest rules can now be changed or added in `config/godwand_progression/loot_modifiers/`.
- Mob and boss drops: `"requires_advancement": ""` lets any player get the card.
- The mod page has a full guide for modpack makers.

## 1.0.0

- First release. Players start the God Wand with Spatial Path and Stone Cannon. Every other skill is learned from a Skill Card.
- Rare and Epic cards drop from structure chests, including modded structures and Lootr chests. Legendary cards drop from bosses killed by a player who owns a God Wand.
- Learned skills are kept through death. Duplicate cards stay in your inventory, so you can trade them.
- Locked skills are greyed out on the skill wheel.
- Admin commands: `/godwand_progress unlock|lock|reset|list`.
- Server config `startingSkills` sets the skills every player starts with.
