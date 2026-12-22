package arcaneresearch.common.blocks.misc;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectContainer;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.api.aspects.IEssentiaTransport;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.common.tiles.essentia.TileJarFillable;
import arcaneresearch.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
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
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public final class Funnel {
    public static final Identifier FUNNEL = id("essentia_funnel");

    private static BlockEntityType<FunnelBlockEntity> entityType;
    private static Block funnelBlock;

    private Funnel() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void registerBlock(net.neoforged.neoforge.registries.DeferredRegister<Block> blocks) {
        RegistrationId.register(blocks, FUNNEL.getPath(), () -> {
            funnelBlock = new FunnelBlock(RegistrationId.block(BlockBehaviour.Properties.of())
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.0F, 8.0F)
                    .sound(BlockSoundSets.STONE)
                    .requiresCorrectToolForDrops()
                    .noOcclusion());
            return funnelBlock;
        });
    }

    public static void registerBlockItem(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, FUNNEL.getPath(), () -> new BlockItem(funnelBlock, RegistrationId.item(new Item.Properties())));
    }

    public static BlockEntityType<FunnelBlockEntity> createBlockEntityType() {
        entityType = new BlockEntityType<>(FunnelBlockEntity::new, java.util.Set.of(funnelBlock));
        return entityType;
    }

    private static boolean isJar(ItemStack stack) {
        return stack.getItem() instanceof arcaneresearch.common.blocks.essentia.BlockJarItem;
    }

    private static AspectList contents(ItemStack stack) {
        if (stack.isEmpty() || !isJar(stack) || !(stack.getItem() instanceof IEssentiaContainerItem container)) {
            return null;
        }
        return container.getAspects(stack);
    }

    public static final class FunnelBlock extends Block implements EntityBlock {
        private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);

        public FunnelBlock(Properties properties) {
            super(properties.noOcclusion());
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
            if (level.isClientSide() || type != entityType) {
                return null;
            }
            return (tickLevel, tickPos, tickState, entity) ->
                    FunnelBlockEntity.tick(tickLevel, tickPos, tickState, (FunnelBlockEntity) entity);
        }

        @Override
        public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!(level.getBlockEntity(pos) instanceof FunnelBlockEntity holder)) {
                return InteractionResult.PASS;
            }
            ItemStack stack = player.getItemInHand(hand);
            if (!holder.isEmpty()) {
                if (!level.isClientSide()) {
                    take(level, player, holder);
                }
                return InteractionResult.SUCCESS;
            }
            if (!stack.isEmpty() && holder.accepts(stack)) {
                if (!level.isClientSide()) {
                    holder.setItem(0, stack.copyWithCount(1));
                    stack.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        private static void take(Level level, Player player, FunnelBlockEntity holder) {
            ItemStack taken = holder.removeTheItem();
            PlayerItemHelper.give(player, taken);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            if (level.getBlockEntity(pos) instanceof FunnelBlockEntity holder && !holder.isEmpty()) {
                return Shapes.block();
            }
            return SHAPE;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                            CollisionContext context) {
            if (level.getBlockEntity(pos) instanceof FunnelBlockEntity holder && !holder.isEmpty()) {
                return Shapes.block();
            }
            return SHAPE;
        }

        @Override
        public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return level.getBlockState(pos.below()).is(Blocks.HOPPER);
        }

        @Override
        public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighbor, net.minecraft.util.RandomSource random) {
            if (direction == Direction.DOWN && !canSurvive(state, level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
        }
    }

    public static final class FunnelBlockEntity extends TileArcaneresearch
            implements WorldlyContainer, Clearable, IAspectContainer {
        private static final int[] SLOTS = {0};
        private static final int[] NO_SLOTS = {};

        private ItemStack item = ItemStack.EMPTY;

        public FunnelBlockEntity(BlockPos pos, BlockState state) {
            super(entityType, pos, state);
        }

        public static void tick(Level level, BlockPos pos, BlockState state, FunnelBlockEntity funnel) {
            if (!level.isClientSide()) {
                funnel.transfer(level, pos);
            }
        }

        public boolean accepts(ItemStack stack) {
            AspectList aspects = contents(stack);
            return aspects != null && aspects.size() > 0;
        }

        protected boolean exposesSlot(Direction face) {
            return face != Direction.DOWN;
        }

        private void transfer(Level level, BlockPos pos) {
            if (item.isEmpty() || !isJar(item)) {
                return;
            }
            AspectList aspects = contents(item);
            if (aspects == null || aspects.size() != 1) {
                return;
            }
            Aspect aspect = aspects.getAspects()[0];

            BlockEntity hopper = level.getBlockEntity(pos.below());
            if (!(hopper instanceof HopperBlockEntity)) {
                return;
            }
            Direction facing = hopper.getBlockState().getValue(HopperBlock.FACING);
            BlockPos targetPos = pos.below().relative(facing);
            Direction targetFace = facing.getOpposite();
            BlockEntity target = level.getBlockEntity(targetPos);
            if (target == null) {
                return;
            }

            int inserted;
            if (target instanceof TileJarFillable jar) {
                if (!jar.doesContainerAccept(aspect)) {
                    return;
                }
                inserted = jar.addToContainer(aspect, 1) == 0 ? 1 : 0;
            } else if (target instanceof IEssentiaTransport transport
                    && transport.canInputFrom(targetFace)) {
                inserted = transport.addEssentia(aspect, 1, targetFace);
            } else if (target instanceof IEssentiaTransport transport
                    && transport.canInputFrom(Direction.UP)) {
                inserted = transport.addEssentia(aspect, 1, Direction.UP);
            } else {
                return;
            }
            if (inserted <= 0) {
                return;
            }

            AspectList remaining = aspects.remove(aspect, 1);
            if (item.getItem() instanceof IEssentiaContainerItem container) {
                container.setAspects(item, remaining.size() == 0 ? new AspectList() : remaining);
            }
            setChanged();
            sync();
        }

        public ItemStack removeTheItem() {
            ItemStack result = item;
            item = ItemStack.EMPTY;
            sync();
            return result;
        }

        public ItemStack getTheItem() {
            return item;
        }

        @Override
        public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            super.preRemoveSideEffects(pos, state);
            if (!item.isEmpty() && level != null) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        removeTheItem());
            }
        }

        private void sync() {
            CompoundTag nbt = new CompoundTag();
            writeSyncNBT(nbt);
            markDirtyAndSync();
            sendMessageToClients(nbt);
        }

        @Override
        protected void writeSyncNBT(CompoundTag tag) {
            if (!item.isEmpty()) {
                tag.store("Item", ItemStack.CODEC, item);
            }
        }

        @Override
        protected void readSyncNBT(CompoundTag tag) {
            item = tag.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        }

        @Override
        public void messageFromServer(CompoundTag nbt) {
            readSyncNBT(nbt);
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
        public AspectList getAspects() {
            AspectList aspects = contents(item);
            return aspects == null ? new AspectList() : aspects;
        }

        @Override
        public void setAspects(AspectList aspects) {
            if (item.getItem() instanceof IEssentiaContainerItem container) {
                container.setAspects(item, aspects);
                sync();
            }
        }

        @Override
        public boolean doesContainerAccept(Aspect aspect) {
            return false;
        }

        @Override
        public int addToContainer(Aspect aspect, int amount) {
            return amount;
        }

        @Override
        public boolean takeFromContainer(Aspect aspect, int amount) {
            return false;
        }

        /**
         * @deprecated use the per-aspect overload {@link #takeFromContainer(Aspect, int)};
         *             no equivalent single call exists.
         */
        @Override
        @Deprecated
        public boolean takeFromContainer(AspectList aspects) {
            return false;
        }

        @Override
        public boolean doesContainerContainAmount(Aspect aspect, int amount) {
            return false;
        }

        /**
         * @deprecated use {@link #doesContainerContainAmount(Aspect, int)} per aspect;
         *             no equivalent single call exists.
         */
        @Override
        @Deprecated
        public boolean doesContainerContain(AspectList aspects) {
            return false;
        }

        @Override
        public int containerContains(Aspect aspect) {
            return 0;
        }

    }
}
