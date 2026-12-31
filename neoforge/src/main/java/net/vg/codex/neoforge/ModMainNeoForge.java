package net.vg.codex.neoforge;

import net.vg.codex.ModMain;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(ModMain.MOD_ID)
public final class ModMainNeoForge {
    public ModMainNeoForge(IEventBus modEventBus, ModContainer modContainer, net.neoforged.api.distmarker.Dist dist) {
        if (dist == net.neoforged.api.distmarker.Dist.CLIENT) net.vg.codex.neoforge.compat.CodexNeoForgeConfigScreen.register(modContainer);
        var blocks = net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK, ModMain.MOD_ID);
        blocks.register("quest_board", () -> {
            var block = new net.vg.codex.block.QuestBoardBlock(); net.vg.codex.block.QuestBoardBlock.BLOCK = block; return block;
        });
        blocks.register(modEventBus);
        var items = net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, ModMain.MOD_ID);
        items.register("treasure_bag", () -> {
            var item = new net.vg.codex.advancement.TreasureBagItem(); net.vg.codex.advancement.TreasureBagItem.ITEM = item; return item;
        });
        items.register("quest_board", () -> {
            var item = new net.vg.codex.block.QuestBoardItem(); net.vg.codex.block.QuestBoardItem.ITEM = item; return item;
        });
        items.register("quest_book", () -> {
            var item = new net.vg.codex.block.QuestBookItem(); net.vg.codex.block.QuestBookItem.ITEM = item; return item;
        });
        items.register(modEventBus);
        var sounds = net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.SOUND_EVENT, ModMain.MOD_ID);
        net.vg.codex.CodexSoundEvents.ALL.forEach((path, event) -> sounds.register(path, () -> event));
        sounds.register(modEventBus);
        modEventBus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(net.vg.codex.block.QuestBoardItem.ITEM);
            if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(net.vg.codex.block.QuestBookItem.ITEM);
        });
        ModMain.init();
    }
}
