package net.vg.codex.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <26.1 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A book you carry around; using it opens the quest screen, same as the Quest Board. */
public final class QuestBookItem extends Item {
    public static final ResourceKey<Item> KEY = ResourceKey.create(Registries.ITEM, Identifier.parse("codex:quest_book"));
    public static Item ITEM;
    public QuestBookItem() { super(new Item.Properties().setId(KEY).stacksTo(1)); }

    //? if <26.1 {
    /*@Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) QuestBoardBlock.openClient.run();
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
    *///?} else {
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) QuestBoardBlock.openClient.run();
        return InteractionResult.SUCCESS;
    }
    //?}
}
