package arcaneresearch.common.tiles.devices;

import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.common.blocks.devices.BlockMirror;
import arcaneresearch.common.tiles.TileArcaneresearch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;








public abstract class TileMirrorBase extends TileArcaneresearch {

     
    public static final String TAG_LINK_X = "linkX";
     
    public static final String TAG_LINK_Y = "linkY";
     
    public static final String TAG_LINK_Z = "linkZ";
     
    public static final String TAG_LINK_DIM = "linkDim";

     
    public boolean linked = false;
     
    public int linkX = 0;
     
    public int linkY = 0;
     
    public int linkZ = 0;
     
    public ResourceKey<Level> linkDimension = Level.OVERWORLD;
     
    public int instability = 0;

     
    protected int count = 0;
     
    protected int linkCheckInterval = 40;

    @Nullable
    private BlockPos cachedLinkedPos;
    private int cachedLinkX = Integer.MIN_VALUE;
    private int cachedLinkY = Integer.MIN_VALUE;
    private int cachedLinkZ = Integer.MIN_VALUE;






    protected TileMirrorBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

     
    protected abstract boolean isSameMirror(@Nullable BlockEntity be);

     
    protected abstract int instabilityThreshold();

     
    protected void onLinkRestored(ServerLevel targetWorld, BlockPos targetPos) {
    }

     
    protected void onLinkInvalidated(TileMirrorBase target) {
    }

     
    protected final void baseTick() {
        count++;
        checkInstability();
        if (count % linkCheckInterval == 0) {
            if (!isLinkValidSimple()) {
                if (linkCheckInterval < 600) {
                    linkCheckInterval += 20;
                }
                restoreLink();
            } else {
                linkCheckInterval = 40;
            }
        }
    }

     
    protected final BlockPos getLinkedPos() {
        BlockPos pos = cachedLinkedPos;
        if (pos != null && cachedLinkX == linkX && cachedLinkY == linkY && cachedLinkZ == linkZ) {
            return pos;
        }
        pos = new BlockPos(linkX, linkY, linkZ);
        cachedLinkedPos = pos;
        cachedLinkX = linkX;
        cachedLinkY = linkY;
        cachedLinkZ = linkZ;
        return pos;
    }

     
    @Nullable
    protected final ServerLevel getTargetWorld() {
        if (level == null || level.isClientSide()) {
            return null;
        }
        MinecraftServer server = level.getServer();
        return server == null ? null : server.getLevel(linkDimension);
    }

    private boolean isChunkLoaded(ServerLevel world, int x, int z) {
        return world.hasChunkAt(new BlockPos(x, 0, z));
    }





    public void restoreLink() {
        if (!isDestinationValid()) {
            return;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return;
        }
        BlockPos targetPos = getLinkedPos();
        BlockEntity te = targetWorld.getBlockEntity(targetPos);
        if (!isSameMirror(te)) {
            return;
        }
        TileMirrorBase target = (TileMirrorBase) te;
        target.linked = true;
        target.linkX = worldPosition.getX();
        target.linkY = worldPosition.getY();
        target.linkZ = worldPosition.getZ();
        target.linkDimension = level != null ? level.dimension() : Level.OVERWORLD;
        target.syncTile(false);
        onLinkRestored(targetWorld, targetPos);
        linked = true;
        syncTile(false);
        updateLinkedState(targetWorld, targetPos, true);
        if (level != null) {
            updateLinkedState(level, worldPosition, true);
        }
    }





    public void invalidateLink() {
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return;
        }
        if (!isChunkLoaded(targetWorld, linkX, linkZ)) {
            return;
        }
        BlockPos targetPos = getLinkedPos();
        BlockEntity te = targetWorld.getBlockEntity(targetPos);
        if (isSameMirror(te)) {
            TileMirrorBase target = (TileMirrorBase) te;
            target.linked = false;
            onLinkInvalidated(target);
            setChanged();
            target.syncTile(false);
            updateLinkedState(targetWorld, targetPos, false);
        }
    }





    public boolean isLinkValid() {
        if (!linked) {
            return false;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return false;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (!isSameMirror(te)) {
            setLinked();
            return false;
        }
        TileMirrorBase target = (TileMirrorBase) te;
        if (!target.linked || !linksBack(target)) {
            setLinked();
            return false;
        }
        return true;
    }

     
    public boolean isLinkValidSimple() {
        if (!linked) {
            return false;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return false;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (!isSameMirror(te)) {
            return false;
        }
        TileMirrorBase target = (TileMirrorBase) te;
        return target.linked && linksBack(target);
    }

     
    private boolean linksBack(TileMirrorBase target) {
        if (target.linkX != worldPosition.getX()
                || target.linkY != worldPosition.getY()
                || target.linkZ != worldPosition.getZ()) {
            return false;
        }
        return target.linkDimension.equals(level != null ? level.dimension() : null);
    }

     
    public boolean isDestinationValid() {
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return false;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (!isSameMirror(te)) {
            setLinked();
            return false;
        }
        return !((TileMirrorBase) te).isLinkValid();
    }

    private void setLinked() {
        linked = false;
        syncTile(false);
        if (level != null && !level.isClientSide()) {
            updateLinkedState(level, worldPosition, false);
        }
    }







    protected void addInstability(@Nullable Level targetWorld, int amount) {
        instability += amount;
        setChanged();
        if (targetWorld != null) {
            BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
            if (te instanceof TileMirrorBase target) {
                target.instability += amount;
                if (target.instability < 0) {
                    target.instability = 0;
                }
                target.setChanged();
            }
        }
    }

     
    private void checkInstability() {
        int threshold = instabilityThreshold();
        if (instability > threshold) {
            AuraHelper.polluteAura(level, worldPosition, 1.0f, true);
            instability -= threshold;
            setChanged();
        }
        if (instability > 0 && count % 100 == 0) {
            instability--;
            setChanged();
        }
    }

     
    protected final Direction getFacing() {
        BlockState state = getBlockState();
        if (state.hasProperty(BlockMirror.FACING)) {
            return state.getValue(BlockMirror.FACING);
        }
        return Direction.NORTH;
    }

     
    protected final Direction getFacingAt(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.hasProperty(BlockMirror.FACING)) {
            return state.getValue(BlockMirror.FACING);
        }
        return Direction.DOWN;
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putBoolean("Linked", linked);
        tag.putInt("LinkX", linkX);
        tag.putInt("LinkY", linkY);
        tag.putInt("LinkZ", linkZ);
        tag.putString("LinkDim", linkDimension.identifier().toString());
        tag.putInt("Instability", instability);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        linked = tag.contains("Linked") ? tag.getBooleanOr("Linked", false) : tag.getBooleanOr("linked", false);
        linkX = tag.contains("LinkX") ? tag.getIntOr("LinkX", 0) : tag.getIntOr("linkX", 0);
        linkY = tag.contains("LinkY") ? tag.getIntOr("LinkY", 0) : tag.getIntOr("linkY", 0);
        linkZ = tag.contains("LinkZ") ? tag.getIntOr("LinkZ", 0) : tag.getIntOr("linkZ", 0);
        if (tag.contains("LinkDim")) {
            Identifier dimLoc = Identifier.tryParse(tag.getStringOr("LinkDim", ""));
            if (dimLoc != null) {
                linkDimension = ResourceKey.create(Registries.DIMENSION, dimLoc);
            }
        } else if (tag.contains("linkDim")) {
            readLegacyLinkDim(tag);
        }
        instability = tag.contains("Instability") ? tag.getIntOr("Instability", 0) : tag.getIntOr("instability", 0);
    }

     
    private void readLegacyLinkDim(CompoundTag tag) {
        int dim = tag.getIntOr("linkDim", 0);
        if (dim == -1) {
            linkDimension = Level.NETHER;
        } else if (dim == 1) {
            linkDimension = Level.END;
        } else {
            linkDimension = Level.OVERWORLD;
        }
    }

     
    public void applyLinkFromStack(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (stack.isEmpty() || !tag.contains(TAG_LINK_X)) {
            return;
        }
        linkX = tag.getIntOr(TAG_LINK_X, 0);
        linkY = tag.getIntOr(TAG_LINK_Y, 0);
        linkZ = tag.getIntOr(TAG_LINK_Z, 0);
        ResourceKey<Level> dim = level != null ? level.dimension() : Level.OVERWORLD;
        if (tag.contains(TAG_LINK_DIM)) {
            Identifier dimLoc = Identifier.tryParse(tag.getStringOr(TAG_LINK_DIM, ""));
            if (dimLoc != null) {
                dim = ResourceKey.create(Registries.DIMENSION, dimLoc);
            }
        }
        linkDimension = dim;
        restoreLink();
    }

     
    public void writeLinkToStack(ItemStack stack) {
        writeLinkToStack(stack, getLinkedPos(), linkDimension);
    }








    public static void writeLinkToStack(ItemStack stack, BlockPos pos,
                                        ResourceKey<Level> dimension) {
        net.minecraft.world.item.component.CustomData.update(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.putInt(TAG_LINK_X, pos.getX());
                    tag.putInt(TAG_LINK_Y, pos.getY());
                    tag.putInt(TAG_LINK_Z, pos.getZ());
                    tag.putString(TAG_LINK_DIM, dimension.identifier().toString());
                });
    }









    public static void updateLinkedState(Level world, BlockPos pos, boolean value) {
        if (world == null || world.isClientSide()) {
            return;
        }
        try {
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof BlockMirror
                    && state.hasProperty(BlockMirror.LINKED)
                    && state.getValue(BlockMirror.LINKED) != value) {
                world.setBlock(pos, state.setValue(BlockMirror.LINKED, value), 3);
            }
        } catch (Exception ignored) {
        }
    }
}
