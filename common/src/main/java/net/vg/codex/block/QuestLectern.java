package net.vg.codex.block;

import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.codex.network.OpenQuestBookPayload;

/**
 * A quest book on a lectern. Reading it opens the quest book for whoever clicked; sneaking with an
 * empty hand takes it back. Other books keep the vanilla lectern screen.
 */
public final class QuestLectern {
    private QuestLectern() { }

    /** Runs on the server in place of the lectern's menu. Returns false to let vanilla open its book screen. */
    public static boolean open(Level level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof LecternBlockEntity lectern) || QuestBookItem.ITEM == null || !lectern.getBook().is(QuestBookItem.ITEM)) return false;
        if (!(player instanceof ServerPlayer serverPlayer)) return true;
        if (player.isSecondaryUseActive()) {
            ItemStack book = lectern.getBook().copy();
            BlockState state = level.getBlockState(pos);
            lectern.clearContent();
            if (state.getBlock() instanceof LecternBlock) LecternBlock.resetBookState(player, level, pos, state, false);
            if (!player.getInventory().add(book)) net.minecraft.world.level.block.Block.popResource(level, pos.above(), book);
            level.playSound(null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1F, 0.9F);
            return true;
        }
        level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1F, 1F);
        NetworkManager.sendToPlayer(serverPlayer, new OpenQuestBookPayload(true));
        return true;
    }
}
