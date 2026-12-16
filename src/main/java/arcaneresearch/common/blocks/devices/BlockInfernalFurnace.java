package arcaneresearch.common.blocks.devices;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.common.lib.utils.CreativeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import arcaneresearch.common.tiles.devices.TileInfernalFurnace;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
public class BlockInfernalFurnace extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);
    public static boolean ignore = false;
    public BlockInfernalFurnace() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.NETHER)
                .strength(1.5f, 2.0f)
                .sound(BlockSoundSets.STONE)
                .lightLevel(state -> 13)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH));
    }
    public static void destroyFurnace(Level level, BlockPos pos, BlockState state, BlockPos startpos) {
        if (ignore || level.isClientSide()) {
            return;
        }
        ignore = true;
        try {
            for (int a = -1; a <= 1; ++a) {
                for (int b = -1; b <= 1; ++b) {
                    for (int c = -1; c <= 1; ++c) {
                        BlockPos p = pos.offset(a, b, c);
                        if (p.equals(startpos)) {
                            continue;
                        }
                        BlockState bs = level.getBlockState(p);
                        if (bs.is(ModBlocks.PLACEHOLDER_NETHERBRICK.get())) {
                            level.setBlock(p, Blocks.NETHER_BRICKS.defaultBlockState(), 3);
                        }
                        if (bs.is(ModBlocks.PLACEHOLDER_OBSIDIAN.get())) {
                            level.setBlock(p, Blocks.OBSIDIAN.defaultBlockState(), 3);
                        }
                    }
                }
            }
            Direction facing = state.hasProperty(FACING) ? state.getValue(FACING) : Direction.NORTH;
            BlockPos mouthPos = pos.relative(facing.getOpposite());
            if (level.isEmptyBlock(mouthPos)) {
                level.setBlock(mouthPos, Blocks.IRON_BARS.defaultBlockState(), 3);
            }
            level.setBlock(pos, Blocks.LAVA.defaultBlockState(), 3);
        } finally {
            ignore = false;
        }
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getPlayer() != null && context.getPlayer().isShiftKeyDown()
                ? context.getHorizontalDirection()
                : context.getHorizontalDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, facing);
    }
    @Override
    public BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rot) {
        return state;
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    @Override
    public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileInfernalFurnace furnace) {
            ItemStack heldItem = player.getItemInHand(hand);
            if (!heldItem.isEmpty()) {
                ItemStack remaining = furnace.addItemsToInventory(heldItem.copy());
                if (remaining.isEmpty() || remaining.getCount() < heldItem.getCount()) {
                    if (CreativeHelper.consumesItems(player)) {
                        heldItem.setCount(remaining.isEmpty() ? 0 : remaining.getCount());
                    }
                    return InteractionResult.CONSUME;
                }
            }
        }
        return InteractionResult.PASS;
    }
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return Collections.emptyList();
    }
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
        if (!state.is(level.getBlockState(pos).getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TileInfernalFurnace furnace) {
                for (int i = 0; i < furnace.getContainerSize(); i++) {
                    ItemStack stack = furnace.getItem(i);
                    if (!stack.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                    }
                }
            }
            if (level.getBlockState(pos).isAir()) {
                destroyFurnace(level, pos, state, pos);
            }
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        }
    }
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.1;
        double z = pos.getZ() + 0.5;
        Direction opposite = facing.getOpposite();
        double offsetX = opposite.getStepX() * 0.6;
        double offsetZ = opposite.getStepZ() * 0.6;
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.LARGE_SMOKE,
                    x + offsetX + (random.nextDouble() - 0.5) * 0.3,
                    y + 0.5 + random.nextDouble() * 0.3,
                    z + offsetZ + (random.nextDouble() - 0.5) * 0.3,
                    0, 0.02, 0);
        }
        if (random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.FLAME,
                    x + offsetX + (random.nextDouble() - 0.5) * 0.2,
                    y + 0.3 + random.nextDouble() * 0.2,
                    z + offsetZ + (random.nextDouble() - 0.5) * 0.2,
                    0, 0.01, 0);
        }
        if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.DRIPPING_LAVA,
                    x + (random.nextDouble() - 0.5) * 0.5,
                    y,
                    z + (random.nextDouble() - 0.5) * 0.5,
                    0, 0, 0);
        }
    }
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (entity.getX() < pos.getX() + 0.3) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0.0001, 0, 0));
        }
        if (entity.getX() > pos.getX() + 0.7) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(-0.0001, 0, 0));
        }
        if (entity.getZ() < pos.getZ() + 0.3) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0, 0, 0.0001));
        }
        if (entity.getZ() > pos.getZ() + 0.7) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0, 0, -0.0001));
        }
        if (!level.isClientSide() && entity.tickCount % 10 == 0) {
            if (entity instanceof ItemEntity itemEntity) {
                itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().x, 0.025, itemEntity.getDeltaMovement().z);
                if (itemEntity.onGround()) {
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be instanceof TileInfernalFurnace furnace) {
                        itemEntity.setItem(furnace.addItemsToInventory(itemEntity.getItem()));
                    }
                }
            } else if (entity instanceof LivingEntity living && !living.fireImmune()) {
                DamageSources sources = level.damageSources();
                entity.hurtOrSimulate(sources.lava(), 3.0F);
                entity.igniteForSeconds(10);
            }
        }
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileInfernalFurnace(pos, state);
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type == ModBlockEntities.INFERNAL_FURNACE.get()) {
            if (level.isClientSide()) {
                return null;
            } else {
                return (lvl, pos, st, be) -> TileInfernalFurnace.serverTick(lvl, pos, st, (TileInfernalFurnace) be);
            }
        }
        return null;
    }
}
