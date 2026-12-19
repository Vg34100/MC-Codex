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
                String s = b.getMessage().getString().strip();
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

    private static Object field(Object target, String name) throws Exception {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try { var f = c.getDeclaredField(name); f.setAccessible(true); return f.get(target); } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object call(Object target, String name, Object... args) throws Exception {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass())
            for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name) && m.getParameterCount() == args.length) { m.setAccessible(true); return m.invoke(target, args); }
        throw new NoSuchMethodException(name);
    }

    /** Screen position of a quest's icon in the open book: {x, y} in GUI pixels. */
    private static int[] questAt(Screen screen, String quest) throws Exception {
        Object tab = field(screen, "selectedViewTab");
        Object widget = call(tab, "findById", id(quest));
        if (widget == null) throw new IllegalStateException("quest not on the open tab: " + quest);
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        float zoom = (float) field(screen, "zoom");
        int x = (int) call(tab, "widgetScreenX", widget, left + 9, zoom), y = (int) call(tab, "widgetScreenY", widget, top + 18, zoom);
        return new int[] {x, y};
    }

    private static void moveMouse(Minecraft mc, double guiX, double guiY) throws Exception {
        double scale = mc.getWindow().getGuiScale();
        Object mouse = mc.mouseHandler;
        for (String[] f : new String[][] {{"xpos", "" + guiX * scale}, {"ypos", "" + guiY * scale}}) {
            var field = mouse.getClass().getDeclaredField(f[0]); field.setAccessible(true); field.setDouble(mouse, Double.parseDouble(f[1]));
        }
    }

    /** Points the mouse at a quest in the open book so its tooltip shows: args = quest id. */
    public static void hover(Minecraft mc, String args) throws Exception {
        int[] at = questAt(Playtest.screen(mc), args.trim());
        moveMouse(mc, at[0] + 16, at[1] + 13);
        Playtest.note("hovering " + args.trim() + " at " + at[0] + "," + at[1]);
    }

    /** Clicks the first delivery item shown in the hovered quest's tooltip, like a player handing it in. */
    public static void clickTooltipItem(Minecraft mc, String args) throws Exception {
        Screen screen = Playtest.screen(mc);
        Object widget = field(screen, "lastHoveredWidget");
        if (widget == null) throw new IllegalStateException("no quest is hovered");
        int[] at = questAt(screen, call(call(call(widget, "node"), "holder"), "id").toString());
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        int bottom = top + 18 + (int) call(screen, "contentHeight");
        for (int y = at[1] - 200; y < at[1] + 200; y += 2) for (int x = at[0] - 300; x < at[0] + 300; x += 2) {
            Object hit = call(widget, "submissionAt", mc.font, at[0], at[1], screen.width, bottom, x, y);
            if (hit == null) continue;
            Playtest.note("tooltip item at " + x + "," + y + ": " + hit);
            for (Method m : screen.getClass().getMethods()) {
                if (!m.getName().equals("mouseClicked")) continue;
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 3 && p[0] == double.class) { m.invoke(screen, (double) x, (double) y, 0); return; }
                if (p.length == 2 && p[1] == boolean.class) {
                    Class<?> info = Class.forName("net.minecraft.client.input.MouseButtonInfo");
                    Object event = p[0].getConstructor(double.class, double.class, info).newInstance((double) x, (double) y, info.getConstructor(int.class, int.class).newInstance(0, 0));
                    m.invoke(screen, event, false); return;
                }
            }
            throw new IllegalStateException("no mouseClicked to call");
        }
        throw new IllegalStateException("no delivery item in the hovered tooltip");
    }
    private static void clickAt(Screen screen, double x, double y, int button, boolean shift) throws Exception {
        for (Method m : screen.getClass().getMethods()) {
            if (!m.getName().equals("mouseClicked")) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 3 && p[0] == double.class) { m.invoke(screen, x, y, button); return; }
            if (p.length == 2 && p[1] == boolean.class) {
                Class<?> info = Class.forName("net.minecraft.client.input.MouseButtonInfo");
                Object event = p[0].getConstructor(double.class, double.class, info).newInstance(x, y, info.getConstructor(int.class, int.class).newInstance(button, shift ? 1 : 0));
                m.invoke(screen, event, false); return;
            }
        }
        throw new IllegalStateException("no mouseClicked to call");
    }

    /** Clicks the screen at GUI coords: args = x y [button] (0 left, 1 right). */
    public static void mouse(Minecraft mc, String args) throws Exception {
        String[] p = args.trim().split("\\s+");
        double x = Double.parseDouble(p[0]), y = Double.parseDouble(p[1]);
        moveMouse(mc, x, y);
        clickAt(Playtest.screen(mc), x, y, p.length > 2 ? Integer.parseInt(p[2]) : 0, false);
    }

    /** Right-clicks an empty spot of the editor canvas, offset from its top-left: args = dx dy. */
    public static void canvasRight(Minecraft mc, String args) throws Exception {
        Screen screen = Playtest.screen(mc);
        String[] p = args.trim().split("\\s+");
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        double x = left + 9 + Double.parseDouble(p[0]), y = top + 18 + Double.parseDouble(p[1]);
        moveMouse(mc, x, y);
        clickAt(screen, x, y, 1, false);
    }

    /** Clicks the "+" new-tab slot at the end of the tab row. */
    public static void addTab(Minecraft mc, String args) throws Exception {
        Screen screen = Playtest.screen(mc);
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        for (int x = left; x < left + 400; x += 4) {
            for (int dy : new int[] {-20, -16, -12, -8}) {
                Object before = field(screen, "creationMode");
                clickAt(screen, x, top + dy, 0, false);
                if (!field(screen, "creationMode").toString().equals(before.toString())) { Playtest.note("add tab at " + x + "," + (top + dy)); return; }
            }
        }
        throw new IllegalStateException("no + tab slot found");
    }

    /** Sets the Nth text box (0-based): args = N|text. */
    public static void typeN(Minecraft mc, String args) {
        String[] p = args.split("\\|", 2);
        int n = Integer.parseInt(p[0].trim()), i = 0;
        for (var c : Playtest.screen(mc).children()) if (c instanceof EditBox e) { if (i++ == n) { e.setValue(p[1]); return; } }
        throw new IllegalStateException("no text box " + n);
    }

    /** Logs every text box with its value. */
    public static void boxes(Minecraft mc, String args) {
        StringBuilder sb = new StringBuilder("boxes on " + Playtest.screen(mc).getClass().getSimpleName() + ": ");
        int i = 0;
        for (var c : Playtest.screen(mc).children()) if (c instanceof EditBox e) sb.append(i++).append("='").append(e.getValue()).append("' ");
        Playtest.note(sb.toString());
    }

    /** Finds Quest Boards near the player (e.g. in a /place'd village), logs them, and moves the player in front of the first. */
    public static boolean findBoards(Minecraft mc, String args) throws Exception {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        int radius = args.isBlank() ? 112 : Integer.parseInt(args.trim());
        return server.submit(() -> {
            var player = server.getPlayerList().getPlayer(id);
            var level = server.overworld();
            var origin = player.blockPosition();
            java.util.List<net.minecraft.core.BlockPos> found = new java.util.ArrayList<>();
            for (var pos : net.minecraft.core.BlockPos.betweenClosed(origin.offset(-radius, -40, -radius), origin.offset(radius, 40, radius))) {
                if (!level.isLoaded(pos)) continue;
                if (level.getBlockState(pos).getBlock() instanceof net.vg.codex.block.QuestBoardBlock) found.add(pos.immutable());
            }
            Playtest.note("quest boards found: " + found.size() + " " + found);
            if (found.isEmpty()) return false;
            var pos = found.get(0);
            for (var candidate : found) {
                var dir = level.getBlockState(candidate).getValue(net.vg.codex.block.QuestBoardBlock.FACING);
                boolean open = true;
                for (int step = 1; step <= 4; step++) for (int up = 0; up <= 1; up++)
                    if (!level.getBlockState(candidate.relative(dir, step).above(up)).isAir()) open = false;
                if (open) { pos = candidate; break; }
            }
            var facing = level.getBlockState(pos).getValue(net.vg.codex.block.QuestBoardBlock.FACING);
            var stand = pos.relative(facing, 4).relative(facing.getCounterClockWise(), 1);
            float yaw = facing.getOpposite().toYRot() - 12;
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    "tp " + player.getName().getString() + " " + (stand.getX() + 0.5) + " " + stand.getY() + " " + (stand.getZ() + 0.5) + " " + yaw + " 20");
            return true;
        }).get();
    }

    /** "tab item": true when that vanilla creative tab lists the item (open the creative inventory first). */
    public static boolean creativeHas(Minecraft mc, String args) {
        String[] a = args.trim().split(" ");
        boolean has = false;
        for (var tab : net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB) {
            if (!String.valueOf(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab)).equals(a[0])) continue;
            has = tab.getDisplayItems().stream().anyMatch(stack -> String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())).equals(a[1]));
        }
        Playtest.note(a[0] + " lists " + a[1] + ": " + has);
        return has;
    }
}
