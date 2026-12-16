package arcaneresearch.client;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.entity.EmberRenderer;
import arcaneresearch.client.renderers.entity.FireBatRenderer;
import arcaneresearch.client.renderers.entity.FrostShardRenderer;
import arcaneresearch.client.renderers.entity.NoProjectileRenderer;
import arcaneresearch.client.renderers.entity.PrimalOrbRenderer;
import arcaneresearch.client.renderers.entity.ShockOrbRenderer;
import arcaneresearch.client.renderers.tile.AuraNodeRenderer;
import arcaneresearch.client.renderers.tile.EldritchLockRenderer;
import arcaneresearch.client.renderers.tile.EldritchNothingRenderer;
import arcaneresearch.client.renderers.tile.JarNodeRenderer;
import arcaneresearch.common.blocks.aura.AuraBlockEntities;
import arcaneresearch.common.entities.WandEntities;
import arcaneresearch.common.lib.compat.RegistryObject;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class WandClientSetup {
    public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(Arcaneresearch.MODID);
    public static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(Arcaneresearch.MODID);

    static {
        registerEntity(WandEntities.EMBER, EmberRenderer::new);
        registerEntity(WandEntities.EXPLOSIVE_ORB, NoProjectileRenderer::new);
        registerEntity(WandEntities.FROST_SHARD, FrostShardRenderer::new);
        registerEntity(WandEntities.SHOCK_ORB, ShockOrbRenderer::new);
        registerEntity(WandEntities.PRIMAL_ORB, PrimalOrbRenderer::new);
        registerEntity(WandEntities.PECH_BLAST, NoProjectileRenderer::new);
        registerEntity(WandEntities.HELLBAT, rawProvider((EntityRendererProvider) FireBatRenderer::new));

        registerBlockEntity(AuraBlockEntities.AURA_NODE, AuraNodeRenderer::new);
        registerBlockEntity(AuraBlockEntities.WARPWOOD_LOG_KNOT_NODE, rawProvider((BlockEntityRendererProvider) AuraNodeRenderer::new));
        registerBlockEntity(AuraBlockEntities.JAR_NODE, JarNodeRenderer::new);
        registerBlockEntity(AuraBlockEntities.ELDRITCH_LOCK, EldritchLockRenderer::new);
        registerBlockEntity(AuraBlockEntities.ELDRITCH_NOTHING, EldritchNothingRenderer::new);
    }

    private WandClientSetup() {
    }

    public static void register(IEventBus modBus) {
        ENTITY_RENDERERS.register(modBus);
        BLOCK_ENTITY_RENDERERS.register(modBus);
    }

    private static <E extends Entity> void registerEntity(RegistryObject<EntityType<E>> type, EntityRendererProvider<E> provider) {
        ENTITY_RENDERERS.register(type.holder().unwrapKey().orElseThrow().identifier().getPath(), () -> provider);
    }

    private static <B extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntity(
            DeferredHolder<BlockEntityType<?>, ? extends BlockEntityType<? extends B>> type, BlockEntityRendererProvider<B, S> provider) {
        BLOCK_ENTITY_RENDERERS.register(type.getId().getPath(), () -> provider);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends Entity> EntityRendererProvider<T> rawProvider(EntityRendererProvider provider) {
        return (EntityRendererProvider<T>) provider;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <B extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRendererProvider<B, S> rawProvider(BlockEntityRendererProvider provider) {
        return (BlockEntityRendererProvider<B, S>) provider;
    }
}
