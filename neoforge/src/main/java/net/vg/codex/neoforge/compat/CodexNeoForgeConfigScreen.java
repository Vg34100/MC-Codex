package net.vg.codex.neoforge.compat;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.vg.codex.client.advancements.CodexSettingsScreen;

/** Mods list "Config" button: the Codex settings screen. Client only. */
public final class CodexNeoForgeConfigScreen {
    private CodexNeoForgeConfigScreen() { }
    public static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new CodexSettingsScreen(parent));
    }
}
