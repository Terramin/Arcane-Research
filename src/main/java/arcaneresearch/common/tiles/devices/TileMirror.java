package arcaneresearch.common.tiles.devices;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;






public class TileMirror extends TileMirrorBase implements Container {

    private static final int INSTABILITY_THRESHOLD = 128;

    private final List<ItemStack> outputStacks = new ArrayList<>();






    public TileMirror(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }





    public TileMirror(BlockPos pos, BlockState state) {
        this(ModBlockEntities.MIRROR_ITEM.get(), pos, state);
    }









    public static void serverTick(Level level, BlockPos pos, BlockState state, TileMirror tile) {
        tile.ejectItems();
        tile.baseTick();
    }

    @Override
    protected boolean isSameMirror(@Nullable BlockEntity be) {
        return be instanceof TileMirror;
    }

    @Override
    protected int instabilityThreshold() {
        return INSTABILITY_THRESHOLD;
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        ListTag itemList = new ListTag();
        for (ItemStack stack : outputStacks) {
            if (!stack.isEmpty()) {
                itemList.add(ItemStack.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, stack).getOrThrow());
            }
        }
        tag.put("Items", itemList);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        outputStacks.clear();
        ListTag itemList = tag.getListOrEmpty("Items");
        for (int i = 0, n = itemList.size(); i < n; i++) {
            ItemStack stack = ItemStack.CODEC.parse(
                    level != null
                            ? level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE)
                            : net.minecraft.nbt.NbtOps.INSTANCE,
                    itemList.getCompoundOrEmpty(i)).result().orElse(ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                outputStacks.add(stack);
            }
        }
    }







    public boolean transport(ItemEntity itemEntity) {
        if (!linked || !isLinkValid()) return false;
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) return false;
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (te instanceof TileMirror target) {
            ItemStack items = itemEntity.getItem();
            target.addStack(items.copy());
            addInstability(items.getCount());
            itemEntity.discard();
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
            }
            return true;
        }
        return false;
    }







    public boolean transportDirect(ItemStack items) {
        if (items.isEmpty()) return false;
        addStack(items.copy());
        return true;
    }






    public void addStack(ItemStack stack) {
        outputStacks.add(stack.copy());
        setChanged();
    }

     
    private void ejectItems() {
        if (outputStacks.isEmpty() || count <= 20) return;
        assert level != null;
        int index = level.getRandom().nextInt(outputStacks.size());
        ItemStack stack = outputStacks.get(index);
        if (stack.isEmpty()) {
            outputStacks.remove(index);
            setChanged();
            return;
        }
        ItemStack outItem = stack.copy();
        outItem.setCount(1);
        if (spawnItem(outItem)) {
            stack.shrink(1);
            addInstability(1);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
            }
            if (stack.isEmpty()) {
                outputStacks.remove(index);
            }
        }
    }

     
    private boolean spawnItem(ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        try {


            Direction facing = getFacing();
            ItemEntity itemEntity = new ItemEntity(level,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.25, worldPosition.getZ() + 0.5,
                    stack);
            itemEntity.setDeltaMovement(facing.getStepX() * 0.15F,
                    facing.getStepY() * 0.15F, facing.getStepZ() * 0.15F);
            itemEntity.setPortalCooldown(20);
            level.addFreshEntity(itemEntity);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void addInstability(int amount) {
        addInstability(null, amount);
    }





    @Override
    public boolean triggerEvent(int id, int data) {
        if (id == 1) {
            if (level != null && level.isClientSide()) {
                spawnWispyMotes();
            }
            return true;
        }
        return super.triggerEvent(id, data);
    }

    private void spawnWispyMotes() {
        Direction face = getFacing();
        assert level != null;
        double xx = worldPosition.getX() + 0.33 + level.getRandom().nextFloat() * 0.33f - face.getStepX() / 2.0;
        double yy = worldPosition.getY() + 0.33 + level.getRandom().nextFloat() * 0.33f - face.getStepY() / 2.0;
        double zz = worldPosition.getZ() + 0.33 + level.getRandom().nextFloat() * 0.33f - face.getStepZ() / 2.0;
        FXDispatcher.INSTANCE.drawWispyMotes(xx, yy, zz,
                face.getStepX() / 50.0 + level.getRandom().nextGaussian() * 0.01,
                face.getStepY() / 50.0 + level.getRandom().nextGaussian() * 0.01,
                face.getStepZ() / 50.0 + level.getRandom().nextGaussian() * 0.01,
                10 + level.getRandom().nextInt(20),
                level.getRandom().nextFloat() / 3.0f, 0.0f, level.getRandom().nextFloat() / 2.0f,
                (float) (level.getRandom().nextGaussian() * 0.01));
    }

     
    @Override
    public int getContainerSize() {
        return 1;
    }

     
    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }





    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        if (!linked || !isLinkValid()) {
            spawnItem(stack.copy());
            return;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            spawnItem(stack.copy());
            return;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (te instanceof TileMirror target) {
            target.addStack(stack.copy());
            addInstability(stack.getCount());
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
            }
        } else {
            spawnItem(stack.copy());
        }
    }





    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        ServerLevel targetWorld = getTargetWorld();
        return targetWorld != null && targetWorld.getBlockEntity(getLinkedPos()) instanceof TileMirror;
    }

     
    @Override
    public boolean stillValid(@NotNull Player player) {
        return false;
    }

    @Override
    public void clearContent() {
        outputStacks.clear();
    }
}
