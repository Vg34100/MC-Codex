package net.vg.codex.mixin;

import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import net.vg.codex.advancement.TabVisibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.function.Predicate;

/** Applies each tab's visibility mode. Vanilla-mode tabs run vanilla's code untouched. */
@Mixin(AdvancementVisibilityEvaluator.class)
abstract class TabVisibilityMixin {
    //? if <1.21 {
    /*@Inject(method = "evaluateVisibility(Lnet/minecraft/advancements/Advancement;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)V", at = @At("HEAD"), cancellable = true)
    private static void codex$tabs(net.minecraft.advancements.Advancement root, Predicate<net.minecraft.advancements.Advancement> done, AdvancementVisibilityEvaluator.Output out, CallbackInfo ci) {
        if (TabVisibility.REENTRY.get()) return;
        TabVisibility.Mode mode = TabVisibility.mode(root.getId());
        if (mode == TabVisibility.Mode.VANILLA) return;
        ci.cancel();
        if (mode == TabVisibility.Mode.ALL) { codex$all(root, done, out); return; }
        TabVisibility.REENTRY.set(true);
        try { AdvancementVisibilityEvaluator.evaluateVisibility(root, a -> a == root || done.test(a), out); }
        finally { TabVisibility.REENTRY.set(false); }
    }
    private static void codex$all(net.minecraft.advancements.Advancement node, Predicate<net.minecraft.advancements.Advancement> done, AdvancementVisibilityEvaluator.Output out) {
        boolean hidden = node.getDisplay() != null && node.getDisplay().isHidden();
        out.accept(node, !hidden || done.test(node));
        for (net.minecraft.advancements.Advancement child : node.getChildren()) codex$all(child, done, out);
    }
    *///?} else {
    @Inject(method = "evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)V", at = @At("HEAD"), cancellable = true)
    private static void codex$tabs(net.minecraft.advancements.AdvancementNode root, Predicate<net.minecraft.advancements.AdvancementNode> done, AdvancementVisibilityEvaluator.Output out, CallbackInfo ci) {
        if (TabVisibility.REENTRY.get()) return;
        TabVisibility.Mode mode = TabVisibility.mode(root.holder().id());
        if (mode == TabVisibility.Mode.VANILLA) return;
        ci.cancel();
        if (mode == TabVisibility.Mode.ALL) { codex$all(root, done, out); return; }
        TabVisibility.REENTRY.set(true);
        try { AdvancementVisibilityEvaluator.evaluateVisibility(root, n -> n == root || done.test(n), out); }
        finally { TabVisibility.REENTRY.set(false); }
    }
    private static void codex$all(net.minecraft.advancements.AdvancementNode node, Predicate<net.minecraft.advancements.AdvancementNode> done, AdvancementVisibilityEvaluator.Output out) {
        boolean hidden = node.holder().value().display().map(display -> display.isHidden()).orElse(false);
        out.accept(node, !hidden || done.test(node));
        for (net.minecraft.advancements.AdvancementNode child : node.children()) codex$all(child, done, out);
    }
    //?}
}
