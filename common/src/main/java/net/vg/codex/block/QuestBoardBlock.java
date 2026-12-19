package net.vg.codex.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.InteractionResult;
//? if <1.21 {
/*import net.minecraft.world.InteractionHand;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A wooden board with pinned notes. Right-click opens the quest book. */
public final class QuestBoardBlock extends Block {
    public static final ResourceKey<Block> KEY = ResourceKey.create(Registries.BLOCK, Identifier.parse("codex:quest_board"));
    public static final EnumProperty<Direction> FACING = (EnumProperty<Direction>) (Object) BlockStateProperties.HORIZONTAL_FACING;
    public static Block BLOCK;
    /** Set by the client; opens the quest screen. */
    public static Runnable openClient = () -> {};

    private static final VoxelShape NORTH_SOUTH = Shapes.or(
            Block.box(0, 15, 6, 16, 16.5, 10), Block.box(1, 0, 7, 3, 15, 9), Block.box(13, 0, 7, 15, 15, 9), Block.box(3, 3, 7, 13, 12, 9.2));
    private static final VoxelShape EAST_WEST = Shapes.or(
            Block.box(6, 15, 0, 10, 16.5, 16), Block.box(7, 0, 1, 9, 15, 3), Block.box(7, 0, 13, 9, 15, 15), Block.box(6.8, 3, 3, 9, 12, 13));

    public QuestBoardBlock() {
        super(BlockBehaviour.Properties.of().setId(KEY).mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return facing == Direction.NORTH || facing == Direction.SOUTH ? NORTH_SOUTH : EAST_WEST;
    }

    //? if <1.21 {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return open(level);
    }
    *///?} else {
    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return open(level);
    }
    //?}

    private static InteractionResult open(Level level) {
        if (level.isClientSide()) openClient.run();
        return InteractionResult.SUCCESS;
    }
}
