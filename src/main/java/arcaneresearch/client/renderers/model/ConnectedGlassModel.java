package arcaneresearch.client.renderers.model;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import arcaneresearch.common.blocks.basic.BlockConnectedGlass;
import arcaneresearch.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

 










public final class ConnectedGlassModel implements BlockStateModel {
     
    private static final float BORDER = 0.0625f;

    private final BlockStateModel original;

    public ConnectedGlassModel(BlockStateModel original) {
        this.original = original;
    }

     
    public static int install(Map<BlockState, BlockStateModel> models) {
        Map<BlockStateModel, BlockStateModel> wrappers = new IdentityHashMap<>();
        int replaced = 0;
        for (Block block : List.of(ModBlocks.FORTIFIED_GLASS.get(),
                ModBlocks.STARFIELD_GLASS_RIFT.get(),
                ModBlocks.STARFIELD_GLASS_FRACTURE.get(),
                ModBlocks.STARFIELD_GLASS_MIRROR.get())) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                BlockStateModel base = models.get(state);
                if (base != null && !(base instanceof ConnectedGlassModel)) {
                    models.put(state, wrappers.computeIfAbsent(base, ConnectedGlassModel::new));
                    replaced++;
                }
            }
        }
        return replaced;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        this.original.collectParts(random, output);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
                             RandomSource random, List<BlockStateModelPart> output) {
        List<BlockStateModelPart> baseParts = new ArrayList<>();
        this.original.collectParts(level, pos, state, random, baseParts);
        for (BlockStateModelPart part : baseParts) {
            output.add(new ConnectedPart(part, state));
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.original.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return this.original.materialFlags();
    }

     
    private record ConnectedPart(BlockStateModelPart original, BlockState state)
            implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(@Nullable Direction side) {
            List<BakedQuad> quads = this.original.getQuads(side);
            if (side == null || quads.isEmpty()
                    || !(this.state.getBlock() instanceof BlockConnectedGlass)) {
                return quads;
            }
            if (this.state.getValue(BlockConnectedGlass.connection(side))) {
                return List.of();
            }
            int mask = 0;
            for (Direction direction : Direction.values()) {
                if (direction.getAxis() != side.getAxis()
                        && this.state.getValue(BlockConnectedGlass.connection(direction))) {
                    mask |= 1 << direction.ordinal();
                }
            }
            if (mask == 0) {
                return quads;
            }
            List<BakedQuad> result = new ArrayList<>(quads.size());
            for (BakedQuad quad : quads) {
                result.add(warp(quad, side, mask));
            }
            return result;
        }

        @Override
        public boolean useAmbientOcclusion() {
            return this.original.useAmbientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.original.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.original.materialFlags();
        }
    }

    private static BakedQuad warp(BakedQuad quad, Direction side, int mask) {
        TextureAtlasSprite sprite = quad.materialInfo().sprite();
        float u0 = sprite.getU0();
        float v0 = sprite.getV0();
        float du = sprite.getU1() - u0;
        float dv = sprite.getV1() - v0;
        long[] uvs = new long[BakedQuad.VERTEX_COUNT];
        for (int i = 0; i < uvs.length; i++) {
            uvs[i] = quad.packedUV(i);
        }

        for (Direction.Axis axis : Direction.Axis.values()) {
            if (axis == side.getAxis()) {
                continue;
            }
            boolean uAxis = variesInU(quad, axis);
            int lowVertex = -1;
            int highVertex = -1;
            for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
                if (quad.position(i).get(axis.ordinal()) < 0.5f) {
                    lowVertex = i;
                } else {
                    highVertex = i;
                }
            }
            if (lowVertex < 0 || highVertex < 0) {
                continue;
            }
            float lowUv = uv(uvs[lowVertex], uAxis);
            float highUv = uv(uvs[highVertex], uAxis);
            boolean zeroIsLow = lowUv <= highUv;

            for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
                boolean positive = quad.position(i).get(axis.ordinal()) > 0.5f;
                Direction direction = directionFor(axis, positive);
                if ((mask & (1 << direction.ordinal())) == 0) {
                    continue;
                }
                float target;
                if (positive) {
                    target = zeroIsLow ? 1.0f - BORDER : BORDER;
                } else {
                    target = zeroIsLow ? BORDER : 1.0f - BORDER;
                }
                float base = uAxis ? u0 : v0;
                float scale = uAxis ? du : dv;
                float u = uAxis ? base + target * scale : net.minecraft.client.model.geom.builders.UVPair.unpackU(uvs[i]);
                float v = uAxis ? net.minecraft.client.model.geom.builders.UVPair.unpackV(uvs[i]) : base + target * scale;
                uvs[i] = net.minecraft.client.model.geom.builders.UVPair.pack(u, v);
            }
        }

        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                uvs[0], uvs[1], uvs[2], uvs[3], quad.direction(), quad.materialInfo());
    }

     
    private static boolean variesInU(BakedQuad quad, Direction.Axis axis) {
        for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
            for (int j = i + 1; j < BakedQuad.VERTEX_COUNT; j++) {
                if (differsOnlyIn(quad, i, j, axis)) {
                    return uv(quad.packedUV(i), true) != uv(quad.packedUV(j), true);
                }
            }
        }
        return true;
    }

    private static boolean differsOnlyIn(BakedQuad quad, int i, int j, Direction.Axis axis) {
        if (Math.abs(quad.position(i).get(axis.ordinal()) - quad.position(j).get(axis.ordinal())) < 0.5f) {
            return false;
        }
        for (Direction.Axis other : Direction.Axis.values()) {
            if (other != axis && Math.abs(quad.position(i).get(other.ordinal())
                    - quad.position(j).get(other.ordinal())) > 0.5f) {
                return false;
            }
        }
        return true;
    }

    private static float uv(long packedUv, boolean u) {
        return u ? net.minecraft.client.model.geom.builders.UVPair.unpackU(packedUv)
                : net.minecraft.client.model.geom.builders.UVPair.unpackV(packedUv);
    }

    private static Direction directionFor(Direction.Axis axis, boolean positive) {
        return switch (axis) {
            case X -> positive ? Direction.EAST : Direction.WEST;
            case Y -> positive ? Direction.UP : Direction.DOWN;
            case Z -> positive ? Direction.SOUTH : Direction.NORTH;
        };
    }
}
