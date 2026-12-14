package arcaneresearch.client.renderers.model;

import arcaneresearch.common.blocks.basic.BlockConnectedGlass;
import arcaneresearch.init.ModBlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Connected frame borders for fortified glass. The block tracks its glass
 * neighbours in blockstate properties; this wrapper pulls the frame texture's
 * border inward on edges that touch another glass block, so a wall of glass
 * reads as one surface instead of a grid of frames.
 */
@OnlyIn(Dist.CLIENT)
public class ConnectedGlassModel extends BakedModelWrapper<BakedModel> {
    /** Two pixels of the 32x32 frame texture, in sprite UV units. */
    private static final float BORDER = 0.0625f;

    private final Map<Integer, List<BakedQuad>> cache = new ConcurrentHashMap<>();

    public ConnectedGlassModel(BakedModel original) {
        super(original);
    }

    /** Wraps every blockstate variant of the ported glass models. */
    public static int install(Map<ResourceLocation, BakedModel> models) {
        Map<BakedModel, BakedModel> wrappers = new IdentityHashMap<>();
        int replaced = 0;
        for (Block block : List.of(ModBlocks.FORTIFIED_GLASS.get(),
                ModBlocks.STARFIELD_GLASS_RIFT.get(),
                ModBlocks.STARFIELD_GLASS_FRACTURE.get(),
                ModBlocks.STARFIELD_GLASS_MIRROR.get())) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation key = BlockModelShaper.stateToModelLocation(state);
                BakedModel base = models.get(key);
                if (base != null && !(base instanceof ConnectedGlassModel)) {
                    models.put(key, wrappers.computeIfAbsent(base, ConnectedGlassModel::new));
                    replaced++;
                }
            }
        }
        return replaced;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                    RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = originalModel.getQuads(state, side, rand, data, renderType);
        if (state == null || side == null || quads.isEmpty()
                || !(state.getBlock() instanceof BlockConnectedGlass)) {
            return quads;
        }
        if (state.getValue(BlockConnectedGlass.connection(side))) {
            return List.of();
        }
        int mask = 0;
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != side.getAxis()
                    && state.getValue(BlockConnectedGlass.connection(direction))) {
                mask |= 1 << direction.ordinal();
            }
        }
        if (mask == 0) {
            return quads;
        }
        int key = side.ordinal() << 6 | mask;
        final int connectionMask = mask;
        return cache.computeIfAbsent(key, ignored -> warp(quads, side, connectionMask));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return getQuads(state, side, rand, ModelData.EMPTY, null);
    }

    private static List<BakedQuad> warp(List<BakedQuad> quads, Direction side, int mask) {
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            result.add(warp(quad, side, mask));
        }
        return result;
    }

    private static BakedQuad warp(BakedQuad quad, Direction side, int mask) {
        int[] src = quad.getVertices();
        int[] dst = src.clone();
        TextureAtlasSprite sprite = quad.getSprite();
        float u0 = sprite.getU0();
        float v0 = sprite.getV0();
        float du = sprite.getU1() - u0;
        float dv = sprite.getV1() - v0;

        for (Direction.Axis axis : Direction.Axis.values()) {
            if (axis == side.getAxis()) {
                continue;
            }
            boolean uAxis = variesInU(src, axis);
            int lowVertex = -1;
            int highVertex = -1;
            for (int i = 0; i < 4; i++) {
                if (coordinate(src, i, axis) < 0.5f) {
                    lowVertex = i;
                } else {
                    highVertex = i;
                }
            }
            if (lowVertex < 0 || highVertex < 0) {
                continue;
            }
            float lowUv = uv(src, lowVertex, uAxis);
            float highUv = uv(src, highVertex, uAxis);
            boolean zeroIsLow = lowUv <= highUv;

            for (int i = 0; i < 4; i++) {
                boolean positive = coordinate(src, i, axis) > 0.5f;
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
                int offset = i * 8 + (uAxis ? 4 : 5);
                float base = uAxis ? u0 : v0;
                float scale = uAxis ? du : dv;
                dst[offset] = Float.floatToRawIntBits(base + target * scale);
            }
        }

        return new BakedQuad(dst, quad.getTintIndex(), quad.getDirection(),
                quad.getSprite(), quad.isShade());
    }

    /** True when the u coordinate varies along the given axis. */
    private static boolean variesInU(int[] data, Direction.Axis axis) {
        for (int i = 0; i < 4; i++) {
            for (int j = i + 1; j < 4; j++) {
                if (differsOnlyIn(data, i, j, axis)) {
                    return uv(data, i, true) != uv(data, j, true);
                }
            }
        }
        return true;
    }

    private static boolean differsOnlyIn(int[] data, int i, int j, Direction.Axis axis) {
        if (Math.abs(coordinate(data, i, axis) - coordinate(data, j, axis)) < 0.5f) {
            return false;
        }
        for (Direction.Axis other : Direction.Axis.values()) {
            if (other != axis
                    && Math.abs(coordinate(data, i, other) - coordinate(data, j, other)) > 0.5f) {
                return false;
            }
        }
        return true;
    }

    private static float coordinate(int[] data, int vertex, Direction.Axis axis) {
        return Float.intBitsToFloat(data[vertex * 8 + axis.ordinal()]);
    }

    private static float uv(int[] data, int vertex, boolean u) {
        return Float.intBitsToFloat(data[vertex * 8 + (u ? 4 : 5)]);
    }

    private static Direction directionFor(Direction.Axis axis, boolean positive) {
        return switch (axis) {
            case X -> positive ? Direction.EAST : Direction.WEST;
            case Y -> positive ? Direction.UP : Direction.DOWN;
            case Z -> positive ? Direction.SOUTH : Direction.NORTH;
        };
    }
}
