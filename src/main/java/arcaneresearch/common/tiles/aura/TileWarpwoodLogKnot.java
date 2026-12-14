package arcaneresearch.common.tiles.aura;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.aura.NodeModifier;
import arcaneresearch.common.lib.aura.NodeType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Aura node embedded in a warpwood knot log.
 * Acts like a normal node, but does not exchange vis with other nodes.
 */
public class TileWarpwoodLogKnot extends AuraNodeTile {
    private boolean initialized;

    public TileWarpwoodLogKnot(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileWarpwoodLogKnot tile) {
        if (!tile.initialized) {
            tile.ensureInitialized(level);
        }
        AuraNodeTile.serverTick(level, pos, state, tile);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileWarpwoodLogKnot tile) {
        if (!tile.initialized) {
            // Client will receive sync; but keep a safe default so it renders.
            tile.initialized = true;
        }
        AuraNodeTile.clientTick(level, pos, state, tile);
    }

    @Override
    public boolean isFixedNode() {
        return true;
    }

    private void ensureInitialized(Level level) {
        if (this.initialized) return;
        // If data was loaded from NBT, don't randomize.
        if (this.getAspects() != null && this.getAspects().size() > 0) {
            this.initialized = true;
            return;
        }
        randomizeNode(level.random);
        this.initialized = true;
        markDirtyAndSync();
    }

    private void randomizeNode(RandomSourceLike random) {
        NodeType type = NodeType.values()[random.nextInt(NodeType.values().length)];
        setNodeType(type);

        // Modifiers: mostly none, sometimes bright/pale/fading.
        int r = random.nextInt(100);
        if (r < 60) setNodeModifier(null);
        else if (r < 80) setNodeModifier(NodeModifier.BRIGHT);
        else if (r < 93) setNodeModifier(NodeModifier.PALE);
        else setNodeModifier(NodeModifier.FADING);

        AspectList aspects = new AspectList();
        List<Aspect> primals = Aspect.getPrimalAspects();
        int count = 1 + random.nextInt(4); // 1-4 primal aspects
        for (int i = 0; i < count && !primals.isEmpty(); i++) {
            Aspect a = primals.get(random.nextInt(primals.size()));
            int amount = 20 + random.nextInt(41); // 20-60
            if (getNodeModifier() == NodeModifier.BRIGHT) amount = (int) (amount * 1.2F);
            if (getNodeModifier() == NodeModifier.PALE) amount = (int) (amount * 0.8F);
            if (getNodeModifier() == NodeModifier.FADING) amount = (int) (amount * 0.5F);
            aspects.merge(a, Math.max(1, amount));
        }
        setAspects(aspects);
    }

    // Small wrapper so we can use both RandomSource and Random-like nextInt.
    private interface RandomSourceLike {
        int nextInt(int bound);
    }

    private void randomizeNode(net.minecraft.util.RandomSource random) {
        randomizeNode((RandomSourceLike) random::nextInt);
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putBoolean("knotInit", this.initialized);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        this.initialized = tag.getBoolean("knotInit");
    }
}
