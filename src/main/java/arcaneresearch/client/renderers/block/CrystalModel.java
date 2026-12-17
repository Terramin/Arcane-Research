package arcaneresearch.client.renderers.block;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.client.lib.obj.MeshLoader;
import arcaneresearch.client.lib.obj.MeshModel;
import arcaneresearch.client.lib.obj.MeshPart;
import arcaneresearch.common.blocks.world.ore.BlockCrystalBase;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CrystalModel {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    public static final Identifier OBJ_LOCATION =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "models/obj/crystal.obj");
    public static final Identifier TEXTURE_LOCATION =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "block/crystal");
    Identifier model;
    MeshModel sourceMesh;
    TextureAtlasSprite tex;

    public CrystalModel(TextureAtlasSprite tex2) {
        this(tex2, loadSourceMesh());
    }

    public CrystalModel(TextureAtlasSprite tex2, @Nullable MeshModel mesh) {
        model = OBJ_LOCATION;
        tex = tex2;
        sourceMesh = mesh;
        if (sourceMesh != null) {
            for (MeshPart mp : sourceMesh.parts) {
                mp.tintIndex = 0;
            }
        }
    }

    private static MeshModel loadSourceMesh() {
        try {
            MeshModel mesh = new MeshLoader().loadFromResource(OBJ_LOCATION);
            LOGGER.debug("Loaded crystal model {}: {} parts", OBJ_LOCATION, mesh.parts.size());
            return mesh;
        } catch (IOException e) {
            LOGGER.error("Failed to load crystal model {}", OBJ_LOCATION, e);
            return null;
        }
    }

    public static CrystalModel create() {
        return new CrystalModel(null);
    }

    private static boolean isRockOn(BlockCrystalBase crystal, BlockAndTintGetter level, BlockPos neighborPos, Direction side) {
        BlockState neighbor = level.getBlockState(neighborPos);
        return crystal.mayAttachTo(neighbor, level, neighborPos, side.getOpposite());
    }

    protected TextureAtlasSprite resolveSprite() {
        TextureAtlasSprite result = tex;
        if (result == null) {
            try {
                result = Minecraft.getInstance().getAtlasManager()
                        .getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS)
                        .getSprite(TEXTURE_LOCATION);
            } catch (Exception e) {
                result = null;
            }
            tex = result;
        }
        return result;
    }

    public List<net.minecraft.client.resources.model.geometry.BakedQuad> getQuads(@Nullable BlockState state,
                                                                                  @Nullable Direction side,
                                                                                  RandomSource rand) {
        return getQuads(state, side, rand, null, null);
    }

     








    public List<net.minecraft.client.resources.model.geometry.BakedQuad> getQuads(
            @Nullable BlockState state, @Nullable Direction side, RandomSource rand,
            @Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        if (side == null && state != null && state.getBlock() instanceof BlockCrystalBase crystal && sourceMesh != null) {
            List<net.minecraft.client.resources.model.geometry.BakedQuad> ret = new ArrayList<>();
            long baseSeed = rand.nextLong();
            int m = crystal.getGrowth(state) + 1;
            try {
                if (level == null || pos == null) {
                    
                    ret.addAll(oriented(m, baseSeed, 0.0, null, null, 0.0, null, null));
                    return ret;
                }
                boolean up = isRockOn(crystal, level, pos.above(), Direction.UP);
                boolean down = isRockOn(crystal, level, pos.below(), Direction.DOWN);
                boolean east = isRockOn(crystal, level, pos.east(), Direction.EAST);
                boolean west = isRockOn(crystal, level, pos.west(), Direction.WEST);
                boolean north = isRockOn(crystal, level, pos.north(), Direction.NORTH);
                boolean south = isRockOn(crystal, level, pos.south(), Direction.SOUTH);
                if (!up && !down && !east && !west && !north && !south) {
                    ret.addAll(oriented(m, baseSeed, 0.0, null, null, 0.0, null, null));
                    return ret;
                }
                if (!(up && down && east && west && north && south)) {
                    Vector3f xAxis = new Vector3f(1.0f, 0.0f, 0.0f);
                    Vector3f yAxis = new Vector3f(0.0f, 1.0f, 0.0f);
                    if (up) {
                        ret.addAll(oriented(m, baseSeed, 180.0, xAxis, new Vector3f(0.0f, 1.0f, 1.0f),
                                0.0, null, null));
                    }
                    if (down) {
                        ret.addAll(oriented(m, baseSeed + 5L, 0.0, null, null, 0.0, null, null));
                    }
                    if (east) {
                        ret.addAll(oriented(m, baseSeed + 10L, 90.0, xAxis, new Vector3f(0.0f, 0.0f, 0.0f),
                                270.0, yAxis, new Vector3f(1.0f, 1.0f, 0.0f)));
                    }
                    if (west) {
                        ret.addAll(oriented(m, baseSeed + 15L, 90.0, xAxis, new Vector3f(0.0f, 0.0f, 0.0f),
                                90.0, yAxis, new Vector3f(0.0f, 1.0f, 1.0f)));
                    }
                    if (north) {
                        ret.addAll(oriented(m, baseSeed + 20L, 90.0, xAxis, new Vector3f(0.0f, 1.0f, 0.0f),
                                0.0, null, null));
                    }
                    if (south) {
                        ret.addAll(oriented(m, baseSeed + 25L, 90.0, xAxis, new Vector3f(0.0f, 0.0f, 0.0f),
                                180.0, yAxis, new Vector3f(1.0f, 1.0f, 1.0f)));
                    }
                }
            } catch (Exception ex) {
                
            }
            return ret;
        }
        return List.of();
    }

     
    private List<net.minecraft.client.resources.model.geometry.BakedQuad> oriented(
            int m, long seed,
            double angle1, @Nullable Vector3f axis1, @Nullable Vector3f offset1,
            double angle2, @Nullable Vector3f axis2, @Nullable Vector3f offset2) {
        MeshModel mm = sourceMesh.clone();
        List<Integer> c = Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7);
        Collections.shuffle(c, new java.util.Random(seed));
        mm.parts.clear();
        for (int a = 0; a < m && a < c.size(); a++) {
            int index = c.get(a);
            if (index < sourceMesh.parts.size()) {
                mm.parts.add(sourceMesh.parts.get(index));
            }
        }
        if (axis1 != null) {
            mm.rotate(Math.toRadians(angle1), axis1, offset1);
        }
        if (axis2 != null) {
            mm.rotate(Math.toRadians(angle2), axis2, offset2);
        }
        return mm.bakeModel(getParticleTexture());
    }

    public boolean useAmbientOcclusion() {
        return true;
    }

    public boolean isGui3d() {
        return false;
    }

    public boolean usesBlockLight() {
        return false;
    }

    public boolean isCustomRenderer() {
        return false;
    }

    public TextureAtlasSprite getParticleIcon() {
        return resolveSprite();
    }

    public TextureAtlasSprite getParticleTexture() {
        return resolveSprite();
    }
}
