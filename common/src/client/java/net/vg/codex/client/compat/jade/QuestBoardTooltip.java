package net.vg.codex.client.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.vg.codex.client.advancements.ClientQuestBoards;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Counts come from the server while the player stands near a board, so they are this player's own. */
public enum QuestBoardTooltip implements IBlockComponentProvider {
    INSTANCE;
    private static final Identifier UID = Identifier.parse("codex:quest_board");

    @Override
    public Identifier getUid() { return UID; }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        int accept = ClientQuestBoards.accept(), claim = ClientQuestBoards.claim(), choices = ClientQuestBoards.choices();
        if (accept + claim + choices == 0) { tooltip.add(Component.literal("Nothing new").withStyle(ChatFormatting.GRAY)); return; }
        if (accept > 0) tooltip.add(Component.literal(accept + (accept == 1 ? " quest to accept" : " quests to accept")).withStyle(ChatFormatting.GREEN));
        if (claim > 0) tooltip.add(Component.literal(claim + (claim == 1 ? " reward to claim" : " rewards to claim")).withStyle(ChatFormatting.GOLD));
        if (choices > 0) tooltip.add(Component.literal(choices + (choices == 1 ? " story choice waiting" : " story choices waiting")).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
