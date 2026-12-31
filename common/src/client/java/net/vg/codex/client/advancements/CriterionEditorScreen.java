package net.vg.codex.client.advancements;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.vg.codex.advancement.QuestCriteria;
import net.vg.codex.advancement.QuestCriteria.CriterionType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** Visual criterion draft. Complex native/modded predicates keep their exact JSON. */
public final class CriterionEditorScreen extends QuestEditorDialog {
    private final BiConsumer<String, JsonObject> apply;
    private final Runnable remove;
    private final java.util.Map<Identifier, JsonObject> definitions;
    private String name;
    private CriterionType type;
    private String value;
    private JsonObject draft;

    public CriterionEditorScreen(Screen parent, String name, JsonObject entry, java.util.Map<Identifier, JsonObject> definitions, BiConsumer<String, JsonObject> apply, Runnable remove) {
        super(parent, entry == null ? T.s("Add Task") : T.s("Edit Task"));
        this.definitions = definitions; this.name = name; this.apply = apply; this.remove = remove;
        draft = entry == null ? null : entry.deepCopy();
        type = entry == null ? CriterionType.ITEM_OBTAINED : CriterionType.fromJson(entry);
        value = entry == null ? "" : QuestCriteria.extractValue(type, entry);
    }

    @Override protected void init() {
        super.init();
        addRenderableWidget(CycleButton.builder((CriterionType kind) -> Component.literal(T.s(kind.label)), type)
                .withValues(TYPE_ORDER).create(left + 12, top + 32, panelWidth - 24, 20, Component.literal(T.s("Task")), (button, kind) -> {
                    type = kind; draft = null; value = ""; error = ""; rebuildWidgets();
                }));
        if (type.hasValue) addRenderableWidget(Button.builder(Component.literal(actionLabel()), b -> configure())
                .bounds(left + 12, top + 58, panelWidth - 24, 22).build());
        if (type == CriterionType.ITEM_USED_ON_BLOCK) addRenderableWidget(Button.builder(Component.literal(T.s("Choose Item Used...")), b -> {
            minecraft.setScreen(new ItemPickerScreen(this, id -> { value = blockPart() + ";" + id; draft = null; }));
        }).bounds(left + 12, top + 86, panelWidth - 24, 20).build());
        if (type == CriterionType.ITEM_OBTAINED) addRenderableWidget(Button.builder(Component.literal(T.s("Or any item in a tag...")), b -> {
            var tags = BuiltInRegistries.ITEM.getTags().map(tag -> tag.key().location()).toList();
            minecraft.setScreen(new IdentifierSelectionScreen(this, T.s("Any Item In This Tag"), tags, IdentifierSelectionScreen::tagLabel, id -> { value = "#" + id; draft = null; error = ""; }));
        }).bounds(left + 12, top + 86, panelWidth - 24, 20).build());
        addRenderableWidget(Button.builder(Component.literal(T.s("Copy a Task From Another Quest…")), b -> {
            minecraft.setScreen(new IdentifierSelectionScreen(this, T.s("Copy From Which Quest?"), definitions.keySet(), id -> {
                try { return net.minecraft.network.chat.ComponentSerialization.CODEC.parse(net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, minecraft.level.registryAccess()), definitions.get(id).getAsJsonObject("display").get("title")).getOrThrow(); } catch (RuntimeException missing) { return Component.literal(id.toString()); }
            }, id -> {
                JsonObject criteria=definitions.get(id).getAsJsonObject("criteria"); java.util.List<Identifier> keys=new java.util.ArrayList<>(); java.util.Map<Identifier,String> names=new java.util.HashMap<>(); int i=0;
                for(String criterionName:criteria.keySet()){Identifier option=Identifier.fromNamespaceAndPath("codex","criterion/"+i++);keys.add(option);names.put(option,criterionName);}
                minecraft.setScreen(new IdentifierSelectionScreen(this,T.s("Which Task?"),keys,option->Component.literal(names.get(option).replace('_',' ')),option->{draft=criteria.getAsJsonObject(names.get(option)).deepCopy();type=CriterionType.fromJson(draft);value=QuestCriteria.extractValue(type,draft);}));
            }));
        }).bounds(left + 12, top + panelHeight - 76, panelWidth - 24, 20).build());
        footer(remove == null ? T.s("Add Task") : T.s("Done"), this::save, remove);
    }

    private static final CriterionType[] TYPE_ORDER = {CriterionType.ITEM_OBTAINED, CriterionType.SUBMIT_ITEMS, CriterionType.PLAYER_KILLED_ENTITY,
        CriterionType.CONSUME_ITEM, CriterionType.FISHED, CriterionType.BRED_ANIMALS, CriterionType.TAMED_ANIMAL, CriterionType.VILLAGER_TRADE,
        CriterionType.ENCHANTED_ITEM, CriterionType.FILLED_BUCKET, CriterionType.RECIPE_CRAFTED, CriterionType.STATISTIC, CriterionType.LOCATION_BIOME, CriterionType.LOCATION_STRUCTURE, CriterionType.CHANGED_DIMENSION,
        CriterionType.ITEM_USED_ON_BLOCK, CriterionType.RECIPE_UNLOCKED, CriterionType.ENTITY_KILLED_PLAYER, CriterionType.TICK, CriterionType.IMPOSSIBLE, CriterionType.CUSTOM};

    private String actionLabel() {
        return switch (type) {
            case SUBMIT_ITEMS -> T.s("Edit Delivery Items...");
            case STATISTIC -> T.s("Configure Statistic...");
            case CUSTOM -> T.s("Edit Criterion JSON...");
            case ITEM_OBTAINED -> value.isBlank() ? T.s("Choose Item…") : value.startsWith("#") ? T.f("Item tag: %s", value.substring(1)) : T.f("Item: %s", new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(value))).getHoverName().getString());
            case ITEM_USED_ON_BLOCK -> T.s("Choose Block...");
            case CONSUME_ITEM, FISHED, VILLAGER_TRADE, ENCHANTED_ITEM, FILLED_BUCKET -> value.isBlank() ? T.s("Any item (pick one to narrow it)...")
                    : value.startsWith("#") ? T.f("Item tag: %s", value.substring(1)) : T.f("Item: %s", new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(value))).getHoverName().getString());
            case BRED_ANIMALS, TAMED_ANIMAL -> value.isBlank() ? T.s("Any animal (pick one to narrow it)...") : T.f("Animal: %s", entityName(value));
            default -> value.isBlank() ? T.f("Choose %s...", T.s(type.label)) : value;
        };
    }

    static String entityName(String id) {
        try { return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(id)).getDescription().getString(); }
        catch (RuntimeException unknown) { return id; }
    }

    private String blockPart() { return value.contains(";") ? value.split(";", 2)[0] : "minecraft:stone"; }

    private void configure() {
        if (type == CriterionType.SUBMIT_ITEMS) {
            JsonArray rows = draft != null && draft.has("codex_submission") ? draft.getAsJsonArray("codex_submission") : new JsonArray();
            minecraft.setScreen(new ItemRequirementsScreen(this, rows, result -> {
                draft = new JsonObject(); draft.addProperty("trigger", "minecraft:impossible"); draft.add("codex_submission", result);
            }));
        } else if (type == CriterionType.STATISTIC) {
            JsonObject task = draft != null && draft.has("codex_statistic") ? draft.getAsJsonObject("codex_statistic") : new JsonObject();
            minecraft.setScreen(new StatisticTaskScreen(this, task, result -> {
                draft = new JsonObject(); draft.addProperty("trigger", "minecraft:impossible"); draft.add("codex_statistic", result);
            }));
        } else if (type == CriterionType.CUSTOM) {
            minecraft.setScreen(new JsonDocumentScreen(this, draft == null ? QuestCriteria.buildCriterionJson(CriterionType.IMPOSSIBLE, "") : draft, result -> {
                if (!result.has("trigger") || !result.get("trigger").isJsonPrimitive()) throw new IllegalArgumentException(T.s("A trigger ID is required"));
                Identifier.parse(result.get("trigger").getAsString()); draft = result.deepCopy();
            }));
        } else if (type == CriterionType.ITEM_OBTAINED || type.itemField() != null) {
            minecraft.setScreen(new ItemPickerScreen(this, id -> { value = id.toString(); draft = null; }));
        } else {
            List<Identifier> entries = new ArrayList<>();
            switch (type) {
                case PLAYER_KILLED_ENTITY, ENTITY_KILLED_PLAYER, BRED_ANIMALS, TAMED_ANIMAL -> BuiltInRegistries.ENTITY_TYPE.keySet().forEach(entries::add);
                case RECIPE_UNLOCKED, RECIPE_CRAFTED -> entries.addAll(ClientRecipeIds.all());
                case CHANGED_DIMENSION -> { if (minecraft.getConnection() != null) minecraft.getConnection().levels().forEach(level -> entries.add(level.identifier())); }
                case LOCATION_BIOME -> { if (minecraft.level != null) minecraft.level.registryAccess().lookupOrThrow(Registries.BIOME).keySet().forEach(entries::add); }
                case LOCATION_STRUCTURE -> { if (minecraft.level != null) minecraft.level.registryAccess().lookupOrThrow(Registries.STRUCTURE).keySet().forEach(entries::add); }
                case ITEM_USED_ON_BLOCK -> BuiltInRegistries.BLOCK.keySet().forEach(entries::add);
                default -> { }
            }
            minecraft.setScreen(new IdentifierSelectionScreen(this, T.f("Select %s", T.s(type.label)), entries, id -> {
                value = type == CriterionType.ITEM_USED_ON_BLOCK ? id + ";" + (value.contains(";") ? value.split(";", 2)[1] : "minecraft:stick") : id.toString(); draft = null;
            }));
        }
    }

    private void save() {
        if (name == null || name.isBlank()) throw new IllegalArgumentException(T.s("This task needs an ID"));
        if (draft == null) {
            if (type.hasValue && value.isBlank() && !type.allowsAny()) throw new IllegalArgumentException(T.s("Pick what the task is first"));
            draft = QuestCriteria.buildCriterionJson(type, value);
        }
        apply.accept(name.trim(), draft.deepCopy());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float tick) {
        super.extractRenderState(graphics, x, y, tick);
        String summary = switch (type) {
            case SUBMIT_ITEMS -> draft != null && draft.has("codex_submission") ? T.f("%s item(s). Delivered items are taken from the player.", draft.getAsJsonArray("codex_submission").size()) : T.s("Pick the items and amounts. Players can hand them in a few at a time.");
            case STATISTIC -> draft != null && draft.has("codex_statistic") ? T.s("Statistic set. Open it to change the target.") : T.s("Pick a statistic and the total to reach.");
            case CUSTOM -> T.s("Raw vanilla JSON. Kept exactly as written.");
            case TICK -> T.s("Done as soon as the quest unlocks.");
            case IMPOSSIBLE -> T.s("Never finishes by itself. Use /advancement or a quest action.");
            case CONSUME_ITEM, FISHED, VILLAGER_TRADE, ENCHANTED_ITEM, FILLED_BUCKET, BRED_ANIMALS, TAMED_ANIMAL ->
                    value.isBlank() ? T.s("Left empty, any one counts.") : T.f("Uses the vanilla %s trigger.", type.triggerId);
            default -> value.isBlank() ? T.s("Use the button above to pick it.") : value;
        };
        int summaryY = type == CriterionType.ITEM_USED_ON_BLOCK || type == CriterionType.ITEM_OBTAINED ? 116 : type.hasValue ? 94 : 62;
        if (remove != null) text(graphics, T.f("Task ID: %s", name), panelHeight - 92, 0xFF888888);
        if(summaryY + font.lineHeight <= panelHeight - 94) text(graphics, summary, summaryY, 0xFFBBBBBB);
    }
}
