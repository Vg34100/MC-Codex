"""Generates the bundled Camp Chronicle quest line (examples/bundled/showcase).

One early-game chain (camp -> stone -> iron -> farm/diamonds -> obsidian -> Nether)
with side quests that each show one Codex feature. Run from the repo root.
"""
import json, os, glob

ROOT = "examples/bundled/showcase"
NS = "codex_demo:camp_chronicle/"
ADV = f"{ROOT}/data/codex_demo/advancement/camp_chronicle"
SATCHEL = {"id": "codex:treasure_bag", "count": 1,
           "components": {"minecraft:custom_data": {"codex_pool": "codex_demo:codex_treasure/field_provisions"},
                          "minecraft:custom_name": {"text": "Camp Satchel"}},
           "bag_pool": "codex_demo:codex_treasure/field_provisions", "bag_name": "Camp Satchel"}

def has(*items):  # inventory_changed: all of these in the inventory
    out = []
    for it in items:
        name, count = (it, 1) if isinstance(it, str) else it
        p = {"items": f"minecraft:{name}"}
        if count > 1: p["count"] = {"min": count}
        out.append(p)
    return {"trigger": "minecraft:inventory_changed", "conditions": {"items": out}}
IMPOSSIBLE = {"trigger": "minecraft:impossible"}
def items(*pairs): return [{"id": f"minecraft:{i}", "count": c} for i, c in pairs]

# id: dict(parent, x, y, icon, title, desc, criteria, quest, rewards, frame, deliver, stat)
Q = {}
def quest(id, **kw): Q[id] = kw

quest("root", parent=None, x=0, y=90, icon="writable_book", title="The Camp Chronicle",
      desc="Start here. Pick how you want to begin.",
      criteria={"arrive": {"trigger": "minecraft:tick"}},
      quest={"quest_tab": True, "dialogue": {
          "intro": "Pick how you want to start.\n\nSet up camp: get a crafting table and a chest.\n\nKeep exploring: find a forest.\n\nBoth lead to the same quests after that. You can only pick one.",
          "speaker": "Field Notes", "speaker_icon": "minecraft:book", "animate": True,
          "choices": [
              {"id": "campkeeper", "label": "Set up camp", "text": "Get a crafting table and a chest.", "next_quest": NS + "builder"},
              {"id": "wanderer", "label": "Keep exploring", "text": "Find a forest.", "next_quest": NS + "wanderer"}]}})

quest("builder", parent="root", x=90, y=60, icon="crafting_table", title="Set Up Camp",
      desc="Get a crafting table and a chest.", criteria={"camp": has("crafting_table", "chest")},
      quest={"acceptance": True, "requires_choice": {"quest": NS + "root", "choice": "campkeeper"}, "dialogue": {
          "intro": "Get a crafting table and a chest.", "progress": "Get a crafting table and a chest into your inventory.",
          "complete": "Done. Next: stone tools.", "speaker": "Field Notes", "speaker_icon": "minecraft:crafting_table"}},
      rewards={"experience": 10, "codex_items": items(("bread", 3), ("torch", 8))})

quest("wanderer", parent="root", x=90, y=120, icon="oak_sapling", title="Keep Exploring",
      desc="Find a Forest biome.",
      criteria={"forest": {"trigger": "minecraft:location", "conditions": {"player": [
          {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"biomes": "minecraft:forest"}}}]}}},
      quest={"acceptance": True, "requires_choice": {"quest": NS + "root", "choice": "wanderer"}, "dialogue": {
          "intro": "Find a forest.", "progress": "It has to be a normal Forest. Birch and dark forests don't count.",
          "complete": "Done. Next: stone tools.", "speaker": "Field Notes", "speaker_icon": "minecraft:compass"}},
      rewards={"experience": 10, "codex_items": items(("bread", 3), ("torch", 8))})

quest("stone", parent="builder", x=180, y=90, icon="stone_pickaxe", title="Stone Tools",
      desc="Mine 16 stone. Only stone mined after accepting counts.", criteria={"mine_stone": IMPOSSIBLE},
      stat={"mine_stone": ("mined|minecraft:stone", 16)},
      quest={"acceptance": True, "requires": [[NS + "builder", NS + "wanderer"]], "dialogue": {
          "intro": "Make a wooden pickaxe if you don't have one, then mine 16 stone.",
          "progress": "16 stone. Only the stone mined after accepting counts.",
          "complete": "Done. Use the furnace and coal to smelt iron."}},
      rewards={"experience": 10, "codex_items": items(("furnace", 1), ("coal", 8))})

quest("iron", parent="stone", x=270, y=90, icon="iron_ingot", title="First Iron",
      desc="Get 3 iron ingots.", criteria={"ingots": has(("iron_ingot", 3))},
      quest={"acceptance": True, "requires": [NS + "stone"], "dialogue": {
          "intro": "Mine iron ore and smelt it. 3 ingots is enough for an iron pickaxe.",
          "progress": "Get 3 iron ingots into your inventory.",
          "complete": "Done. Use the bucket for the farm."}},
      rewards={"experience": 15, "codex_items": items(("bucket", 1))})

quest("diamonds", parent="iron", x=360, y=60, icon="diamond", title="Diamonds", frame="goal",
      desc="Get 3 diamonds.", criteria={"diamonds": has(("diamond", 3))},
      quest={"acceptance": True, "requires": [NS + "iron"], "dialogue": {
          "intro": "Diamonds are deep, mostly around Y -58. You need an iron pickaxe to mine them. 3 makes a pickaxe.",
          "progress": "Get 3 diamonds into your inventory.",
          "complete": "Done. Make a diamond pickaxe. You need it to mine obsidian."}},
      rewards={"experience": 20, "codex_items": items(("torch", 16), ("bread", 4))})

quest("obsidian", parent="diamonds", x=450, y=60, icon="obsidian", title="Obsidian",
      desc="Get 10 obsidian.", criteria={"obsidian": has(("obsidian", 10))},
      quest={"acceptance": True, "requires": [NS + "diamonds"], "dialogue": {
          "intro": "Pour water on still lava to make obsidian, then mine it with a diamond pickaxe. A portal needs 10.",
          "progress": "Get 10 obsidian into your inventory.",
          "complete": "Done. Build the portal and light it with the flint and steel."}},
      rewards={"experience": 20, "codex_items": items(("flint_and_steel", 1))})

quest("nether", parent="obsidian", x=540, y=60, icon="netherrack", title="Into the Nether", frame="challenge",
      desc="Go through a Nether portal.",
      criteria={"nether": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "minecraft:the_nether"}}},
      quest={"acceptance": True, "requires": [NS + "obsidian"], "dialogue": {
          "intro": "Build a 4 by 5 obsidian frame and light it. Bring food and spare blocks.",
          "progress": "Go through the portal.",
          "complete": "Done. Piglins leave you alone if you wear gold. Take the helmet."},
          "celebration": {"enabled": True, "title": "Into the Nether", "sound": "minecraft:ui.toast.challenge_complete"}},
      rewards={"experience": 30, "codex_items": items(("golden_helmet", 1))})

quest("farm", parent="iron", x=360, y=120, icon="wheat", title="A Small Farm",
      desc="Get 16 wheat.", criteria={"wheat": has(("wheat", 16))},
      quest={"acceptance": True, "requires": [NS + "iron"], "dialogue": {
          "intro": "Plant seeds next to water and harvest 16 wheat. Fill the bucket at any water source.",
          "progress": "Get 16 wheat into your inventory.",
          "complete": "Done. Plant the carrots and potatoes too."}},
      rewards={"experience": 10, "codex_items": items(("carrot", 4), ("potato", 4))})

quest("letters", parent="root", x=0, y=180, icon="paper", title="Letters Home",
      desc="Write a letter home. More letters unlock as you go.",
      criteria={"open_journal": {"trigger": "minecraft:tick"}},
      quest={"dialogue": {
          "intro": "Write a letter home. More letters unlock as you finish quests.",
          "progress": "Pick what to write about.", "complete": "Write a letter home.",
          "choices": [
              {"id": "camp_report", "label": "Write about the camp", "text": "Set up a camp. Got a crafting table and a chest so far.",
               "when": [[{"quest": NS + "builder", "state": "completed"}, {"quest": NS + "wanderer", "state": "completed"}]]},
              {"id": "diamond_report", "label": "Write about the diamonds", "text": "Found diamonds today. Made a pickaxe with them.",
               "when": [[{"quest": NS + "diamonds", "state": "completed"}]]},
              {"id": "nether_report", "label": "Write about the Nether", "text": "Went through a Nether portal. Wearing gold so the piglins leave me alone.",
               "when": [[{"quest": NS + "nether", "state": "completed"}]]}]}})

# Side quests: each shows one feature.
quest("supply", parent="builder", x=180, y=0, icon="chest", title="Camp Supplies",
      desc="Deliver 16 cobblestone and 8 logs. Repeatable every 30 seconds.", criteria={"deliver": IMPOSSIBLE},
      deliver=[{"id": "minecraft:cobblestone", "count": 16}, {"tag": "minecraft:logs", "count": 8}],
      quest={"acceptance": True, "requires": [[NS + "builder", NS + "wanderer"]], "repeat": {"enabled": True, "cooldown_seconds": 30}, "dialogue": {
          "intro": "Deliver 16 cobblestone and 8 logs of any kind for a Camp Satchel.",
          "progress": "You can hand them in a few at a time.",
          "complete": "Done. Use the satchel to open it. You can do this again in 30 seconds.",
          "speaker": "Field Notes", "speaker_icon": "minecraft:chest"}},
      rewards={"experience": 5, "codex_items": [SATCHEL]})

quest("timber", parent="supply", x=270, y=0, icon="oak_log", title="Marked Timber",
      desc="Deliver 4 logs and 1 oak log named Camp Timber. Name it with an anvil.", criteria={"deliver": IMPOSSIBLE},
      deliver=[{"tag": "minecraft:logs", "count": 4}, {"id": "minecraft:oak_log", "components": {"minecraft:custom_name": "Camp Timber"}, "count": 1}],
      quest={"acceptance": True, "requires": [NS + "supply"], "repeat": {"enabled": True, "cooldown_seconds": 15}, "dialogue": {
          "intro": "Deliver 4 logs of any kind and 1 oak log named Camp Timber. Name it with an anvil.",
          "progress": "The named log doesn't count toward the 4 logs.", "complete": "Done. Claim your reward."}},
      rewards={"experience": 3, "codex_items": items(("apple", 2))})

quest("night_watch", parent="stone", x=270, y=150, icon="stone_sword", title="Night Watch",
      desc="Kill 5 zombies. Only kills after accepting count.", criteria={"zombies": IMPOSSIBLE},
      stat={"zombies": ("killed|minecraft:zombie", 5)},
      quest={"acceptance": True, "requires": [NS + "stone"], "dialogue": {
          "intro": "Kill 5 zombies. They come out at night.",
          "progress": "Only zombies killed after accepting count.",
          "complete": "Done. Hold the shield in your off hand and right-click to block."}},
      rewards={"experience": 15, "codex_items": items(("shield", 1))})

quest("communal", parent="stone", x=270, y=210, icon="cobblestone", title="For Everyone at Camp",
      desc="Deliver 32 cobblestone, alone or with your party. One reward for the whole party.", criteria={"deliver": IMPOSSIBLE},
      deliver=[{"id": "minecraft:cobblestone", "count": 32}],
      quest={"acceptance": True, "requires": [NS + "stone"], "repeat": {"enabled": True, "schedule": "cooldown", "cooldown_seconds": 30, "scope": "party"}, "dialogue": {
          "intro": "Deliver 32 cobblestone. If you're in a party, everyone's deliveries count.",
          "progress": "Everyone in your party can deliver to this. There's one reward for the whole party.",
          "complete": "Done. One person claims the reward for the party."}},
      rewards={"codex_items": items(("iron_ingot", 4))})

quest("heading", parent="iron", x=360, y=0, icon="compass", title="A Way Back",
      desc="Get a compass. It points to world spawn, not your bed.", criteria={"compass": has("compass")},
      quest={"requires": [NS + "iron"], "dialogue": {
          "intro": "Make a compass from 4 iron and 1 redstone. It points to world spawn.",
          "progress": "Get a compass into your inventory.",
          "complete": "Done. It points to spawn, not your bed."}},
      rewards={"experience": 5, "codex_items": items(("map", 1))})

quest("daily", parent="farm", x=450, y=120, icon="bread", title="Daily Bread",
      desc="Deliver 6 wheat. Resets every day at 00:00 UTC.", criteria={"deliver": IMPOSSIBLE},
      deliver=[{"id": "minecraft:wheat", "count": 6}],
      quest={"acceptance": True, "requires": [NS + "farm"], "repeat": {"enabled": True, "schedule": "daily_utc", "scope": "personal"}, "dialogue": {
          "intro": "Deliver 6 wheat for a Camp Satchel. Resets every day.",
          "progress": "Deliver 6 wheat.", "complete": "Done for today. Resets at 00:00 UTC."}},
      rewards={"experience": 2, "codex_items": [SATCHEL]})

quest("everyone", parent="farm", x=450, y=180, icon="hay_block", title="A Share for Everyone",
      desc="Deliver 12 wheat as a party. Everyone gets their own reward.", criteria={"deliver": IMPOSSIBLE},
      deliver=[{"id": "minecraft:wheat", "count": 12}],
      quest={"acceptance": True, "requires": [NS + "farm"], "repeat": {"enabled": True, "scope": "party", "rewards": "each", "cooldown_seconds": 15}, "dialogue": {
          "intro": "Deliver 12 wheat as a party. Everyone in the party when you accept gets 3 bread.",
          "progress": "Everyone's wheat counts. Each player claims their own bread.",
          "complete": "Done. Everyone claims their own bread before you start the next one."}},
      rewards={"codex_items": items(("bread", 3))})

def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf8", newline="\n") as f: json.dump(data, f, indent=2, ensure_ascii=False); f.write("\n")

for old in glob.glob(f"{ADV}/*.json"): os.remove(old)
quests, rewards, delivers, stats, layout = {}, {}, {}, {}, {}
for key, q in Q.items():
    id = NS + key
    display = {"icon": {"id": "minecraft:" + q["icon"]}, "title": q["title"], "description": q["desc"],
               "show_toast": True, "announce_to_chat": False}
    if q.get("frame"): display["frame"] = q["frame"]
    if q["parent"] is None: display["background"] = "minecraft:block/stone"
    adv = {"display": display, "criteria": q["criteria"]}
    if q["parent"]: adv["parent"] = NS + q["parent"]
    write(f"{ADV}/{key}.json", adv)
    quests[id] = q["quest"]
    if "rewards" in q: rewards[id] = q["rewards"]
    if "deliver" in q: delivers[id + "#deliver"] = {"items": q["deliver"]}
    for crit, (stat, target) in q.get("stat", {}).items(): stats[f"{id}#{crit}"] = {"id": stat, "target": target}
    layout[id] = {"x": q["x"], "y": q["y"]}
write(f"{ROOT}/codex/quests.json", quests)
write(f"{ROOT}/codex/claimable_rewards.json", rewards)
write(f"{ROOT}/codex/submission_tasks.json", delivers)
write(f"{ROOT}/codex/statistic_tasks.json", stats)
write(f"{ROOT}/codex/layout.json", {"positions": layout})
manifest = json.load(open("examples/bundled/manifest.json"))
manifest["showcase"] = [p for p in manifest["showcase"] if "/advancement/camp_chronicle/" not in p] + \
    [f"data/codex_demo/advancement/camp_chronicle/{k}.json" for k in Q]
write("examples/bundled/manifest.json", manifest)
print(len(Q), "quests")
