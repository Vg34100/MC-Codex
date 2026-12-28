package net.vg.codex.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.vg.codex.block.QuestLectern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A quest book on a lectern opens the quest book instead of the vanilla book screen. */
@Mixin(LecternBlock.class)
abstract class LecternQuestBookMixin {
    @Inject(method = "openScreen", at = @At("HEAD"), cancellable = true)
    private void codex$openQuestBook(Level level, BlockPos pos, Player player, CallbackInfo ci) {
        if (QuestLectern.open(level, pos, player)) ci.cancel();
    }
}
