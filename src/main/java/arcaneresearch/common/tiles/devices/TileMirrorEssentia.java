package arcaneresearch.common.tiles.devices;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectSource;
import arcaneresearch.common.lib.events.EssentiaHandler;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;






public class TileMirrorEssentia extends TileMirrorBase implements IAspectSource {

     
    private static final int INSTABILITY_THRESHOLD = 64;





    @Nullable
    public Direction linkedFacing = null;






    public TileMirrorEssentia(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }





    public TileMirrorEssentia(BlockPos pos, BlockState state) {
        this(ModBlockEntities.MIRROR_ESSENTIA.get(), pos, state);
    }









    public static void serverTick(Level level, BlockPos pos,
                                  BlockState state, TileMirrorEssentia tile) {
        tile.baseTick();
    }

    @Override
    protected boolean isSameMirror(@Nullable BlockEntity be) {
        return be instanceof TileMirrorEssentia;
    }

    @Override
    protected int instabilityThreshold() {
        return INSTABILITY_THRESHOLD;
    }

     
    @Override
    protected void onLinkRestored(ServerLevel targetWorld, BlockPos targetPos) {
        linkedFacing = getFacingAt(targetWorld, targetPos);
    }

     
    @Override
    protected void onLinkInvalidated(TileMirrorBase target) {
        if (target instanceof TileMirrorEssentia essentia) {
            essentia.linkedFacing = null;
        }
    }

     
    @Override
    public AspectList getAspects() {
        return null;
    }

    @Override
    public void setAspects(AspectList aspects) {
    }







    @Override
    public boolean doesContainerAccept(Aspect aspect) {
        if (!isLinkValid()) return false;
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) return false;
        BlockPos linkedPos = getLinkedPos();
        if (linkedFacing == null) {
            linkedFacing = getFacingAt(targetWorld, linkedPos);
        }
        BlockEntity te = targetWorld.getBlockEntity(linkedPos);
        return te instanceof TileMirrorEssentia
                && EssentiaHandler.canAcceptEssentia(te, aspect, linkedFacing, 8, true);
    }








    @Override
    public int addToContainer(Aspect aspect, int amount) {
        if (amount > 1 || !isLinkValid()) return amount;
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) return amount;
        BlockPos linkedPos = getLinkedPos();
        if (linkedFacing == null) {
            linkedFacing = getFacingAt(targetWorld, linkedPos);
        }
        BlockEntity te = targetWorld.getBlockEntity(linkedPos);
        if (te instanceof TileMirrorEssentia) {
            boolean b = EssentiaHandler.addEssentia(te, aspect, linkedFacing, 8, true, 5);
            if (b) {
                addInstability(null, amount);
            }
            return b ? 0 : amount;
        }
        return amount;
    }








    @Override
    public boolean takeFromContainer(Aspect aspect, int amount) {
        if (amount > 1 || !isLinkValid()) return false;
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) return false;
        BlockPos linkedPos = getLinkedPos();
        if (linkedFacing == null) {
            linkedFacing = getFacingAt(targetWorld, linkedPos);
        }
        BlockEntity te = targetWorld.getBlockEntity(linkedPos);
        if (te instanceof TileMirrorEssentia) {
            boolean b = EssentiaHandler.drainEssentia(te, aspect, linkedFacing, 8, true, 5);
            if (b) {
                addInstability(null, amount);
            }
            return b;
        }
        return false;
    }

    @Override
    public boolean takeFromContainer(AspectList aspects) {
        return false;
    }








    @Override
    public boolean doesContainerContainAmount(Aspect aspect, int amount) {
        if (amount > 1 || !isLinkValid()) return false;
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) return false;
        BlockPos linkedPos = getLinkedPos();
        if (linkedFacing == null) {
            linkedFacing = getFacingAt(targetWorld, linkedPos);
        }
        BlockEntity te = targetWorld.getBlockEntity(linkedPos);
        return te instanceof TileMirrorEssentia
                && EssentiaHandler.findEssentia(te, aspect, linkedFacing, 8, true);
    }

    @Override
    public boolean doesContainerContain(AspectList aspects) {
        return false;
    }

    @Override
    public int containerContains(Aspect aspect) {
        return 0;
    }

    @Override
    public boolean isBlocked() {
        return false;
    }
}
