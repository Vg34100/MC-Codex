package net.vg.codex.advancement;

import com.google.gson.*;

/** Templates only produce editable vanilla advancement criteria (plus optional Codex sidecars). */
public final class QuestTemplates {
    private QuestTemplates() { }
    public enum Type {
        OBTAIN("Get an item"), DELIVER("Deliver items"), DEFEAT("Kill a mob"),
        EXPLORE_BIOME("Visit a biome"), EXPLORE_DIMENSION("Enter a dimension"),
        CRAFT("Craft an item"), MILESTONE("Reach a statistic"), SEQUENCE("Get an item and craft one"),
        START("Done right away"), CUSTOM("Nothing (finish by command)");
        public final String label;
        Type(String label) { this.label = label; }
    }

    public static JsonObject criteria(Type type) {
        JsonObject result = new JsonObject();
        var kind = switch (type) {
            case OBTAIN, SEQUENCE -> QuestCriteria.CriterionType.ITEM_OBTAINED;
            case DELIVER -> QuestCriteria.CriterionType.SUBMIT_ITEMS;
            case DEFEAT -> QuestCriteria.CriterionType.PLAYER_KILLED_ENTITY;
            case EXPLORE_BIOME -> QuestCriteria.CriterionType.LOCATION_BIOME;
            case EXPLORE_DIMENSION -> QuestCriteria.CriterionType.CHANGED_DIMENSION;
            case CRAFT -> QuestCriteria.CriterionType.RECIPE_CRAFTED;
            case MILESTONE -> QuestCriteria.CriterionType.STATISTIC;
            case START -> QuestCriteria.CriterionType.TICK;
            case CUSTOM -> QuestCriteria.CriterionType.IMPOSSIBLE;
        };
        String value = switch (type) {
            case OBTAIN, SEQUENCE -> "minecraft:oak_log";
            case DELIVER -> "minecraft:iron_ingot x16";
            case DEFEAT -> "minecraft:zombie";
            case EXPLORE_BIOME -> "minecraft:plains";
            case EXPLORE_DIMENSION -> "minecraft:the_nether";
            case CRAFT -> "minecraft:crafting_table";
            case MILESTONE -> "mined|minecraft:stone >= 16";
            case START, CUSTOM -> "";
        };
        result.add("objective", QuestCriteria.buildCriterionJson(kind, value));
        if (type == Type.SEQUENCE) result.add("craft", QuestCriteria.buildCriterionJson(QuestCriteria.CriterionType.RECIPE_CRAFTED, "minecraft:crafting_table"));
        return result;
    }
}
