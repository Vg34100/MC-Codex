package net.vg.codex.fabric;

import net.vg.codex.ModMain;
import net.fabricmc.api.ModInitializer;

public final class ModMainFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        net.vg.codex.advancement.TreasureBagItem.ITEM = net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
            net.vg.codex.advancement.TreasureBagItem.KEY, new net.vg.codex.advancement.TreasureBagItem());
        net.vg.codex.block.QuestBoardBlock.BLOCK = net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.BLOCK,
            net.vg.codex.block.QuestBoardBlock.KEY, new net.vg.codex.block.QuestBoardBlock());
        net.vg.codex.block.QuestBoardItem.ITEM = net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
            net.vg.codex.block.QuestBoardItem.KEY, new net.vg.codex.block.QuestBoardItem());
        net.vg.codex.block.QuestBookItem.ITEM = net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
            net.vg.codex.block.QuestBookItem.KEY, new net.vg.codex.block.QuestBookItem());
        net.vg.codex.CodexSoundEvents.byId().forEach((id, event) -> net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT, id, event));
        //? if <26.1 {
        /*net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register(entries -> entries.accept(net.vg.codex.block.QuestBoardItem.ITEM));
        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(entries -> entries.accept(net.vg.codex.block.QuestBookItem.ITEM));
        *///?} else {
        net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register(output -> output.accept(net.vg.codex.block.QuestBoardItem.ITEM));
        net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(output -> output.accept(net.vg.codex.block.QuestBookItem.ITEM));
        //?}
        ModMain.init();
    }
}
