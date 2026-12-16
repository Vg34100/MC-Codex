package net.vg.codex.playtest;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

/** Server-side playtest helpers. Test-only; never ship in the release jar. */
public final class CodexServerHooks {
    private CodexServerHooks() { }

    /** Breaks N stone blocks next to the player through the normal survival break path, so mined stats count. */
    public static void mineStone(ServerPlayer p, String args) {
        int count = Integer.parseInt(args.trim());
        BlockPos pos = p.blockPosition().offset(2, 0, 0);
        // Vanilla only counts a mined block when the right tool is in hand.
        var held = p.getMainHandItem().copy();
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_PICKAXE));
        for (int i = 0; i < count; i++) {
            p.level().setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
            if (!p.gameMode.destroyBlock(pos)) throw new IllegalStateException("could not break stone at " + pos);
        }
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
    }

    /** Fails the run unless the quest is done and every reward was claimed. Reflective so it runs on every version. */
    public static void claimed(ServerPlayer p, String args) throws Exception {
        Object id = id(args.trim());
        Object manager = p.level().getServer().getAdvancements(), holder;
        try { holder = manager.getClass().getMethod("get", id.getClass()).invoke(manager, id); }
        catch (NoSuchMethodException e) { holder = manager.getClass().getMethod("getAdvancement", id.getClass()).invoke(manager, id); } // 1.20.1
        if (holder == null) throw new IllegalStateException("missing quest " + args);
        Object progress = null;
        for (var m : p.getAdvancements().getClass().getMethods())
            if (m.getName().equals("getOrStartProgress") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(holder)) progress = m.invoke(p.getAdvancements(), holder);
        if (progress == null || !(boolean) progress.getClass().getMethod("isDone").invoke(progress)) throw new IllegalStateException("quest not done: " + args);
        boolean claimed = (boolean) Class.forName("net.vg.codex.advancement.QuestRuntime").getMethod("allClaimed", ServerPlayer.class, id.getClass()).invoke(null, p, id);
        if (!claimed) throw new IllegalStateException("rewards not claimed: " + args);
    }

    private static Object id(String text) throws Exception {
        Class<?> c;
        try { c = Class.forName("net.minecraft.resources.Identifier"); }
        catch (ClassNotFoundException e) { c = Class.forName("net.minecraft.resources.ResourceLocation"); }
        try { return c.getMethod("parse", String.class).invoke(null, text); }
        catch (NoSuchMethodException e) { return c.getConstructor(String.class).newInstance(text); } // 1.20.1: no parse()
    }
}
