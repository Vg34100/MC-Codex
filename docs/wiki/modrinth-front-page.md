# Codex

## Overview
Turns Minecraft's advancements into a **quest book**.

Codex gives you a bigger advancement screen and lets you build quests on top of the advancements you already have, whether they're vanilla, from a datapack or from other mods. Their objectives stay as they are. On top you can add story, item deliveries, rewards to claim, repeatable quests and party progress.

**Minecraft 1.20.1, 1.21, 1.21.1, 26.1 – 26.3** on Fabric, Forge (1.20.1) and NeoForge

---

## Features
- **Bigger quest screen:** Resizable, with zoom and a quest tracker on your HUD.
- **Quest cards:** Objectives, progress and rewards at a glance.
- **Deliveries:** Hand in items straight from the quest card.
- **Rewards:** Claim them when you're ready, including random treasure bags.
- **Repeatable quests:** With cooldowns or daily resets.
- **Story quests:** A dialogue panel with choices that unlock different paths.
- **Locked quests:** Stay locked until the quests before them are done.
- **Parties:** `/codex party invite <player>` shares quest progress with friends.
- **Quest Board:** A wooden board you right-click to open your quests. Put a few side by side or stack them and they join into one big board.
- **Quest Book:** Carry your quests around. Right-click to open them.
- **Village boards:** Villages sometimes have a Quest Board by the road.

---

## Comes with examples
- **24 vanilla advancements** get notes, and Stone Tools gets a small reward. Your progress on them is still normal vanilla progress.
- **The Camp Chronicle:** A separate 17-quest tab that takes you from your first crafting table to the Nether. It shows off story choices, deliveries, repeatable quests and party quests.

Pack makers can turn them off in `config/codex-examples.json`.

---

## For pack makers
Operators can turn on **Edit Mode** in the quest screen (or run `/codex advancements edit`) to build quests in game. Add a quest, pick what it needs, set what unlocks it, add rewards and story, then press Save. There are also editors for treasure lists and crafting/cooking recipes.

Everything you make is saved as a normal datapack, so you can ship it in a modpack and every new world gets it.

---

## Installation
1. Download Codex for your Minecraft version and loader.
2. Download **Architectury API** (and **Fabric API** on Fabric).
3. Put them in your `mods` folder.
4. Launch the game.

### Dependencies
- Fabric: Fabric API, Architectury API
- Forge / NeoForge: Architectury API (not needed on NeoForge 26.1 and 26.1.1)

---

## Usage
- Press your advancements key (`L`) to open the quest screen.
- Craft a **Quest Board** (3 planks on top, stick–paper–stick in the middle, 2 sticks as legs) or a **Quest Book** (book + paper).
- Find both in the creative menu: the board in Functional Blocks, the book in Tools & Utilities.

---

## FAQ
**Does it replace vanilla advancements?**  
No. It's the same advancements with more on top. Remove Codex and they're still there.

**Server or client?**  
Both. Add it on the server and on clients.

**Do I need to write JSON?**  
No. Edit Mode does it for you. You still can if you want to.

---

## Future Additions
- More example quest lines
- A board that opens straight to one tab
- Probably more stuff for the pack I'm making with it
