package net.vg.codex.advancement;

import com.google.gson.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

/** The same authoritative result is used by detail pages, tree shortcuts and tests. */
public final class QuestActions {
    private QuestActions() { }
    public static JsonObject perform(ServerPlayer p, Identifier id, String action, String value, Optional<Identifier> selected, int reward) {
        boolean success = false;
        String message; Object[] args = {};
        JsonObject items = new JsonObject();
        JsonObject q = QuestDefinitions.get(id), state = QuestRuntime.refresh(p, id);
        switch (action) {
            case "accept" -> {
                success = QuestRuntime.accept(p, id);
                message = success ? Tr.m("You accepted the quest.") : unavailable(p, id, q, state, Tr.m("Finish this round and claim its rewards first."));
            }
            case "submit" -> {
                Map<Identifier, Integer> consumed = new LinkedHashMap<>();
                int count = QuestTransactions.submit(p, id, value, selected, consumed);
                success = count > 0;
                consumed.forEach((item, amount) -> items.addProperty(item.toString(), amount));
                if (success) args = new Object[]{count};
                message = success ? Tr.m("Delivered %s item(s). These were removed from your inventory.") : unavailable(p, id, q, state,
                    QuestRuntime.ready(p, id) ? "This delivery is already complete." : "No matching items in your inventory.");
            }
            case "claim" -> {
                int count = QuestTransactions.claim(p, id, reward); success = count > 0;
                if (success) args = new Object[]{count};
                message = success ? Tr.m("Claimed %s reward(s). Full inventory rewards are stored safely.") : unavailable(p, id, q, state,
                    QuestRuntime.ready(p, id) ? "Already claimed." : "Finish the objectives first.");
            }
            case "choice" -> {
                success = QuestRuntime.choose(p, id, value);
                message = success ? Tr.m("Your story choice has been saved. See the new chapter below.") : state.has("choice") ? Tr.m("You have already chosen a chapter. Your saved outcome is shown below.") : Tr.m("This story choice is not available yet.");
            }
            case "mailbox" -> {
                success = QuestJournal.collect(p); message = success ? Tr.m("Stored rewards collected.") : Tr.m("Your inventory is full.");
            }
            default -> throw new IllegalArgumentException("Unknown quest action");
        }
        JsonObject result = new JsonObject(); result.addProperty("action", action); result.addProperty("success", success); Tr.put(result, "message", message, args); result.add("items", items);
        return result;
    }
    private static String unavailable(ServerPlayer p, Identifier id, JsonObject q, JsonObject s, String fallback) {
        if (!QuestCycles.eligible(p, id, s)) return Tr.m("You joined after this party cycle began. Join the next cycle.");
        if (!QuestRuntime.unlocked(p, q)) return Tr.m("This quest is locked.");
        if (QuestDefinitions.managedLocal(q) && !QuestDefinitions.flag(s, "accepted")) return Tr.m("Accept the quest first.");
        if (s.has("next_available") && s.get("next_available").getAsLong() > System.currentTimeMillis()) return Tr.m("Not available yet.");
        return fallback;
    }
}
