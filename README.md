# Codex

Turns Minecraft's advancements into a quest book. Your vanilla, datapack and modded advancements stay as they are. Codex adds a bigger advancement screen and lets you add quests on top: item deliveries, rewards to claim, repeatable tasks, story with choices, and parties that share progress.

Works on Minecraft 1.20.1 (Fabric, Forge), 1.21, 1.21.1, 26.1, 26.1.1, 26.1.2, 26.2 and 26.3 (Fabric, NeoForge). Client and dedicated server.

Requires Architectury API (not needed on NeoForge 26.1 and 26.1.1), plus Fabric API on Fabric.

## What's in it

- A larger, resizable advancement screen with zoom, a quest tracker and delivery receipts.
- Quest cards that show objectives, progress bars and rewards at a glance.
- Deliveries: hand in items from the quest card, or by clicking an item in a quest's tooltip.
- Rewards you claim when you're ready, including random treasure bags.
- Repeatable quests, with cooldowns or daily resets.
- Story quests with a dialogue panel and choices that unlock different paths.
- Parties: invite friends with `/codex party invite <player>` to share quest progress.

## Included examples

Six vanilla advancements get extra notes and rewards, and a separate tab called **The Camp Chronicle** shows off everything above in twelve quests. They work without other mods, and pack makers can turn them off. See [included examples](docs/wiki/included-examples.md).

## For pack makers

Operators can turn on Edit Mode in the advancement screen (or run `/codex advancements edit`) to edit existing advancements or make new trees in game. There are editors for rewards, story, branches, treasure lists and crafting/cooking recipes. Everything you make is saved as a normal datapack.

- [Quest authoring](docs/wiki/quest-authoring.md)
- [Quest feedback](docs/wiki/quest-feedback.md)
- [Recipe editor](docs/wiki/recipe-editor.md)

## Building

Run `python build-smart.py :26.3-fabric:packageTarget` with Java 25. Jars end up in `build/libs/<minecraft>-<loader>/`.
