package net.vg.codex.client.advancements;

import com.google.gson.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.vg.codex.advancement.QuestDefinitions;
import java.util.*;

/**
 * Quest card shown over the quest tree, in the same frame as the story panel: what the quest asks for,
 * how far along you are and what it gives, with only the actions that apply right now.
 */
public final class QuestDetailsScreen extends CodexScreen {
    public final Identifier id;
    private final Screen parent;
    private final Component description;
    private final CodexAdvancementsScreen backdrop;
    private boolean listening;
    private Button accept, claim, stored, retry, rewardPreview, story, pin, back;
    private final List<Button> submissions = new ArrayList<>();
    private boolean loaded;
    private int loadingTicks;
    private int left, top, size, panelHeight, textY, rowsY, rewardsY;
    private ItemStack icon = new ItemStack(Items.BOOK);
    private List<String> lines = List.of();
    private final List<Row> rows = new ArrayList<>();
    private final List<JsonObject> rewards = new ArrayList<>();
    private String shown = "";

    private record Row(ItemStack icon, String label, int done, int need, boolean check) { }

    public QuestDetailsScreen(Screen parent, Identifier id, Component title, Component description) {
        super(title); this.parent = parent; this.id = id; this.description = description;
        this.backdrop = parent instanceof CodexAdvancementsScreen tree ? tree : parent instanceof StoryChoicesScreen s ? s.backdropTree() : null;
    }
    public static Screen open(Screen parent, Identifier id, Component title, Component description) {
        JsonObject info = ClientQuests.info(id), presentation = ClientQuests.presentation(id);
        boolean story = info.has("definition")
                ? info.getAsJsonObject("definition").has("dialogue") && info.getAsJsonObject("definition").getAsJsonObject("dialogue").size() != 0
                : presentation.has("dialogue") && presentation.get("dialogue").getAsBoolean();
        return story ? new StoryChoicesScreen(parent, id, title, description) : new QuestDetailsScreen(parent, id, title, description);
    }
    CodexAdvancementsScreen storyBackdrop() { return backdrop; }

    @Override protected void init() {
        ClientQuests.watch(id);
        if (backdrop != null && (backdrop.width != width || backdrop.height != height)) backdrop.init(width, height);
        if (backdrop != null && !listening) { backdrop.attachDialogueBackdrop(); listening = true; }
        var node = minecraft.getConnection() == null ? null : minecraft.getConnection().getAdvancements().getTree().get(id);
        if (node != null && node.advancement().display().isPresent()) icon = node.advancement().display().get().getIcon().create();
        submissions.clear();
        JsonObject info = ClientQuests.info(id); loaded = info.size() != 0;
        shown = key(info);
        size = Math.min(380, width - 24); left = (width - size) / 2;
        content(info);
        int textHeight = Math.max(1, lines.size()) * 11;
        int rowsHeight = rows.isEmpty() ? 0 : 16 + rows.size() * 20;
        int rewardsHeight = rewards.isEmpty() ? 0 : 16 + 22;
        panelHeight = Math.min(height - 24, 44 + textHeight + 8 + rowsHeight + rewardsHeight + 40);
        top = Math.max(12, (height - panelHeight) / 2);
        textY = top + 42; rowsY = textY + textHeight + 8; rewardsY = rowsY + rowsHeight;

        int footer = top + panelHeight - 30;
        back = addRenderableWidget(Button.builder(Component.literal(T.s("Back")), b -> onClose()).bounds(0, footer, 60, 20).build());
        accept = addRenderableWidget(Button.builder(Component.literal(T.s("Accept Quest")), b -> ClientQuests.action(id, "accept", "")).bounds(0, footer, 60, 20).build());
        claim = addRenderableWidget(Button.builder(Component.literal(T.s("Claim Rewards")), b -> ClientQuests.action(id, "claim", "")).bounds(0, footer, 60, 20).build());
        retry = addRenderableWidget(Button.builder(Component.literal(T.s("Retry Loading")), b -> { loadingTicks = 0; ClientQuests.retry(id); update(); }).bounds(0, footer, 60, 20).build());
        stored = addRenderableWidget(Button.builder(Component.literal(T.s("Collect Stored")), b -> ClientQuests.action(id, "mailbox", "")).bounds(0, footer, 60, 20).build());
        if (loaded) {
            List<JsonObject> deliveries = new ArrayList<>();
            for (JsonElement value : info.getAsJsonArray("tasks")) { JsonObject task = value.getAsJsonObject(); if (task.has("items")) deliveries.add(task); }
            if (!deliveries.isEmpty()) {
                Button submit = addRenderableWidget(Button.builder(Component.literal(deliveries.size() == 1 ? T.s("Submit Items") : T.s("Choose Delivery…")), b -> {
                    if (deliveries.size() == 1) ClientQuests.action(id, "submit", deliveries.get(0).get("criterion").getAsString());
                    else {
                        Map<Identifier, JsonObject> options = new LinkedHashMap<>();
                        for (int i = 0; i < deliveries.size(); i++) options.put(Identifier.fromNamespaceAndPath("codex", "delivery/" + i), deliveries.get(i));
                        minecraft.setScreen(new IdentifierSelectionScreen(this, T.s("Choose a Delivery"), options.keySet(),
                                key -> { JsonObject task = options.get(key); return Component.literal(task.get("criterion").getAsString().replace('_', ' ') + " • " + task.getAsJsonArray("items").size() + " requirements"); },
                                key -> ClientQuests.action(id, "submit", options.get(key).get("criterion").getAsString())));
                    }
                }).bounds(0, footer, 60, 20).build());
                submit.setTooltip(Tooltip.create(Component.literal(T.s("Takes the matching items from your inventory. Partial deliveries count."))));
                submissions.add(submit);
            }
        }
        boolean hasStory = loaded && info.getAsJsonObject("definition").has("dialogue");
        story = addRenderableWidget(Button.builder(Component.literal(T.s("Story")), b -> minecraft.setScreen(parent instanceof StoryChoicesScreen s && s.id.equals(id) ? parent : new StoryChoicesScreen(this, id))).bounds(0, footer, 60, 20).build());
        story.visible = hasStory;
        pin = addRenderableWidget(Button.builder(Component.literal(CodexClientSettings.pins.contains(id) ? T.s("Unpin") : T.s("Pin")), b -> { CodexClientSettings.pin(id); rebuildWidgets(); }).bounds(0, footer, 60, 20).build());
        pin.setTooltip(Tooltip.create(Component.literal(T.s("Show this quest's progress on screen while you play."))));
        rewardPreview = addRenderableWidget(Button.builder(Component.literal(T.s("Preview")), b -> {
            JsonObject current = ClientQuests.info(id);
            JsonObject r = current.has("rewards") ? current.getAsJsonObject("rewards") : ClientAdvancementRewards.forAdvancement(id);
            if (r != null) minecraft.setScreen(new RewardPreviewScreen(this, id, r, ClientClaimableRewards.contains(id) || current.has("claimable") && current.get("claimable").getAsBoolean()));
        }).bounds(left + size - 16 - 50, rewardsY, 50, 14).build());
        update();
    }

    /** Puts the visible footer buttons in one row: Back on the left, actions to the right. */
    private void layoutFooter() {
        List<Button> shownButtons = new ArrayList<>();
        shownButtons.add(back);
        for (Button b : List.of(retry, accept)) if (b.visible) shownButtons.add(b);
        for (Button b : submissions) if (b.visible) shownButtons.add(b);
        for (Button b : List.of(claim, stored, story, pin)) if (b.visible) shownButtons.add(b);
        int gap = 4, inner = size - 24, width = (inner - gap * (shownButtons.size() - 1)) / shownButtons.size();
        int x = left + 12, y = top + panelHeight - 30;
        for (Button b : shownButtons) { b.setX(x); b.setY(y); b.setWidth(width); x += width + gap; }
    }

    public void update() {
        JsonObject info = ClientQuests.info(id); if (back == null) return;
        if (info.size() == 0) {
            accept.visible = false; claim.visible = false; stored.visible = false; rewardPreview.visible = false;
            for (Button b : submissions) b.visible = false;
            retry.visible = loadingTicks >= 60;
            layoutFooter(); return;
        }
        retry.visible = false; rewardPreview.visible = !rewards.isEmpty();
        if (!loaded || !key(info).equals(shown)) { rebuildWidgets(); return; }
        JsonObject q = info.getAsJsonObject("definition"), s = info.getAsJsonObject("state");
        boolean accepted = QuestDefinitions.flag(s, "accepted"), done = QuestDefinitions.flag(s, "completed");
        long wait = info.has("available_in") ? info.get("available_in").getAsLong() : 0;
        boolean unlocked = info.get("unlocked").getAsBoolean();
        boolean managed = QuestDefinitions.managedLocal(q);
        boolean canAccept = unlocked && (!accepted || QuestDefinitions.repeat(q) && done && info.get("all_claimed").getAsBoolean()
                && (!info.has("cycle_claimed") || info.get("cycle_claimed").getAsBoolean()) && wait == 0);
        boolean canClaim = info.get("ready").getAsBoolean() && !info.get("all_claimed").getAsBoolean();
        // Accept only shows when it does something, or to say why the next cycle is not open yet.
        accept.visible = managed && (canAccept || done && QuestDefinitions.repeat(q) && !canClaim);
        accept.active = canAccept;
        accept.setMessage(Component.literal(!accepted ? T.s("Accept Quest") : wait > 0 ? T.f("Again in %s", ClientQuests.waitText(wait))
                : info.has("cycle_claimed") && !info.get("cycle_claimed").getAsBoolean() ? T.s("Waiting for party") : T.s("Start Again")));
        claim.visible = canClaim; claim.active = canClaim;
        stored.visible = info.has("stored_rewards") && info.get("stored_rewards").getAsInt() > 0;
        boolean canSubmit = unlocked && info.get("eligible").getAsBoolean() && (!managed || accepted && !done);
        for (Button b : submissions) { b.visible = canSubmit; b.active = canSubmit; }
        layoutFooter();
    }

    private String key(JsonObject info) { return info.size() == 0 ? "" : info.toString(); }

    /** Description, status notes, objective rows and rewards from the server's quest info. */
    private void content(JsonObject info) {
        rows.clear(); rewards.clear();
        StringBuilder text = new StringBuilder();
        if (info.size() == 0) {
            JsonObject cached = ClientQuests.presentation(id);
            if (cached.has("reason")) text.append(T.json(cached, "reason")).append("\n\n");
            text.append(description.getString()).append("\n\n").append(loadingTicks < 60 ? T.s("Loading…") : T.s("This is taking a while. Retry Loading asks again."));
            lines = wrap(text.toString()); return;
        }
        JsonObject q = info.getAsJsonObject("definition"), s = info.getAsJsonObject("state");
        if (!info.get("unlocked").getAsBoolean()) {
            JsonObject cached = ClientQuests.presentation(id);
            text.append(cached.has("reason") ? T.json(cached, "reason") : T.s("This quest is locked.")).append("\n\n");
        }
        String page = info.get("ready").getAsBoolean() ? "complete" : QuestDefinitions.flag(s, "accepted") ? "progress" : "intro";
        String said = "";
        if (q.has("dialogue")) {
            JsonObject d = q.getAsJsonObject("dialogue");
            if (d.has(page)) said = T.quest(d.get(page).getAsString());
        }
        text.append(said.isEmpty() ? description.getString() : said);
        if (info.has("shared") && info.get("shared").getAsBoolean()) {
            // Before a cycle starts the server has no reward mode yet; the quest definition says what it will be.
            boolean each = info.has("individual_rewards") && info.get("individual_rewards").getAsBoolean()
                    || !QuestDefinitions.flag(s, "accepted") && q.has("repeat") && q.getAsJsonObject("repeat").has("rewards") && q.getAsJsonObject("repeat").get("rewards").getAsString().equals("each");
            int party = ClientQuests.partyMembers().size();
            text.append("\n\n").append(party < 2 ? T.s("Party quest. You can do it alone, or invite players with the Party button.")
                    : each ? T.s("Party quest. Progress is shared. Everyone claims their own reward.") : T.s("Party quest. Progress is shared. One reward for the whole party."));
            if (!info.get("eligible").getAsBoolean()) text.append(" ").append(T.s("You joined after this round started, so you're in from the next one."));
            if (s.has("contributions")) {
                JsonObject c = s.getAsJsonObject("contributions"); String who = minecraft.player.getUUID().toString();
                text.append(" ").append(T.f("You've delivered %s.", c.has(who) ? c.get(who).getAsInt() : 0));
            }
        }
        lines = wrap(text.toString());
        for (JsonElement e : info.getAsJsonArray("tasks")) {
            JsonObject t = e.getAsJsonObject();
            if (t.has("items")) for (JsonElement item : t.getAsJsonArray("items")) {
                JsonObject i = item.getAsJsonObject();
                ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(i.get("id").getAsString())));
                rows.add(new Row(stack, i.has("label") ? i.get("label").getAsString() : stack.getHoverName().getString(),
                        i.get("submitted").getAsInt(), i.get("required").getAsInt(), false));
            }
            else if (t.has("target")) rows.add(new Row(ItemStack.EMPTY, pretty(t.get("criterion").getAsString()), t.get("value").getAsInt(), t.get("target").getAsInt(), false));
            else rows.add(new Row(ItemStack.EMPTY, pretty(t.get("criterion").getAsString()), t.get("done").getAsBoolean() ? 1 : 0, 1, true));
        }
        JsonObject r = info.has("rewards") ? info.getAsJsonObject("rewards") : ClientAdvancementRewards.forAdvancement(id);
        if (r != null && r.size() != 0) rewards.addAll(net.vg.codex.advancement.QuestRewards.entries(r, id));
    }

    private static String pretty(String criterion) {
        String s = criterion.replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private List<String> wrap(String text) {
        List<String> out = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            if (paragraph.isEmpty()) { out.add(""); continue; }
            for (var line : font.split(Component.literal(paragraph), size - 32)) {
                StringBuilder plain = new StringBuilder();
                line.accept((index, style, codepoint) -> { plain.appendCodePoint(codepoint); return true; });
                out.add(plain.toString());
            }
        }
        while (!out.isEmpty() && out.get(out.size() - 1).isEmpty()) out.remove(out.size() - 1);
        return out;
    }

    /** One short status line for the header. */
    private String status(JsonObject info) {
        if (info.size() == 0) return T.s("Loading…");
        if (!info.get("unlocked").getAsBoolean()) return T.s("Locked");
        JsonObject q = info.getAsJsonObject("definition"), s = info.getAsJsonObject("state");
        long wait = info.has("available_in") ? info.get("available_in").getAsLong() : 0;
        if (info.get("ready").getAsBoolean()) {
            if (!info.get("all_claimed").getAsBoolean() && !rewards.isEmpty()) return T.s("Rewards ready");
            return QuestDefinitions.repeat(q) && wait > 0 ? T.f("Done · again in %s", ClientQuests.waitText(wait)) : T.s("Done");
        }
        if (QuestDefinitions.managedLocal(q) && !QuestDefinitions.flag(s, "accepted")) return T.s("Not started");
        return T.s("In progress");
    }

    @Override public void tick() {
        if (ClientQuests.info(id).size() == 0) loadingTicks++;
        update();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float delta) {
        if (backdrop != null) backdrop.extractRenderState(g, -10000, -10000, delta);
        g.nextStratum();
        g.fill(0, 0, width, height, 0x990B100C);
        g.fill(left - 2, top - 2, left + size + 2, top + panelHeight + 2, 0xFF151711);
        g.fill(left, top, left + size, top + panelHeight, 0xFFB8B9AF);
        g.fill(left + 2, top + 2, left + size - 2, top + panelHeight - 2, 0xFF3E4439);
        g.fill(left + 4, top + 4, left + size - 4, top + panelHeight - 4, 0xFA242722);
        JsonObject info = ClientQuests.info(id);
        if (info.size() == 0) content(info);

        // Header: quest icon, title and a status chip.
        g.fakeItem(icon, left + 14, top + 11);
        String status = status(info);
        int chipWidth = font.width(status) + 10, chipX = left + size - 14 - chipWidth;
        boolean unlocked = info.size() > 0 && info.get("unlocked").getAsBoolean(), ready = unlocked && info.get("ready").getAsBoolean();
        int chipColor = status.equals(T.s("Rewards ready")) ? 0xFF3C6B2E : ready ? 0xFF3A4A5A : info.size() > 0 && !unlocked ? 0xFF5A3A33 : 0xFF4A4A3A;
        g.fill(chipX, top + 13, chipX + chipWidth, top + 25, chipColor);
        g.text(font, status, chipX + 5, top + 15, 0xFFF1F1E7, false);
        g.text(font, font.plainSubstrByWidth(title.getString(), chipX - left - 44), left + 36, top + 15, 0xFFE4C76A, false);
        g.fill(left + 14, top + 33, left + size - 14, top + 34, 0xFF444B3D);

        int maxText = Math.max(0, (rowsY - textY) / 11);
        for (int i = 0; i < Math.min(lines.size(), maxText); i++) g.text(font, lines.get(i), left + 16, textY + i * 11, 0xFFE6E6DA, false);

        if (!rows.isEmpty()) {
            g.text(font, T.s("Objectives"), left + 16, rowsY, 0xFFB6B9AD, false);
            int ry = rowsY + 14, barWidth = 70;
            for (Row row : rows) {
                if (ry + 18 > top + panelHeight - 34) break;
                boolean complete = row.done() >= row.need();
                int textX = left + 16;
                if (!row.icon().isEmpty()) { g.fakeItem(row.icon(), left + 16, ry); textX += 22; }
                else { g.text(font, complete ? "✔" : "•", left + 20, ry + 5, complete ? 0xFF8BD36B : 0xFFB6B9AD, false); textX += 16; }
                int barX = left + size - 16 - barWidth;
                g.text(font, font.plainSubstrByWidth(row.label(), barX - textX - 40), textX, ry + 5, complete ? 0xFF8BD36B : 0xFFF1F1E7, false);
                if (!row.check()) {
                    String count = Math.min(row.done(), row.need()) + " / " + row.need();
                    g.text(font, count, barX - 6 - font.width(count), ry + 5, 0xFFB6B9AD, false);
                    g.fill(barX, ry + 6, barX + barWidth, ry + 12, 0xFF151711);
                    int fill = row.need() <= 0 ? barWidth : Math.round(barWidth * Math.min(1F, row.done() / (float) row.need()));
                    g.fill(barX, ry + 6, barX + fill, ry + 12, complete ? 0xFF5FA34A : 0xFFC9A646);
                }
                ry += 20;
            }
        }

        if (!rewards.isEmpty()) {
            g.text(font, T.s("Rewards"), left + 16, rewardsY + 3, 0xFFB6B9AD, false);
            int rx = left + 16, ry = rewardsY + 16;
            for (JsonObject reward : rewards) {
                if (rx + 18 > left + size - 16) break;
                ItemStack stack = ClientRewardPresentation.icon(reward);
                g.fakeItem(stack, rx, ry);
                g.itemDecorations(font, stack, rx, ry);
                if (x >= rx && x < rx + 18 && y >= ry && y < ry + 18) g.setTooltipForNextFrame(font, Component.literal(ClientRewardPresentation.label(reward)), x, y);
                rx += 22;
            }
        }
        super.extractRenderState(g, x, y, delta);
        QuestFeedback.render(g, top - 8);
    }

    @Override public void removed() {
        if (backdrop != null && listening) { backdrop.detachDialogueBackdrop(); listening = false; }
        super.removed();
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
}
