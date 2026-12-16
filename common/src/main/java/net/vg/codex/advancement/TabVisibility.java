package net.vg.codex.advancement;

import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * How much of a tab players see before they've earned anything in it.
 * New Codex tabs default to quest-book style: the tab is there from the start and every quest
 * shows, greyed out until done. Vanilla and other mods' tabs keep vanilla's rules unless the
 * root quest sets {@code show_tab_early} / {@code show_all_quests}.
 */
public final class TabVisibility {
    private TabVisibility() { }
    public enum Mode { VANILLA, TAB, ALL }
    public static final ThreadLocal<Boolean> REENTRY = ThreadLocal.withInitial(() -> false);
    private static volatile MinecraftServer server;

    public static void attach(MinecraftServer value) { server = value; }

    public static Mode mode(Identifier root) {
        JsonObject q = QuestDefinitions.get(root);
        Boolean early = option(q, "show_tab_early"), all = option(q, "show_all_quests");
        if (early == null || all == null) {
            boolean fresh = codexTab(root);
            if (early == null) early = fresh;
            if (all == null) all = fresh;
        }
        return all ? Mode.ALL : early ? Mode.TAB : Mode.VANILLA;
    }

    private static Boolean option(JsonObject q, String key) {
        return q.has(key) && q.get(key).isJsonPrimitive() && q.getAsJsonPrimitive(key).isBoolean() ? q.get(key).getAsBoolean() : null;
    }

    /** True when only the Codex pack defines this root, so it is a tab made in Codex. */
    public static boolean codexTab(Identifier root) {
        MinecraftServer current = server;
        if (current == null) return false;
        //? if <1.21 {
        /*String folder = "advancements/";
        *///?} else {
        String folder = "advancement/";
        //?}
        var stack = current.getResourceManager().getResourceStack(Identifier.fromNamespaceAndPath(root.getNamespace(), folder + root.getPath() + ".json"));
        if (stack.isEmpty()) return false;
        for (var resource : stack) if (!resource.sourcePackId().contains(AdvancementPackSync.PACK_ID)) return false;
        return true;
    }
}
