package net.vg.codex.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.vg.playtest.Playtest;

import java.lang.reflect.Method;

/**
 * Client hooks for Codex's screens. They only find things (where a quest, tab or tooltip item is drawn) and read
 * state; the scenario clicks, presses and types with the harness's real input, so every click runs the same code
 * a player's does. Codex ids go through reflection so one source works on every version.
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

    /** Advancement id of a tree node: AdvancementNode.holder().id() on 1.20.2+, Advancement.getId() on 1.20.1. */
    private static Object nodeId(Object node) throws Exception {
        try { return call(call(node, "holder"), "id"); }
        catch (NoSuchMethodException legacy) { return call(node, "getId"); }
    }

    private static Screen book(Minecraft mc) throws Exception {
        Screen screen = Playtest.screen(mc);
        if (screen == null || !cls("CodexAdvancementsScreen").isInstance(screen)) throw new IllegalStateException("the quest book is not open: " + screen);
        return screen;
    }

    /** Top-left of a quest's icon in the open book: {x, y} in GUI pixels. */
    private static int[] questAt(Screen screen, String quest) throws Exception {
        Object tab = call(screen, "activeSelectedTab"); /* view or edit mode */
        if (tab == null) throw new IllegalStateException("no tab is open in the book");
        Object widget = call(tab, "findById", id(quest));
        if (widget == null) throw new IllegalStateException("quest not on the open tab: " + quest);
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        float zoom = (float) field(screen, "zoom");
        int x = (int) call(tab, "widgetScreenX", widget, left + 9, zoom), y = (int) call(tab, "widgetScreenY", widget, top + 18, zoom);
        return new int[] {x, y};
    }

    /** click/move @...#quest ID : the middle of a quest's icon in the open book (fails if it is scrolled out of view). */
    public static int[] quest(Minecraft mc, String args) throws Exception {
        Screen screen = book(mc);
        int[] at = questAt(screen, args.trim());
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        int cx = at[0] + 16, cy = at[1] + 13;
        int w = (int) call(screen, "contentWidth"), h = (int) call(screen, "contentHeight");
        if (cx < left + 9 || cx >= left + 9 + w || cy < top + 18 || cy >= top + 18 + h)
            throw new IllegalStateException("quest " + args.trim() + " is out of view at " + cx + "," + cy);
        return new int[] {cx, cy};
    }

    /** click @...#tab ROOT : the tab of that root in the book's tab row (edit mode includes the + slot; see #addTab). */
    public static int[] tab(Minecraft mc, String args) throws Exception {
        return tabSlot(mc, args.trim());
    }

    /** click @...#addTab : the "+" new-tab slot at the end of the tab row (edit mode). */
    public static int[] addTab(Minecraft mc, String args) throws Exception {
        return tabSlot(mc, null);
    }

    private static int[] tabSlot(Minecraft mc, String root) throws Exception {
        Screen screen = book(mc);
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        Class<?> tabClass = cls("CodexAdvancementTab");
        int tabWidth = tabClass.getField("TAB_WIDTH").getInt(null), tabHeight = tabClass.getField("TAB_HEIGHT").getInt(null), slotWidth = tabClass.getField("TAB_SLOT").getInt(null);
        java.util.List<?> row = (java.util.List<?>) call(screen, "buildTabRow", (int) call(screen, "windowWidth"));
        int x = left, y = top - tabHeight + 4;
        StringBuilder seen = new StringBuilder();
        for (Object slot : row) {
            Object tab = call(slot, "tab");
            boolean add = (boolean) call(slot, "isAdd");
            String name = tab == null ? (add ? "+" : "arrow") : String.valueOf(nodeId(call(tab, "getRootNode")));
            seen.append(name).append(' ');
            if (root == null ? add : name.equals(root)) return new int[] {x + tabWidth / 2, y + tabHeight / 2};
            x += slotWidth;
        }
        throw new IllegalStateException("no tab " + (root == null ? "+" : root) + " in the row: " + seen);
    }

    /** click @...#canvas DX DY : a spot of the book's canvas, offset from its top-left. */
    public static int[] canvas(Minecraft mc, String args) throws Exception {
        Screen screen = book(mc);
        String[] p = args.trim().split("\\s+");
        int left = (int) call(screen, "windowLeft"), top = (int) call(screen, "windowTop");
        return new int[] {left + 9 + Integer.parseInt(p[0]), top + 18 + Integer.parseInt(p[1])};
    }

    /** click @...#tooltipItem : the first delivery item in the hovered quest's tooltip (move onto the quest first). */
    public static int[] tooltipItem(Minecraft mc, String args) throws Exception {
        Screen screen = book(mc);
        Object widget = field(screen, "lastHoveredWidget");
        if (widget == null) throw new IllegalStateException("no quest is hovered");
        int[] at = questAt(screen, nodeId(call(widget, "node")).toString());
        int top = (int) call(screen, "windowTop");
        int bottom = top + 18 + (int) call(screen, "contentHeight");
        for (int y = at[1] - 200; y < at[1] + 200; y += 2) for (int x = at[0] - 300; x < at[0] + 300; x += 2) {
            Object hit = call(widget, "submissionAt", mc.font, at[0], at[1], screen.width, bottom, x, y);
            if (hit != null) { Playtest.note("tooltip item at " + x + "," + y + ": " + hit); return new int[] {x, y}; }
        }
        throw new IllegalStateException("no delivery item in the hovered quest's tooltip");
    }

    /** move @...#ingredient : an item in the hovered quest's tooltip that recipe viewers can look up (move onto the quest first). */
    public static int[] ingredient(Minecraft mc, String args) throws Exception {
        Screen screen = book(mc);
        for (int y = 0; y < screen.height; y += 2) for (int x = 0; x < screen.width; x += 2) {
            Object hit = call(screen, "hoverIngredientAt", (double) x, (double) y);
            if (hit != null && (args.isBlank() || hit.toString().contains(args.trim()))) { Playtest.note("ingredient at " + x + "," + y + ": " + hit); return new int[] {x + 8, y + 8}; }
        }
        throw new IllegalStateException("no item under any tooltip position");
    }

    /** expect ...#screenHas TEXT : the open screen's class name contains TEXT. */
    public static boolean screenHas(Minecraft mc, String args) {
        Screen screen = Playtest.screen(mc);
        String now = screen == null ? "none" : screen.getClass().getName();
        Playtest.note("screen " + now);
        return now.contains(args.trim());
    }

    /** expect ...#screenIs NAME : the open screen's class is NAME (simple name; "none" for no screen). */
    public static boolean screenIs(Minecraft mc, String args) {
        Screen screen = Playtest.screen(mc);
        String now = screen == null ? "none" : screen.getClass().getSimpleName();
        Playtest.note("screen " + now);
        return now.equals(args.trim());
    }

    /** expect ...#selectedTab ROOT : the book shows that root's tab. */
    public static boolean selectedTab(Minecraft mc, String args) throws Exception {
        Object tab = field(book(mc), "selectedViewTab");
        String now = tab == null ? "none" : String.valueOf(nodeId(call(tab, "getRootNode")));
        Playtest.note("book tab " + now);
        return now.equals(args.trim());
    }

    /** expect ...#editSelected ID : the editor has that quest selected. */
    public static boolean editSelected(Minecraft mc, String args) throws Exception {
        Object widget = field(book(mc), "selectedEditWidget");
        String now = widget == null ? "none" : String.valueOf(nodeId(call(widget, "node")));
        Playtest.note("editor selected " + now);
        return now.equals(args.trim());
    }

    /** expect ...#creating NONE|NEW_TAB|NEW_NODE : the editor's creation mode. */
    public static boolean creating(Minecraft mc, String args) throws Exception {
        String now = String.valueOf(field(book(mc), "creationMode"));
        Playtest.note("creation mode " + now);
        return now.equals(args.trim());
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
