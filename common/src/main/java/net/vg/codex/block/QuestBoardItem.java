package net.vg.codex.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/** The placeable quest board item. */
public final class QuestBoardItem extends BlockItem {
    public static final ResourceKey<Item> KEY = ResourceKey.create(Registries.ITEM, Identifier.parse("codex:quest_board"));
    public static Item ITEM;
    public QuestBoardItem() { super(QuestBoardBlock.BLOCK, new Item.Properties().setId(KEY)); }
}
