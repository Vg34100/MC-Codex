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
        ModMain.init();
    }
}
