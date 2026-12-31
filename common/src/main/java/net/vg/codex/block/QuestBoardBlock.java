package net.vg.codex.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
//? if <1.21 {
/*import net.minecraft.world.InteractionHand;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
//? if >=26.1 {
import net.minecraft.world.level.ScheduledTickAccess;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.HashMap;
import java.util.Map;

/**
 * A wooden board with pinned notes. Right-click opens the quest book.
 * Boards facing the same way join up: side by side they share one roof and lose the inner posts,
 * stacked they become one tall board.
 */
public final class QuestBoardBlock extends Block {
    public static final ResourceKey<Block> KEY = ResourceKey.create(Registries.BLOCK, Identifier.parse("codex:quest_board"));
    public static final EnumProperty<Direction> FACING = (EnumProperty<Direction>) (Object) BlockStateProperties.HORIZONTAL_FACING;
    /** Left and right are the board's own sides (model west and east when it faces south). */
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    /** Which set of pinned notes this block shows. A lone board shows set 0; joined boards pick from their position so neighbours differ. */
    public static final IntegerProperty NOTES = IntegerProperty.create("notes", 0, 3);
    public static Block BLOCK;
    /** Set by the client; opens the quest screen. */
    public static Runnable openClient = () -> {};

    private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

    public QuestBoardBlock() {
        super(BlockBehaviour.Properties.of().setId(KEY).mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH)
                .setValue(LEFT, false).setValue(RIGHT, false).setValue(UP, false).setValue(DOWN, false).setValue(NOTES, 0));
        for (BlockState state : stateDefinition.getPossibleStates()) shapes.put(state, buildShape(state));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, LEFT, RIGHT, UP, DOWN, NOTES); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        return connect(state, context.getLevel(), context.getClickedPos());
    }

    //? if <26.1 {
    /*@Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return connect(state, level, pos);
    }
    *///?} else {
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        return connect(state, level, pos);
    }
    //?}

    /** Structures (villages) rotate and mirror their pieces; the board has to turn with them. */
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) return state;
        // A mirror image swaps which side is left and which is right.
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING))).setValue(LEFT, state.getValue(RIGHT)).setValue(RIGHT, state.getValue(LEFT));
    }

    private static BlockState connect(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        boolean left = joins(level, pos.relative(facing.getClockWise()), facing), right = joins(level, pos.relative(facing.getCounterClockWise()), facing);
        boolean up = joins(level, pos.above(), facing), down = joins(level, pos.below(), facing);
        // Along the board, then two steps per row: side and stacked neighbours never share a set.
        int along = facing.getAxis() == Direction.Axis.Z ? pos.getX() : pos.getZ();
        int notes = left || right || up || down ? Math.floorMod(along + 2 * pos.getY(), 4) : 0;
        return state.setValue(LEFT, left).setValue(RIGHT, right).setValue(UP, up).setValue(DOWN, down).setValue(NOTES, notes);
    }

    private static boolean joins(BlockGetter level, BlockPos pos, Direction facing) {
        BlockState other = level.getBlockState(pos);
        return other.getBlock() instanceof QuestBoardBlock && other.getValue(FACING) == facing;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.getOrDefault(state, Shapes.block());
    }

    /** Same pieces as the multipart model, in south-facing coordinates, turned to face the right way. */
    private static VoxelShape buildShape(BlockState state) {
        boolean left = state.getValue(LEFT), right = state.getValue(RIGHT), up = state.getValue(UP), down = state.getValue(DOWN);
        Direction facing = state.getValue(FACING);
        double top = up ? 16 : 12, bottom = down ? 0 : 3, postTop = up ? 16 : 15;
        VoxelShape shape = box(facing, left ? 0 : 3, bottom, 7, right ? 16 : 13, top, 9.2);
        if (!left) shape = Shapes.or(shape, box(facing, 1, 0, 7, 3, postTop, 9));
        if (!right) shape = Shapes.or(shape, box(facing, 13, 0, 7, 15, postTop, 9));
        if (!up) shape = Shapes.or(shape, box(facing, 0, 15, 6, 16, 16, 10));
        return shape;
    }

    private static VoxelShape box(Direction facing, double x0, double y0, double z0, double x1, double y1, double z1) {
        return switch (facing) {
            case WEST -> Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
            case NORTH -> Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case EAST -> Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            default -> Block.box(x0, y0, z0, x1, y1, z1);
        };
    }

    //? if <1.21 {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return open(level, pos);
    }
    *///?} else {
    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return open(level, pos);
    }
    //?}

    private static InteractionResult open(Level level, BlockPos pos) {
        if (level.isClientSide()) openClient.run();
        else level.playSound(null, pos, net.vg.codex.CodexSoundEvents.BOARD_USE, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1F);
        return InteractionResult.SUCCESS;
    }
}
