package net.vg.codex.client.compat.rei;

import dev.architectury.event.CompoundEventResult;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.vg.codex.client.advancements.CodexAdvancementsScreen;

/**
 * REI: recipe/usage keys work on items shown in the quest book, like JEI. Discovered by REI only:
 * the rei_client entrypoint on Fabric, an annotated subclass in the Forge/NeoForge source tree.
 */
public class CodexReiPlugin implements REIClientPlugin {
    @Override
    public void registerScreens(ScreenRegistry registry) {
        registry.registerFocusedStack((screen, mouse) -> {
            if (screen instanceof CodexAdvancementsScreen codex) {
                var hit = codex.hoverIngredientAt(mouse.x, mouse.y);
                if (hit != null && !hit.item().isEmpty()) return CompoundEventResult.<EntryStack<?>>interruptTrue(EntryStacks.of(hit.item()));
            }
            return CompoundEventResult.pass();
        });
    }
}
