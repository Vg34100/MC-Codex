# What comes with Codex

The downloaded mod includes 24 enhanced vanilla advancements and one separate, 17-quest **Camp Chronicle** tab. These are small editable examples, not a complete modpack. No content mods, changed recipes, fixed map, NPCs, or mandatory quest board are included.

## Vanilla field notes

These retain the original identifiers, parents, objectives, requirement groups and native rewards. Existing completion remains attached to the same advancements. Codex changes their presentation and attaches optional dialogue:

| Vanilla advancement | Included title | Addition |
| --- | --- | --- |
| Minecraft root | Minecraft: Field Notes | Introduction |
| Stone Age | Stone Tools | Journal entry and optional claim of 3 bread/5 XP |
| Acquire Hardware | First Iron | Journal entry |
| Getting an Upgrade | A Better Pick | Journal entry |
| We Need to Go Deeper | Into the Nether | Journal entry |
| A Seedy Place | Grow Some Food | Journal entry |

The full set covers 24 advancements across the Story, Nether, End, Adventure and Husbandry tabs; the table shows the first six. The rest of the vanilla trees keep their normal presentation. Vanilla advancement progress remains vanilla progress; the optional bread/XP claim is separate Codex state.

## The Camp Chronicle

This is its own tab and shows up in a fresh world. It's a short early-game line, from a crafting table to the Nether, and each quest shows off a different Codex feature.

| Quest | What it does | What it shows |
| --- | --- | --- |
| The Camp Chronicle | Pick "Set up camp" or "Keep exploring" | Story panel with a choice |
| Set Up Camp | Get a crafting table and a chest | Only unlocks if you picked camp |
| Keep Exploring | Find a Forest biome | Only unlocks if you picked exploring |
| Letters Home | Write a letter home | Dialogue choices that change as you progress |
| Stone Tools | Mine 16 stone after accepting | Accepting a quest, counting only after you accept |
| Camp Supplies | Deliver 16 cobblestone and 8 logs | Deliveries, a treasure bag, repeats every 5 minutes |
| A Proper Shelter | Deliver 32 planks and 8 glass | Delivering a few at a time |
| First Iron | Get 3 iron ingots | Needs Stone Tools first |
| Night Watch | Kill 5 zombies after accepting | Kill counting |
| For Everyone at Camp | Deliver 64 cobblestone | Party delivery, one shared reward, repeats every 10 minutes |
| A Small Farm | Get 16 wheat | |
| Find Your Way | Make a compass | A quest with no accept step |
| Daily Bread | Deliver 6 wheat | Resets every day at 00:00 UTC |
| A Share for Everyone | Deliver 12 wheat as a party | Everyone in the party gets their own reward |
| Diamonds | Get 3 diamonds | |
| Obsidian | Get 10 obsidian | |
| Into the Nether | Go through a Nether portal | End of the line |

Each quest unlocks once the one before it is done. Stone Tools and Camp Supplies open after either starting choice. You can do the party quests alone too.

All of it can be changed in Edit Mode, and the advanced JSON is there if you need it. Codex keeps track of which examples you've edited. When you update the mod, examples you haven't touched update with it, and the ones you've edited stay as you left them.

## Configure or remove the examples

`config/codex-examples.json` is created on the client installation hosting singleplayer, or on the dedicated server:

```json
{
  "vanilla": true,
  "showcase": true,
  "sagittary": true,
  "sleepcycle": true
}
```

Set `vanilla` or `showcase` to `false`, then restart the game/server. On a fresh installation these switches prevent installation. For already installed examples, disabling removes only installer-owned, unchanged content and keeps backups. Sidecar entries belonging to other authored quests are retained. Re-enabling restores content the switch removed; restarting does not recreate quests you deleted yourself in the editor.

**If you customized an example group, that group and its dependencies are retained when disabled.** This protects your work from deletion and avoids orphaned branches. Export/back up your changes, then remove unwanted nodes through the editor; setting a switch is not permission to delete customized content. Settings and authoring examples belong to the game/server installation and apply across worlds that use its authoring pack. Player progress remains world-specific.

Existing author definitions take precedence. New versions seed missing example entries rather than overwriting existing edits. Example ownership is tracked in `codex/bundled_examples.json`; keep that file when moving the authoring installation. Do not delete it as a way to disable content.

## Optional companion mods

Sagittary and Sleep Cycle are not bundled or required. When installed separately, their native advancement trees remain theirs. Codex supplies optional journal entries for three milestones in each mod, controlled by the corresponding switches above. Without those mods, their example sidecars are not installed and no imitation mod tree appears.

The development client uses the same bundled selection as a release installation; development companion JARs remain optional local runtime dependencies. Older development worlds can still contain your previous larger examples, because Codex preserves existing authored content. Use a fresh isolated installation to review exactly what a new download includes.

The separate 60–100 quest vanilla-plus pack will have its own distribution, recipe changes and progression. None of that larger campaign is installed by these examples.
