package net.vg.codex.client.compat.rei;

import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.world.item.ItemStack;

/**
 * REI only reads its recipe/usage keys on screens that carry its item list. The quest book has no room for
 * that list, so the book asks REI itself. Only touched when REI is loaded. The key bindings are read by
 * reflection because their type comes from Cloth Config, which Codex does not compile against.
 */
public final class ReiKeys {
    private ReiKeys() { }

    /** The scancode only matters for keys GLFW has no code for; 0 is fine for the usual letter keys. */
    public static boolean press(int key, int scancode, ItemStack item) {
        if (item.isEmpty()) return false;
        try {
            Class<?> config = Class.forName("me.shedaniel.rei.api.client.config.ConfigObject");
            Object instance = config.getMethod("getInstance").invoke(null);
            boolean recipe = matches(config.getMethod("getRecipeKeybind").invoke(instance), key, scancode);
            boolean usage = !recipe && matches(config.getMethod("getUsageKeybind").invoke(instance), key, scancode);
            if (!recipe && !usage) return false;
            ViewSearchBuilder search = ViewSearchBuilder.builder();
            if (recipe) search.addRecipesFor(EntryStacks.of(item)); else search.addUsagesFor(EntryStacks.of(item));
            search.open();
            return true;
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    private static boolean matches(Object keyCode, int key, int scancode) throws ReflectiveOperationException {
        return (boolean) keyCode.getClass().getMethod("matchesKey", int.class, int.class).invoke(keyCode, key, scancode);
    }
}
