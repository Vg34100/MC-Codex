package net.vg.codex.client.advancements;

import com.google.gson.JsonObject;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.vg.codex.network.ClaimAdvancementRewardPayload;
import java.util.*;

/** Every quest with rewards waiting, each with what it gives and its own Claim button. */
public final class ClaimRewardsScreen extends CodexScreen {
    private static final int ROW = 38;
    private final CodexAdvancementsScreen parent;
    private boolean listening;
    private List<Identifier> ids = List.of();
    private int left, top, size, panelHeight, rows, page;

    public ClaimRewardsScreen(CodexAdvancementsScreen parent) { super(Component.literal(T.s("Rewards"))); this.parent = parent; }

    @Override protected void init() {
        if (parent.width != width || parent.height != height) parent.init(width, height);
        if (!listening) { parent.attachDialogueBackdrop(); listening = true; }
        ids = ClientClaimableRewards.available();
        size = Math.min(380, width - 24); left = (width - size) / 2;
        rows = Math.max(1, Math.min(5, (height - 24 - 44 - 40) / ROW));
        page = Math.min(page, Math.max(0, (ids.size() - 1) / rows));
        int shown = Math.max(1, Math.min(rows, ids.size() - page * rows));
        panelHeight = 44 + shown * ROW + 40;
        top = Math.max(12, (height - panelHeight) / 2);
        for (int i = page * rows; i < Math.min(ids.size(), (page + 1) * rows); i++) {
            Identifier id = ids.get(i);
            addRenderableWidget(Button.builder(Component.literal(T.s("Claim")), b -> NetworkManager.sendToServer(new ClaimAdvancementRewardPayload(id, -1)))
                    .bounds(left + size - 16 - 50, rowY(i) + 8, 50, 20).build());
        }
        int footer = top + panelHeight - 30, third = (size - 24 - 8) / 3;
        addRenderableWidget(Button.builder(Component.literal(T.s("Back")), b -> onClose()).bounds(left + 12, footer, third, 20).build());
        Button prev = addRenderableWidget(Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); }).bounds(left + 16 + third, footer, (third - 4) / 2, 20).build());
        Button next = addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); }).bounds(left + 16 + third + (third + 4) / 2, footer, (third - 4) / 2, 20).build());
        prev.active = page > 0; next.active = (page + 1) * rows < ids.size();
        prev.visible = next.visible = ids.size() > rows;
        Button all = addRenderableWidget(Button.builder(Component.literal(T.s("Claim All")), b -> {
            for (Identifier id : ids) NetworkManager.sendToServer(new ClaimAdvancementRewardPayload(id, -1));
        }).bounds(left + 20 + third * 2, footer, third, 20).build());
        all.active = !ids.isEmpty();
    }

    private int rowY(int index) { return top + 42 + (index % rows) * ROW; }

    @Override public void tick() {
        if (!ClientClaimableRewards.available().equals(ids)) rebuildWidgets();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float delta) {
        parent.extractRenderState(g, -10000, -10000, delta);
        g.nextStratum();
        g.fill(0, 0, width, height, 0x990B100C);
        g.fill(left - 2, top - 2, left + size + 2, top + panelHeight + 2, 0xFF151711);
        g.fill(left, top, left + size, top + panelHeight, 0xFFB8B9AF);
        g.fill(left + 2, top + 2, left + size - 2, top + panelHeight - 2, 0xFF3E4439);
        g.fill(left + 4, top + 4, left + size - 4, top + panelHeight - 4, 0xFA242722);
        g.fakeItem(new ItemStack(Items.CHEST), left + 14, top + 11);
        g.text(font, T.s("Rewards to claim"), left + 36, top + 15, 0xFFE4C76A, false);
        String count = ids.size() == 1 ? T.s("1 quest") : ids.size() + " quests";
        g.text(font, count, left + size - 16 - font.width(count), top + 15, 0xFFB6B9AD, false);
        g.fill(left + 14, top + 33, left + size - 14, top + 34, 0xFF444B3D);
        if (ids.isEmpty()) g.text(font, T.s("Nothing waiting. Finished quests with rewards show up here."), left + 16, top + 48, 0xFFB6B9AD, false);
        var tree = minecraft.getConnection() == null ? null : minecraft.getConnection().getAdvancements().getTree();
        for (int i = page * rows; i < Math.min(ids.size(), (page + 1) * rows); i++) {
            Identifier id = ids.get(i);
            int ry = rowY(i);
            if (i % rows != 0) g.fill(left + 14, ry - 2, left + size - 14, ry - 1, 0xFF33382E);
            var node = tree == null ? null : tree.get(id);
            boolean shown = node != null && node.advancement().display().isPresent();
            ItemStack icon = shown ? node.advancement().display().get().getIcon().create() : new ItemStack(Items.BOOK);
            String name = shown ? node.advancement().display().get().getTitle().getString() : id.getPath();
            g.fakeItem(icon, left + 16, ry + 10);
            int nameRight = left + size - 16 - 50 - 8;
            g.text(font, font.plainSubstrByWidth(name, nameRight - left - 40), left + 38, ry + 2, 0xFFF1F1E7, false);
            JsonObject rewards = ClientAdvancementRewards.forAdvancement(id);
            int rx = left + 38;
            if (rewards != null) for (JsonObject reward : net.vg.codex.advancement.QuestRewards.entries(rewards, id)) {
                if (rx + 16 > nameRight) break;
                ItemStack stack = ClientRewardPresentation.icon(reward);
                g.fakeItem(stack, rx, ry + 14);
                g.itemDecorations(font, stack, rx, ry + 14);
                if (x >= rx && x < rx + 16 && y >= ry + 14 && y < ry + 30) g.setTooltipForNextFrame(font, Component.literal(ClientRewardPresentation.label(reward)), x, y);
                rx += 18;
            }
        }
        super.extractRenderState(g, x, y, delta);
        QuestFeedback.render(g, top - 8);
    }

    @Override public void removed() {
        if (listening) { parent.detachDialogueBackdrop(); listening = false; }
        super.removed();
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
}
