package arcaneresearch.client.renderers.block;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.lib.obj.MeshModel;
import arcaneresearch.client.lib.obj.MeshPart;
import arcaneresearch.common.blocks.world.ore.BlockCrystalBase;
import arcaneresearch.helper.TintHelper;
import arcaneresearch.testutil.TestGame;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Crystal: quads and ARGB tint")
class CrystalModelTest {

    private static final class TestCrystal extends BlockCrystalBase {
        private TestCrystal(ResourceKey<Block> key) {
            super(BlockBehaviour.Properties.of().setId(key));
        }

        @Override
        public int getColor() {
            return 0xFFFFFFFF;
        }
    }

    private static int crystalIds;

    @SuppressWarnings("unchecked")
    private static TestCrystal crystal() {
        TestGame.ensureBootstrapped();
        MappedRegistry<Block> registry = (MappedRegistry<Block>) BuiltInRegistries.BLOCK;
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath("arcaneresearch", "test_crystal_" + crystalIds++));
        try {
            Method unfreeze = MappedRegistry.class.getDeclaredMethod("unfreeze", boolean.class);
            unfreeze.setAccessible(true);
            unfreeze.invoke(registry, false);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        try {
            TestCrystal block = new TestCrystal(key);
            registry.register(key, block, RegistrationInfo.BUILT_IN);
            return block;
        } finally {
            registry.freeze();
        }
    }

    private static TextureAtlasSprite sprite() {
        NativeImage image = new NativeImage(16, 16, true);
        image.setPixel(0, 0, 0xFFFFFFFF);
        SpriteContents contents = new SpriteContents(
                Identifier.withDefaultNamespace("crystal_test"),
                new FrameSize(16, 16), image);
        return new TextureAtlasSprite(
                TextureAtlas.LOCATION_BLOCKS, contents, 16, 16, 0, 0, 0) {
        };
    }

    private static MeshPart quadPart() {
        MeshPart part = new MeshPart();
        part.tintIndex = 0;
        part.addQuadFace(new int[]{0, 0}, new int[]{1, 1}, new int[]{2, 2}, new int[]{3, 3});
        return part;
    }

    private static MeshModel singleQuad() {
        MeshModel model = new MeshModel();
        model.addPosition(0.0f, 0.0f, 0.0f);
        model.addPosition(1.0f, 0.0f, 0.0f);
        model.addPosition(1.0f, 1.0f, 0.0f);
        model.addPosition(0.0f, 1.0f, 0.0f);
        model.addTexCoords(0.0f, 0.0f);
        model.addTexCoords(1.0f, 0.0f);
        model.addTexCoords(1.0f, 1.0f);
        model.addTexCoords(0.0f, 1.0f);
        model.addPart(quadPart());
        return model;
    }

    private static MeshModel eightQuadParts() {
        MeshModel model = singleQuad();
        for (int i = 1; i < 8; i++) {
            model.addPart(quadPart());
        }
        return model;
    }

    @Test
    void bakeProducesNonEmptyQuadsWithResolvedSprite() {
        TextureAtlasSprite sprite = sprite();
        List<BakedQuad> quads = singleQuad().bakeModel(sprite);

        assertEquals(1, quads.size());
        BakedQuad quad = quads.get(0);
        assertNotNull(quad);
        assertSame(sprite, quad.materialInfo().sprite());
        assertEquals(0, quad.materialInfo().tintIndex());
    }

    @Test
    void bakeMapsTextureCoordinatesInsideTheSprite() {
        TextureAtlasSprite sprite = sprite();
        BakedQuad quad = singleQuad().bakeModel(sprite).get(0);

        assertEquals(UVPair.pack(sprite.getU(0.0f), sprite.getV(0.0f)), quad.packedUV(0));
        assertEquals(UVPair.pack(sprite.getU(1.0f), sprite.getV(0.0f)), quad.packedUV(1));
        assertEquals(UVPair.pack(sprite.getU(1.0f), sprite.getV(1.0f)), quad.packedUV(2));
        assertEquals(UVPair.pack(sprite.getU(0.0f), sprite.getV(1.0f)), quad.packedUV(3));
    }

    @Test
    void bakeWithoutSpriteNeverReturnsNullQuads() {
        List<BakedQuad> quads = singleQuad().bakeModel(null);

        assertTrue(quads.isEmpty());
        assertTrue(quads.stream().allMatch(java.util.Objects::nonNull));
    }

    @Test
    void getQuadsForCrystalBlockStateReturnsVisibleGeometry() {
        TestGame.ensureBootstrapped();
        TextureAtlasSprite sprite = sprite();
        CrystalModel model = new CrystalModel(sprite, eightQuadParts());
        BlockState state = crystal().defaultBlockState()
                .setValue(BlockCrystalBase.SIZE, 2);

        List<BakedQuad> quads = model.getQuads(state, null, RandomSource.create(7L));

        assertEquals(3, quads.size());
        for (BakedQuad quad : quads) {
            assertNotNull(quad);
            assertSame(sprite, quad.materialInfo().sprite());
            assertEquals(0, quad.materialInfo().tintIndex());
        }
        assertTrue(model.getQuads(state, Direction.UP, RandomSource.create(7L)).isEmpty());
    }

    @Test
    void getQuadsGrowsWithCrystalSize() {
        TestGame.ensureBootstrapped();
        TextureAtlasSprite sprite = sprite();
        CrystalModel model = new CrystalModel(sprite, eightQuadParts());
        TestCrystal crystal = crystal();

        for (int size = 0; size <= 3; size++) {
            BlockState state = crystal.defaultBlockState().setValue(BlockCrystalBase.SIZE, size);
            assertEquals(size + 1,
                    model.getQuads(state, null, RandomSource.create(11L)).size(),
                    "quads for size " + size);
        }
    }

    @Test
    void getQuadsInWorldRendersWhenAttachedToStone() {
        TestGame.ensureBootstrapped();
        TextureAtlasSprite sprite = sprite();
        CrystalModel model = new CrystalModel(sprite, eightQuadParts());
        BlockState state = crystal().defaultBlockState();
        BlockAndTintGetter level = new BlockAndTintGetter() {
            @Override
            public CardinalLighting cardinalLighting() {
                return CardinalLighting.DEFAULT;
            }

            @Override
            public LevelLightEngine getLightEngine() {
                return LevelLightEngine.EMPTY;
            }

            @Override
            public int getBlockTint(BlockPos pos, ColorResolver color) {
                return -1;
            }

            @Override
            public BlockEntity getBlockEntity(BlockPos pos) {
                return null;
            }

            @Override
            public BlockState getBlockState(BlockPos pos) {
                return pos.equals(BlockPos.ZERO.below())
                        ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
            }

            @Override
            public FluidState getFluidState(BlockPos pos) {
                return Fluids.EMPTY.defaultFluidState();
            }

            @Override
            public int getHeight() {
                return 0;
            }

            @Override
            public int getMinY() {
                return 0;
            }
        };

        List<BakedQuad> quads = model.getQuads(state, null, RandomSource.create(5L),
                level, BlockPos.ZERO);

        assertEquals(1, quads.size());
        assertSame(sprite, quads.get(0).materialInfo().sprite());
        assertEquals(0, quads.get(0).materialInfo().tintIndex());
    }

    @Test
    void getQuadsFallsBackWhenNoSupportIsKnown() {
        TestGame.ensureBootstrapped();
        CrystalModel model = new CrystalModel(sprite(), eightQuadParts());
        BlockState state = crystal().defaultBlockState();

        List<BakedQuad> quads = model.getQuads(state, null, RandomSource.create(3L),
                BlockAndTintGetter.EMPTY, BlockPos.ZERO);

        assertEquals(1, quads.size());
        assertEquals(0, quads.get(0).materialInfo().tintIndex());
    }

    @Test
    void crystalAspectColorsBecomeOpaqueTints() {
        List<Aspect> aspects = List.of(Aspect.AIR, Aspect.FIRE, Aspect.WATER,
                Aspect.EARTH, Aspect.ORDER, Aspect.ENTROPY, Aspect.FLUX);
        for (Aspect aspect : aspects) {
            int tint = TintHelper.opaque(aspect.getColor());
            assertEquals(0xFF, tint >>> 24, "alpha for " + aspect.getTag());
            assertEquals(aspect.getColor() & 0xFFFFFF, tint & 0xFFFFFF,
                    "rgb for " + aspect.getTag());
        }
    }
}
