package net.vg.codex.client.advancements;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.vg.codex.block.QuestBoardBlock;
import net.vg.codex.network.QuestBoardStatusPayload;
import java.util.ArrayList;
import java.util.List;

/** What the nearby quest boards have for this player: counts from the server, glints on the board, a chime when something new shows up. */
public final class ClientQuestBoards {
    private static int accept, claim, choices;
    private static Object connection;
    private static final List<BlockPos> NEARBY = new ArrayList<>();
    private static int ticks;
    private ClientQuestBoards() { }

    public static int accept() { connected(); return accept; }
    public static int claim() { connected(); return claim; }
    public static int choices() { connected(); return choices; }
    private static void connected() {
        Object next = Minecraft.getInstance().getConnection();
        if (connection != next) { connection = next; accept = claim = choices = 0; NEARBY.clear(); }
    }

    public static void receive(QuestBoardStatusPayload status) {
        connected();
        boolean news = status.accept() > accept || status.claim() > claim || status.choices() > choices;
        accept = status.accept(); claim = status.claim(); choices = status.choices();
        Minecraft mc = Minecraft.getInstance();
        if (news && mc.level != null && mc.player != null && CodexClientSettings.sounds) {
            BlockPos board = nearest(mc);
            if (board != null) {
                mc.level.playLocalSound(board.getX() + 0.5, board.getY() + 0.6, board.getZ() + 0.5, net.vg.codex.CodexSoundEvents.BOARD_NOTICE, SoundSource.BLOCKS, 1F, 1F, false);
                mc.level.playLocalSound(board.getX() + 0.5, board.getY() + 0.6, board.getZ() + 0.5, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1F, 1.2F, false);
            }
        }
    }

    private static BlockPos nearest(Minecraft mc) {
        BlockPos best = null; double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : NEARBY) {
            double d = pos.distSqr(mc.player.blockPosition());
            if (d < bestDistance) { best = pos; bestDistance = d; }
        }
        return best;
    }

    public static void tick(Minecraft mc) {
        connected();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        if (++ticks % 10 == 0) {
            NEARBY.clear();
            BlockPos center = mc.player.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -4, -8), center.offset(8, 4, 8)))
                if (mc.level.getBlockState(pos).getBlock() instanceof QuestBoardBlock) NEARBY.add(pos.immutable());
        }
        if (!CodexClientSettings.animations || accept + claim + choices == 0 || NEARBY.isEmpty() || ticks % 4 != 0) return;
        var random = mc.level.getRandom();
        for (BlockPos pos : NEARBY) {
            var state = mc.level.getBlockState(pos);
            if (!(state.getBlock() instanceof QuestBoardBlock) || random.nextInt(3) == 0) continue;
            Direction facing = state.getValue(QuestBoardBlock.FACING), side = facing.getClockWise();
            // A glint somewhere on the paper side of the board, just in front of it.
            double along = random.nextDouble() * 0.7 - 0.35, up = 0.25 + random.nextDouble() * 0.5, out = 0.12;
            double x = pos.getX() + 0.5 + facing.getStepX() * out + side.getStepX() * along;
            double y = pos.getY() + up;
            double z = pos.getZ() + 0.5 + facing.getStepZ() * out + side.getStepZ() * along;
            mc.level.addParticle(claim > 0 ? ParticleTypes.WAX_ON : ParticleTypes.GLOW, x, y, z, facing.getStepX() * 0.01, 0.015, facing.getStepZ() * 0.01);
        }
    }
}
