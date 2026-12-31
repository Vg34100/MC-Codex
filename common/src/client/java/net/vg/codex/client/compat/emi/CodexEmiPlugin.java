package net.vg.codex.client.compat.emi;

//? if <26.1 {
/*import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import net.vg.codex.client.advancements.CodexAdvancementsScreen;

/^* EMI: recipe/usage keys work on items shown in the quest book, like JEI. EMI has no release after 1.21.1. ^/
@EmiEntrypoint
public final class CodexEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.addStackProvider(CodexAdvancementsScreen.class, (screen, x, y) -> {
            var hit = screen.hoverIngredientAt(x, y);
            return hit == null || hit.item().isEmpty() ? EmiStackInteraction.EMPTY : new EmiStackInteraction(EmiStack.of(hit.item()));
        });
    }
}
*///?} else {
/** EMI has no release for this Minecraft version; nothing to register. */
public final class CodexEmiPlugin {
}
//?}
