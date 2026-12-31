package net.vg.codex.fabric.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.vg.codex.client.advancements.CodexSettingsScreen;

/** Mod Menu "Configure" button: the same Codex settings screen as the quest book's UI button. */
public final class CodexModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CodexSettingsScreen::new;
    }
}
