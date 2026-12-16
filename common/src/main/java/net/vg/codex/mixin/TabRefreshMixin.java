package net.vg.codex.mixin;

import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.vg.codex.advancement.TabVisibility;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla only re-checks a tab when progress changes in it, so an untouched tab would never appear.
 * Tabs that show early or show every quest are checked whenever a player's progress loads. */
@Mixin(PlayerAdvancements.class)
abstract class TabRefreshMixin {
    //? if <1.21 {
    /*@Shadow private void markForVisibilityUpdate(net.minecraft.advancements.Advancement advancement) { throw new AssertionError(); }
    @Inject(method = "load", at = @At("TAIL"))
    private void codex$showTabs(ServerAdvancementManager manager, CallbackInfo ci) {
        for (net.minecraft.advancements.Advancement advancement : manager.getAllAdvancements())
            if (advancement.getParent() == null && TabVisibility.mode(advancement.getId()) != TabVisibility.Mode.VANILLA) markForVisibilityUpdate(advancement);
    }
    *///?} else {
    @Shadow private void markForVisibilityUpdate(net.minecraft.advancements.AdvancementHolder holder) { throw new AssertionError(); }
    @Inject(method = "load", at = @At("TAIL"))
    private void codex$showTabs(ServerAdvancementManager manager, CallbackInfo ci) {
        for (net.minecraft.advancements.AdvancementNode root : manager.tree().roots())
            if (TabVisibility.mode(root.holder().id()) != TabVisibility.Mode.VANILLA) markForVisibilityUpdate(root.holder());
    }
    //?}
}
