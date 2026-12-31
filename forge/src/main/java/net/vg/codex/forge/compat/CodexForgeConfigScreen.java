package net.vg.codex.forge.compat;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.vg.codex.client.advancements.CodexSettingsScreen;

/** Mods list "Config" button: the Codex settings screen. Client only. */
public final class CodexForgeConfigScreen {
    private CodexForgeConfigScreen() { }
    public static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new CodexSettingsScreen(parent)));
    }
}
