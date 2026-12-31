package net.vg.codex.client.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.vg.codex.client.advancements.T;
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
        if (accept + claim + choices == 0) { tooltip.add(Component.literal(T.s("Nothing new")).withStyle(ChatFormatting.GRAY)); return; }
        if (accept > 0) tooltip.add(Component.literal(T.n(accept, "%s quest to accept", "%s quests to accept")).withStyle(ChatFormatting.GREEN));
        if (claim > 0) tooltip.add(Component.literal(T.n(claim, "%s reward to claim", "%s rewards to claim")).withStyle(ChatFormatting.GOLD));
        if (choices > 0) tooltip.add(Component.literal(T.n(choices, "%s story choice waiting", "%s story choices waiting")).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
