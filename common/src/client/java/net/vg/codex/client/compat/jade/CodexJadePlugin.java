package net.vg.codex.client.compat.jade;

import net.vg.codex.block.QuestBoardBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Optional Jade tooltip: what a quest board has for the player looking at it. Never loaded without Jade. */
@WailaPlugin
public final class CodexJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(QuestBoardTooltip.INSTANCE, QuestBoardBlock.class);
    }
}
