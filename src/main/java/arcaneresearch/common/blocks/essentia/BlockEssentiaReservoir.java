package arcaneresearch.common.blocks.essentia;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.items.ItemEssentiaContainer;
import arcaneresearch.common.items.consumables.ItemPhial;
import arcaneresearch.common.lib.utils.CreativeHelper;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.common.tiles.essentia.TileEssentiaReservoir;
import arcaneresearch.init.ModBlockEntities;
import javax.annotation.Nullable;
public class BlockEssentiaReservoir extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
    public BlockEssentiaReservoir() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.METAL)
                .strength(2.0f)
                .sound(BlockSoundSets.METAL)
                .noOcclusion());
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    @Override
    public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileEssentiaReservoir reservoir) {
            ItemStack heldStack = player.getItemInHand(hand);
            if (heldStack.getItem() instanceof ItemEssentiaContainer containerItem) {
                AspectList aspects = reservoir.getAspects();
                if (aspects != null && aspects.size() > 0) {
                    Aspect aspect = aspects.getAspects()[0];
                    int amount = aspects.getAmount(aspect);
                    if (amount > 0) {
                        AspectList heldAspects = containerItem.getAspects(heldStack);
                        if (heldAspects != null && heldAspects.size() > 0) {

                            if (!aspect.equals(heldAspects.getAspects()[0])) {
                                return InteractionResult.CONSUME;
                            }
                            int room = containerItem.getCapacity() - containerItem.getAmount(heldStack);
                            int filled = reservoir.addToContainer(aspect, room);
                            if (filled > 0) {
                                containerItem.setAspects(heldStack, new AspectList().add(aspect,
                                        containerItem.getAmount(heldStack) + filled));
                                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.25f, 1.0f);
                            }
                        } else {
                            int drained = Math.min(amount, containerItem.getCapacity());
                            if (reservoir.takeFromContainer(aspect, drained)) {
                                CreativeHelper.consumeOne(player, heldStack);
                                PlayerItemHelper.give(player, ItemPhial.makePhial(aspect, drained));
                                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.25f, 1.0f);
                            }
                        }
                        reservoir.markDirtyAndSync();
                    }
                } else {
                    if (player.getItemInHand(hand).getItem() instanceof ItemEssentiaContainer) {
                        player.sendOverlayMessage(
                                net.minecraft.network.chat.Component.literal("Reservoir is empty"));
                    }
                }
            } else if (heldStack.getItem() == Items.BOOK || heldStack.getItem() == Items.WRITABLE_BOOK || heldStack.getItem() == Items.WRITTEN_BOOK) {
                Aspect aspect = reservoir.getAspect();
                if (aspect != null) {
                    reservoir.setAspectFilter(aspect);
                    player.sendOverlayMessage(
                            net.minecraft.network.chat.Component.literal("Label set to: " + aspect.getName()));
                } else {
                    player.sendOverlayMessage(
                            net.minecraft.network.chat.Component.literal("No aspect to label"));
                }
            }
        }
        return InteractionResult.CONSUME;
    }
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
        if (!state.is(level.getBlockState(pos).getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileEssentiaReservoir reservoir && reservoir.getAmount() > 0) {
                Aspect aspect = reservoir.getAspect();
                if (aspect != null) {
                    for (int i = 0; i < 10; i++) {
                        level.addParticle(ParticleTypes.SOUL,
                                pos.getX() + level.getRandom().nextDouble(),
                                pos.getY() + level.getRandom().nextDouble(),
                                pos.getZ() + level.getRandom().nextDouble(),
                                (aspect == Aspect.FLUX) ? 1.0 : 0.0,
                                level.getRandom().nextDouble() * 0.1,
                                0.0);
                    }
                }
            }
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        }
    }
    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }
    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileEssentiaReservoir reservoir) {
            return (int) (reservoir.getFillPercent() * 15);
        }
        return 0;
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEssentiaReservoir(pos, state);
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return type == ModBlockEntities.ESSENTIA_RESERVOIR.get() ?
                (lvl, pos, st, te) -> TileEssentiaReservoir.serverTick(lvl, pos, st, (TileEssentiaReservoir) te) : null;
    }
}
