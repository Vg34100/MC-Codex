# Making a quest line

Codex quests are made in game, inside the advancements screen. You need operator permission, which means cheats on in single player or `/op` on a server.

## Your first quest line

### 1. Turn on Edit Mode

Press **L** to open the advancements screen. Click **Edit Mode: Off** in the bottom left to turn it on. A panel opens on the right, and a hint line at the bottom of the map shows what you can click.

### 2. Make a tab

Click the **+** at the end of the tab row.

- **Tab name**: what players see on the tab.
- **Icon**: click it to pick any item.
- **Background**: the texture behind the map.
- **First quest**: every tab starts with one quest. "Done right away" finishes it as soon as the player sees the tab, which suits a "start here" quest.

Click **Create**.

### 3. Add quests

Select a quest and click **+ Add Quest Here**. You can also right-click an empty spot on the map. Give the quest a title, an icon, and a task to start with, then click **Create**. The new quest is attached below the one you had selected.

To attach a quest somewhere else later, select it and click **Move Under…**.

### 4. Set the task

Under **Tasks**, click the task to change it, or click **+ Add Task** to add another one. The main types:

| Task | What the player does |
| --- | --- |
| Get an item | Has the item in their inventory. Use "Or any item in a tag" for things like any log. |
| Deliver items | Hands items in from the quest screen. The items are taken, and a few at a time is fine. |
| Kill a mob | Kills a mob of that type. |
| Craft an item | Crafts it. |
| Reach a statistic | Reaches a vanilla statistic, such as mining 100 stone. |
| Visit a biome / Find a structure / Enter a dimension | Goes there. |
| Instantly | Nothing. The task finishes as soon as the quest unlocks. |
| Never (command only) | Finishes only from a command or a quest action. |

With more than one task, **Finish when** picks between all of the tasks and any one of them.

### 5. Add rewards

Click **+ Add Reward**. You can give items, XP, a recipe, a loot table, a random pick from a treasure list, a treasure bag the player opens later, or run a datapack function. Tick **Claim rewards manually** if the player should click Claim to get them. Otherwise they get them right away.

### 6. Lock quests behind other quests

The lines on the map are only for looks. To make a quest wait for another one, select it and open **Story, Unlock & Repeat…**, then the **Unlock** page.

- **Add the quest it's attached to** is the one-click option for a normal chain.
- **Add Quest…** picks any quest, including one in another tab.
- **Or…** on a row adds another quest that also counts. "Set Up Camp or Keep Exploring" means either one is enough.

The quest stays locked until every row is done.

### 7. Write the story (optional)

The **Story** page has three texts: what the quest says before the player starts, while they're doing it, and after they finish. **Speaker & Presentation…** sets a name and icon for whoever is talking.

On the **Rules** page, **Player must accept quest** adds an Accept button, and progress only counts after the player clicks it.

Click **Done** to go back to the map.

### 8. Save

Nothing is kept until you press **Save** at the bottom of the panel. **Undo** takes back the last change to the selected quest.

### 9. Test it

Turn Edit Mode off and look at the tab as a player would. **Tools → Preview** shows the tab as a new player sees it, without touching your own progress. **Tools → Problems** lists broken links and missing items.

## More you can do

- **Repeatable quests**: on the **Rules** page, turn on Repeatable. Then pick a cooldown, a daily reset or a fixed interval, and whether each player or the whole party shares a cycle. This works with Deliver and statistic tasks.
- **Story choices**: the **Choices** page adds buttons such as "Set up camp" or "Keep exploring". A choice can open a chapter that stays locked for players who chose differently. Set up the locked side on the **Branch** page.
- **Chapter celebration**: the **Effects** page shows a banner and plays a sound when the quest is done.
- **Tab options**: the **Tab** page on a tab's first quest controls whether the tab shows from the start, and whether every quest shows greyed out or only the next few.
- **Treasure lists**: weighted random loot pools you can use as rewards. Open them from the panel.
- **Recipe Editor**: add or change crafting recipes for your pack.
- **Edit existing advancements**: vanilla and other mods' advancement tabs can be edited the same way. Codex keeps anything it doesn't show a button for.

## Advanced

- **Task Groups**: mixed and/or rules, for example "task A, plus either B or C".
- **Edit JSON**: the full advancement file, for anything the buttons don't cover.
- **Pack Creator Tools**: duplicate a branch, change rules on many quests at once, and migrate old IDs.

Codex saves your quests as normal advancement files plus a small `codex/quests.json`, so they can ship in a datapack. For file locations, commands and all the details, see the [full reference](../development/quest-authoring-reference.md).

## Parties

Players can team up with `/codex party invite <player>`, `/codex party accept` and `/codex party leave`. Party members share quest progress, and each one claims their own rewards.
