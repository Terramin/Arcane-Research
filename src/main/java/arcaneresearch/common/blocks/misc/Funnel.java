package arcaneresearch.common.blocks.misc;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.items.consumables.ItemPhial;
import arcaneresearch.common.tiles.essentia.TileJar;
import arcaneresearch.common.tiles.essentia.TileJarVoid;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/** Ported from FunnelFeature / FunnelBlock / FunnelBlockEntity (Essentia Funnel). */
public final class Funnel {
    public static final ResourceLocation FUNNEL = id("essentia_funnel");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private static BlockEntityType<FunnelBlockEntity> entityType;
    private static Block funnelBlock;

    private Funnel() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void registerBlock(net.minecraftforge.registries.DeferredRegister<Block> blocks) {
        blocks.register(FUNNEL.getPath(), () -> {
            funnelBlock = new FunnelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.0F, 8.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
                    .noOcclusion());
            return funnelBlock;
        });
    }

    public static void registerBlockItem(net.minecraftforge.registries.DeferredRegister<Item> items) {
        items.register(FUNNEL.getPath(), () -> new BlockItem(funnelBlock,
                new net.minecraft.world.item.Item.Properties()));
    }

    public static void registerBlockEntity(net.minecraftforge.registries.DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> entities) {
        entities.register(FUNNEL.getPath(), () -> {
            entityType = BlockEntityType.Builder.of(FunnelBlockEntity::new, funnelBlock).build(null);
            return entityType;
        });
    }

    public static final class FunnelBlock extends Block implements EntityBlock {
        private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);

        public FunnelBlock(Properties properties) {
            super(properties);
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new FunnelBlockEntity(pos, state);
        }

        @Nullable
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                     BlockEntityType<T> type) {
            if (level.isClientSide || type != entityType) {
                return null;
            }
            return (tickLevel, tickPos, tickState, entity) ->
                    FunnelBlockEntity.tick(tickLevel, tickPos, tickState, (FunnelBlockEntity) entity);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.getBlockEntity(pos) instanceof FunnelBlockEntity holder) {
                if (!holder.isEmpty()) {
                    if (!level.isClientSide) {
                        ItemStack taken = holder.removeTheItem();
                        if (!player.getInventory().add(taken)) {
                            player.drop(taken, false);
                        }
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
                if (!stack.isEmpty() && holder.accepts(stack)) {
                    if (!level.isClientSide) {
                        holder.setItem(0, stack.copyWithCount(1));
                        stack.shrink(1);
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
            return super.use(state, level, pos, player, hand, hit);
        }

        @Override
        public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
            if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FunnelBlockEntity holder) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        holder.removeTheItem());
            }
            super.onRemove(state, level, pos, newState, moved);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                            CollisionContext context) {
            return Shapes.block();
        }

        @Override
        public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return level.getBlockState(pos.below()).is(Blocks.HOPPER);
        }

        @Override
        public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                      LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
            if (direction == Direction.DOWN && !canSurvive(state, level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
        }
    }

    public static final class FunnelBlockEntity extends BlockEntity implements WorldlyContainer, Clearable {
        private static final int[] SLOTS = {0};
        private static final int[] NO_SLOTS = {};

        private ItemStack item = ItemStack.EMPTY;

        public FunnelBlockEntity(BlockPos pos, BlockState state) {
            super(entityType, pos, state);
        }

        public static void tick(Level level, BlockPos pos, BlockState state, FunnelBlockEntity funnel) {
            funnel.transfer(level, pos);
        }

        public boolean accepts(ItemStack stack) {
            return stack.getItem() instanceof ItemPhial phial && phial.isFilled();
        }

        protected boolean exposesSlot(Direction face) {
            return face != Direction.DOWN;
        }

        private void transfer(Level level, BlockPos pos) {
            if (!(item.getItem() instanceof ItemPhial phial)) {
                return;
            }
            AspectList aspects = phial.getAspects(item);
            if (aspects == null || aspects.size() != 1) {
                return;
            }
            Aspect aspect = aspects.getAspects()[0];
            BlockEntity hopper = level.getBlockEntity(pos.below());
            if (!(hopper instanceof HopperBlockEntity)) {
                return;
            }
            Direction facing = hopper.getBlockState().getValue(HopperBlock.FACING);
            BlockEntity destination = level.getBlockEntity(pos.below().relative(facing));
            if (!(destination instanceof TileJar jar)) {
                return;
            }
            boolean accepts = jar.getAmount() == 0
                    ? jar.doesContainerAccept(aspect)
                    : jar.containerContains(aspect) > 0
                    && (jar.getAmount() < TileJar.CAPACITY || jar instanceof TileJarVoid);
            if (!accepts || jar.addToContainer(aspect, 1) != 0) {
                return;
            }
            AspectList remaining = aspects.remove(aspect, 1);
            if (remaining.size() > 0) {
                phial.setAspects(item, remaining);
            } else {
                item = new ItemStack(ModItems.PHIAL_EMPTY.get());
            }
            setChanged();
        }

        public ItemStack removeTheItem() {
            ItemStack result = item;
            item = ItemStack.EMPTY;
            sync();
            return result;
        }

        private void sync() {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }

        @Override
        public int getContainerSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return item.isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            return slot == 0 ? item : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int count) {
            if (slot != 0) {
                return ItemStack.EMPTY;
            }
            ItemStack result = item.split(count);
            sync();
            return result;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return slot == 0 ? removeTheItem() : ItemStack.EMPTY;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot == 0) {
                item = stack;
                sync();
            }
        }

        @Override
        public void clearContent() {
            item = ItemStack.EMPTY;
            sync();
        }

        @Override
        public boolean stillValid(Player player) {
            return level != null && level.getBlockEntity(worldPosition) == this;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int[] getSlotsForFace(Direction face) {
            return exposesSlot(face) ? SLOTS : NO_SLOTS;
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction face) {
            return accepts(stack);
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction face) {
            return exposesSlot(face);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            if (!item.isEmpty()) {
                tag.put("Item", item.save(new CompoundTag()));
            }
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            item = ItemStack.of(tag.getCompound("Item"));
        }

        @Override
        public CompoundTag getUpdateTag() {
            CompoundTag tag = super.getUpdateTag();
            if (!item.isEmpty()) {
                tag.put("Item", item.save(new CompoundTag()));
            }
            return tag;
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }
}
