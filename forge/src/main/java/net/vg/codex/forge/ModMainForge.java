package net.vg.codex.forge;

import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.vg.codex.ModMain;
import net.vg.codex.advancement.TreasureBagItem;

@Mod(ModMain.MOD_ID)
public final class ModMainForge {
    public ModMainForge() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        EventBuses.registerModEventBus(ModMain.MOD_ID, bus);
        var blocks = net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK, ModMain.MOD_ID);
        blocks.register("quest_board", () -> {
            var block = new net.vg.codex.block.QuestBoardBlock(); net.vg.codex.block.QuestBoardBlock.BLOCK = block; return block;
        });
        blocks.register(bus);
        var items = net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, ModMain.MOD_ID);
        items.register("treasure_bag", () -> {
            var item = new TreasureBagItem(); TreasureBagItem.ITEM = item; return item;
        });
        items.register("quest_board", () -> {
            var item = new net.vg.codex.block.QuestBoardItem(); net.vg.codex.block.QuestBoardItem.ITEM = item; return item;
        });
        items.register("quest_book", () -> {
            var item = new net.vg.codex.block.QuestBookItem(); net.vg.codex.block.QuestBookItem.ITEM = item; return item;
        });
        items.register(bus);
        var sounds = net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.SOUND_EVENT, ModMain.MOD_ID);
        net.vg.codex.CodexSoundEvents.ALL.forEach((path, event) -> sounds.register(path, () -> event));
        sounds.register(bus);
        bus.addListener((net.minecraftforge.event.BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(net.vg.codex.block.QuestBoardItem.ITEM);
            if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(net.vg.codex.block.QuestBookItem.ITEM);
        });
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) net.vg.codex.forge.compat.CodexForgeConfigScreen.register();
        ModMain.init();
    }
}
