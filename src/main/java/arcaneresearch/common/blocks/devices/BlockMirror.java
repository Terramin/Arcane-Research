package arcaneresearch.common.blocks.devices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import arcaneresearch.common.tiles.devices.TileMirror;
import arcaneresearch.common.tiles.devices.TileMirrorBase;
import arcaneresearch.common.tiles.devices.TileMirrorEssentia;
import arcaneresearch.init.ModBlockEntities;
import javax.annotation.Nullable;
/**
 * Блок зеркала (перенос предметов или эссенции). Хранит направление установки
 * и визуальное свойство {@code linked}; конкретный тайл создаётся по
 * {@link MirrorType}.
 */
public class BlockMirror extends Block implements EntityBlock {
    /** Направление, в которое смотрит зеркало (грань установки). */
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    /** Есть ли у зеркала действующая связь (влияет на свет и модель). */
    public static final BooleanProperty LINKED = BooleanProperty.create("linked");
    private static final VoxelShape SHAPE_NORTH = Block.box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0);
    private static final VoxelShape SHAPE_EAST = Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_WEST = Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_UP = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    private static final VoxelShape SHAPE_DOWN = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
    private final MirrorType mirrorType;

    /**
     * @param type тип зеркала (предметное или эссенции)
     */
    public BlockMirror(MirrorType type) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0f)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .lightLevel(state -> state.getValue(LINKED) ? 7 : 0));
        this.mirrorType = type;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(LINKED, false));
    }
    /** Блок зеркала переноса предметов. */
    public static BlockMirror createItem() {
        return new BlockMirror(MirrorType.ITEM);
    }

    /** Блок зеркала переноса эссенции. */
    public static BlockMirror createEssentia() {
        return new BlockMirror(MirrorType.ESSENTIA);
    }

    /** @return тип этого зеркала */
    public MirrorType getMirrorType() {
        return mirrorType;
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LINKED);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getClickedFace())
                .setValue(LINKED, false);
    }
    /** Зеркало держится только на твёрдой грани опоры позади себя. */
    @Override
    public boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            case UP -> SHAPE_UP;
            case DOWN -> SHAPE_DOWN;
        };
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
    /** Клик по зеркалу всегда поглощается, как в оригинале. */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    /**
     * Предметы, коснувшиеся зеркала, переносятся в парное зеркало.
     * Работает только на сервере и только для зеркала предметов.
     */
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && mirrorType == MirrorType.ITEM
                && entity instanceof ItemEntity itemEntity && !itemEntity.isRemoved()
                && itemEntity.getPortalCooldown() == 0) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileMirror mirror) {
                mirror.transport(itemEntity);
            }
        }
        super.entityInside(state, level, pos, entity);
    }
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        if (!level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing)) {
            level.destroyBlock(pos, true);
        }
    }
    /**
     * При разрушении связанное зеркало выпадает предметом с сохранёнными
     * координатами цели, а связь у цели снимается.
     */
    @Override
    public java.util.List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        ItemStack drop = new ItemStack(this);
        if (be instanceof TileMirrorBase mirror && mirror.linked) {
            mirror.writeLinkToStack(drop);
            mirror.invalidateLink();
        }
        return java.util.Collections.singletonList(drop);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return mirrorType == MirrorType.ESSENTIA
                ? new TileMirrorEssentia(pos, state)
                : new TileMirror(pos, state);
    }
    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        if (mirrorType == MirrorType.ESSENTIA && type == ModBlockEntities.MIRROR_ESSENTIA.get()) {
            return (lvl, p, st, be) -> TileMirrorEssentia.serverTick(lvl, p, st, (TileMirrorEssentia) be);
        }
        if (mirrorType == MirrorType.ITEM && type == ModBlockEntities.MIRROR_ITEM.get()) {
            return (lvl, p, st, be) -> TileMirror.serverTick(lvl, p, st, (TileMirror) be);
        }
        return null;
    }
    /** Тип зеркала: перенос предметов или эссенции. */
    public enum MirrorType {
        ITEM,
        ESSENTIA
    }
}
