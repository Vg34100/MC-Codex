package net.vg.codex.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.vg.playtest.Playtest;

import java.lang.reflect.Method;

/**
 * Client hooks that drive Codex's own screens through their widgets (no OS input), so a hidden game can film the quest
 * book, the RPG dialogue and the editor. Codex ids go through reflection so one source works on every version.
 */
public final class CodexHooks {
    private CodexHooks() {
    }

    private static Object id(String text) throws Exception {
        Class<?> c;
        try {
            c = Class.forName("net.minecraft.resources.Identifier");
        } catch (ClassNotFoundException e) {
            c = Class.forName("net.minecraft.resources.ResourceLocation");
        }
        try {
            return c.getMethod("parse", String.class).invoke(null, text);
        } catch (NoSuchMethodException e) {
            return c.getConstructor(String.class).newInstance(text); // 1.20.1: no parse()
        }
    }

    private static Class<?> idClass() throws Exception {
        return id("minecraft:a").getClass();
    }

    private static Class<?> cls(String name) throws Exception {
        return Class.forName("net.vg.codex.client.advancements." + name);
    }

    /** Opens the quest book on the tab of the given root, as the advancements key would. */
    public static void book(Minecraft mc, String args) throws Exception {
        Object root = id(args.trim());
        Object adv = mc.getConnection().getAdvancements();
        Screen screen = (Screen) cls("CodexAdvancementsScreen").getConstructors()[0].newInstance(adv, null);
        Playtest.setScreen(mc, screen);
        try {
            Method tree = null;
            for (String n : new String[] {"getTree", "tree"}) {
                try { tree = adv.getClass().getMethod(n); break; } catch (NoSuchMethodException ignored) { }
            }
            Object node = tree.invoke(adv);
            node = node.getClass().getMethod("get", idClass()).invoke(node, root);
            if (node != null) {
                Object holder = node.getClass().getMethod("holder").invoke(node);
                for (Method m : adv.getClass().getMethods()) {
                    if (m.getName().equals("setSelectedTab") && m.getParameterCount() == 2) m.invoke(adv, holder, true);
                }
            }
        } catch (Exception e) {
            Playtest.note("tab select skipped: " + e);
        }
        cls("ClientQuests").getMethod("view", idClass()).invoke(null, root);
        cls("ClientQuests").getMethod("watch", idClass()).invoke(null, root);
        Playtest.note("book open on " + args);
    }

    /** Opens a quest's dialogue: args = id|title|description. */
    public static void story(Minecraft mc, String args) throws Exception {
        String[] p = args.split("\\|", 3);
        Object qid = id(p[0].trim());
        cls("ClientQuests").getMethod("watch", idClass()).invoke(null, qid);
        Method open = cls("QuestDetailsScreen").getMethod("open", Screen.class, idClass(), Component.class, Component.class);
        Playtest.setScreen(mc, (Screen) open.invoke(null, Playtest.screen(mc), qid, Component.literal(p[1]), Component.literal(p[2])));
        Playtest.note("story " + p[0] + " -> " + Playtest.screen(mc).getClass().getSimpleName());
    }

    private static AbstractButton find(Minecraft mc, String text, boolean prefix) {
        for (var c : Playtest.screen(mc).children()) {
            if (c instanceof AbstractButton b) {
                String s = b.getMessage().getString();
                if (prefix ? s.startsWith(text) : s.equals(text)) return b;
            }
        }
        return null;
    }

    private static void press(AbstractButton b) throws Exception {
        for (Method m : b.getClass().getMethods()) {
            if (m.getName().equals("onPress") && m.getParameterCount() == 1) {
                Class<?> t = m.getParameterTypes()[0];
                Object event = Class.forName("net.minecraft.client.input.KeyEvent").getConstructor(int.class, int.class, int.class).newInstance(257, 0, 0);
                if (t.isInstance(event)) { m.invoke(b, event); return; }
            }
        }
        b.getClass().getMethod("onPress").invoke(b);
    }

    /** Presses the button with exactly this label. */
    public static void click(Minecraft mc, String args) throws Exception {
        AbstractButton b = find(mc, args.trim(), false);
        if (b == null) throw new IllegalStateException("no button '" + args + "' on " + Playtest.screen(mc).getClass().getSimpleName() + ": " + labels(mc));
        press(b);
    }

    /** Presses the first button whose label starts with this text. */
    public static void clickPrefix(Minecraft mc, String args) throws Exception {
        AbstractButton b = find(mc, args, false);
        if (b == null) b = find(mc, args, true);
        if (b == null) throw new IllegalStateException("no button starting '" + args + "': " + labels(mc));
        press(b);
    }

    /** Presses the button if it is there (Show Text / Continue while dialogue pages through). */
    public static void clickIf(Minecraft mc, String args) throws Exception {
        AbstractButton b = find(mc, args.trim(), false);
        if (b != null) press(b);
    }

    /** Types into the first text box. */
    public static void type(Minecraft mc, String args) {
        for (var c : Playtest.screen(mc).children()) if (c instanceof EditBox e) { e.setValue(args); return; }
    }

    /** Selects a quest in the open editor. */
    public static void select(Minecraft mc, String args) throws Exception {
        Class<?> c = cls("CodexAdvancementsScreen");
        Method m = c.getDeclaredMethod("selectEditNodeById", idClass());
        m.setAccessible(true);
        m.invoke(Playtest.screen(mc), id(args.trim()));
        for (String name : new String[] {"formAdvancementId", "criteriaEntriesSelection"}) {
            try {
                var f = c.getDeclaredField(name);
                f.setAccessible(true);
                f.set(Playtest.screen(mc), null);
            } catch (NoSuchFieldException ignored) {
            }
        }
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        for (Method i : c.getMethods()) {
            if (!i.getName().equals("init")) continue;
            if (i.getParameterCount() == 2) { i.invoke(Playtest.screen(mc), w, h); return; }
            if (i.getParameterCount() == 3 && i.getParameterTypes()[0] == Minecraft.class) { i.invoke(Playtest.screen(mc), mc, w, h); return; }
        }
    }

    /** Logs the current screen and its buttons. */
    public static void buttons(Minecraft mc, String args) {
        Playtest.note("screen " + (Playtest.screen(mc) == null ? "none" : Playtest.screen(mc).getClass().getSimpleName()) + ": " + labels(mc));
    }

    private static String labels(Minecraft mc) {
        if (Playtest.screen(mc) == null) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (var c : Playtest.screen(mc).children()) if (c instanceof AbstractButton b) sb.append(b.getMessage().getString()).append(" | ");
        return sb.append("]").toString();
    }
}
