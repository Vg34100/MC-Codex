package net.vg.codex.playtest;

import net.minecraft.server.level.ServerPlayer;

/** Server-side playtest helpers. Test-only; never ship in the release jar. */
public final class CodexServerHooks {
    private CodexServerHooks() { }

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

    /** Fails the run if the quest (advancement) is already done. */
    public static void notDone(ServerPlayer p, String args) throws Exception {
        try { done(p, args); }
        catch (IllegalStateException expected) { net.vg.playtest.Playtest.note("quest not done yet: " + args.trim()); return; }
        throw new IllegalStateException("quest already done: " + args);
    }

    /** Fails the run unless the quest (advancement) is done. */
    public static void done(ServerPlayer p, String args) throws Exception {
        Object id = id(args.trim());
        Object manager = p.level().getServer().getAdvancements(), holder;
        try { holder = manager.getClass().getMethod("get", id.getClass()).invoke(manager, id); }
        catch (NoSuchMethodException e) { holder = manager.getClass().getMethod("getAdvancement", id.getClass()).invoke(manager, id); } // 1.20.1
        if (holder == null) throw new IllegalStateException("missing quest " + args);
        Object progress = null;
        for (var m : p.getAdvancements().getClass().getMethods())
            if (m.getName().equals("getOrStartProgress") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(holder)) progress = m.invoke(p.getAdvancements(), holder);
        if (progress == null || !(boolean) progress.getClass().getMethod("isDone").invoke(progress)) throw new IllegalStateException("quest not done: " + args);
        net.vg.playtest.Playtest.note("quest done: " + args.trim());
    }

    private static Object id(String text) throws Exception {
        Class<?> c;
        try { c = Class.forName("net.minecraft.resources.Identifier"); }
        catch (ClassNotFoundException e) { c = Class.forName("net.minecraft.resources.ResourceLocation"); }
        try { return c.getMethod("parse", String.class).invoke(null, text); }
        catch (NoSuchMethodException e) { return c.getConstructor(String.class).newInstance(text); } // 1.20.1: no parse()
    }
}
