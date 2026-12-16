package arcaneresearch.common.blocks.aura;
import arcaneresearch.common.tiles.aura.AuraTotemPoleTile;
import arcaneresearch.common.tiles.aura.AuraTotemPullTile;
import arcaneresearch.common.tiles.aura.AuraTotemPushTile;
import arcaneresearch.common.tiles.aura.AuraTotemTile;
import arcaneresearch.common.tiles.aura.EldritchAltarTile;
import arcaneresearch.common.tiles.aura.EldritchCapTile;
import arcaneresearch.common.tiles.aura.EldritchCrabTile;
import arcaneresearch.common.tiles.aura.EldritchLockTile;
import arcaneresearch.common.tiles.aura.EldritchObeliskTile;
import arcaneresearch.common.tiles.aura.EldritchPortalTile;
import arcaneresearch.common.tiles.aura.EldritchTrapTile;
import arcaneresearch.common.tiles.aura.NodeConverterTile;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.tiles.aura.*;
public class AuraBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Arcaneresearch.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AuraNodeTile>> AURA_NODE =
            register("aura_node", () ->
                    make(AuraBlockEntities::createNodeTile,
                            AuraBlocks.AURA_NODE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWarpwoodLogKnot>> WARPWOOD_LOG_KNOT_NODE =
            register("warpwood_log_knot", () ->
                    make(AuraBlockEntities::createWarpwoodKnotTile,
                            arcaneresearch.init.ModBlocks.WARPWOOD_LOG_KNOT.get(),
                            arcaneresearch.init.ModBlocks.GREATWOOD_LOG_KNOT.get(),
                            arcaneresearch.init.ModBlocks.SILVERWOOD_LOG_KNOT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileJarNode>> JAR_NODE =
            register("jar_node", () ->
                    make(AuraBlockEntities::createJarTile,
                            AuraBlocks.JAR_NODE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StabilizerTile>> STABILIZER_TILE =
            register("node_stabilizer", () ->
                    make(AuraBlockEntities::createStabilizerTile,
                                    AuraBlocks.STABILIZER.get(), AuraBlocks.STABILIZER_ADVANCED.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileNodeEnergized>> ENERGIZED_NODE =
            register("energized_node", () ->
                    make(AuraBlockEntities::createEnergizedTile,
                            AuraBlocks.ENERGIZED_NODE.get(), AuraBlocks.AIRY.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransducerTile>> TRANSDUCER_TILE =
            register("node_transducer", () ->
                    make(AuraBlockEntities::createTransducerTile,
                            AuraBlocks.TRANSDUCER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.AuraTotemTile>> AURA_TOTEM =
            register("aura_totem", () ->
                    make(AuraBlockEntities::createAuraTotem,
                            AuraBlocks.AURA_TOTEM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.AuraTotemPullTile>> AURA_TOTEM_PULL =
            register("aura_totem_pull", () ->
                    make(AuraBlockEntities::createAuraTotemPull,
                            AuraBlocks.AURA_TOTEM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.AuraTotemPushTile>> AURA_TOTEM_PUSH =
            register("aura_totem_push", () ->
                    make(AuraBlockEntities::createAuraTotemPush,
                            AuraBlocks.AURA_TOTEM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.AuraTotemPoleTile>> AURA_TOTEM_POLE =
            register("aura_totem_pole", () ->
                    make(AuraBlockEntities::createAuraTotemPole,
                            AuraBlocks.AURA_TOTEM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchAltarTile>> ELDRITCH_ALTAR =
            register("eldritch_altar", () ->
                    make(AuraBlockEntities::createEldritchAltar,
                            AuraBlocks.ELDRITCH_ALTAR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.NodeConverterTile>> NODE_CONVERTER =
            register("node_converter", () ->
                    make(AuraBlockEntities::createNodeConverter,
                            AuraBlocks.NODE_CONVERTER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.VisRelayTile>> VIS_RELAY =
            register("vis_relay", () ->
                    make(AuraBlockEntities::createVisRelay,
                            AuraBlocks.VIS_RELAY.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchPortalTile>> ELDRITCH_PORTAL =
            register("eldritch_portal", () ->
                    make(AuraBlockEntities::createEldritchPortal,
                            AuraBlocks.ELDRITCH_PORTAL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchTrapTile>> ELDRITCH_TRAP =
            register("eldritch_trap", () ->
                    make(AuraBlockEntities::createEldritchTrap,
                            AuraBlocks.ELDRITCH_TRAP.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchCrabTile>> ELDRITCH_CRAB =
            register("eldritch_crab", () ->
                    make(AuraBlockEntities::createEldritchCrab,
                            AuraBlocks.ELDRITCH_CRAB.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchObeliskTile>> ELDRITCH_OBELISK =
            register("eldritch_obelisk", () ->
                    make(AuraBlockEntities::createEldritchObelisk,
                            AuraBlocks.ELDRITCH_OBELISK.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchCapTile>> ELDRITCH_CAP =
            register("eldritch_cap", () ->
                    make(AuraBlockEntities::createEldritchCap,
                            AuraBlocks.ELDRITCH_CAP.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchLockTile>> ELDRITCH_LOCK =
            register("eldritch_lock", () ->
                    make(AuraBlockEntities::createEldritchLock,
                            AuraBlocks.ELDRITCH_LOCK.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<arcaneresearch.common.tiles.aura.EldritchNothingTile>> ELDRITCH_NOTHING =
            register("eldritch_nothing", () ->
                    make(AuraBlockEntities::createEldritchNothing,
                            arcaneresearch.init.ModBlocks.ELDRITCH_NOTHING.get()));
    private AuraBlockEntities() {
    }

     
    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntityType<T> make(
            BlockEntityType.BlockEntitySupplier<T> supplier, net.minecraft.world.level.block.Block... blocks) {
        return new BlockEntityType<>(supplier, java.util.Set.of(blocks));
    }

    @SuppressWarnings("unchecked")
    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> register(
            String name, java.util.function.Supplier<BlockEntityType<T>> supplier) {
        return (DeferredHolder<BlockEntityType<?>, BlockEntityType<T>>) (DeferredHolder<?, ?>) BLOCK_ENTITIES.register(name, supplier);
    }
    private static StabilizerTile createStabilizerTile(net.minecraft.core.BlockPos pos,
                                                       net.minecraft.world.level.block.state.BlockState state) {
        return new StabilizerTile(STABILIZER_TILE.get(), pos, state);
    }
    private static TileNodeEnergized createEnergizedTile(net.minecraft.core.BlockPos pos,
                                                         net.minecraft.world.level.block.state.BlockState state) {
        return new TileNodeEnergized(ENERGIZED_NODE.get(), pos, state);
    }
    private static TransducerTile createTransducerTile(net.minecraft.core.BlockPos pos,
                                                       net.minecraft.world.level.block.state.BlockState state) {
        return new TransducerTile(TRANSDUCER_TILE.get(), pos, state);
    }
    private static AuraNodeTile createNodeTile(net.minecraft.core.BlockPos pos,
                                               net.minecraft.world.level.block.state.BlockState state) {
        return new AuraNodeTile(AURA_NODE.get(), pos, state);
    }

    private static TileWarpwoodLogKnot createWarpwoodKnotTile(net.minecraft.core.BlockPos pos,
                                                              net.minecraft.world.level.block.state.BlockState state) {
        return new TileWarpwoodLogKnot(WARPWOOD_LOG_KNOT_NODE.get(), pos, state);
    }
    private static TileJarNode createJarTile(net.minecraft.core.BlockPos pos,
                                              net.minecraft.world.level.block.state.BlockState state) {
        return new TileJarNode(JAR_NODE.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.AuraTotemTile createAuraTotem(net.minecraft.core.BlockPos pos,
                                                                      net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.AuraTotemTile(AURA_TOTEM.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.AuraTotemPullTile createAuraTotemPull(net.minecraft.core.BlockPos pos,
                                                                              net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.AuraTotemPullTile(AURA_TOTEM_PULL.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.AuraTotemPushTile createAuraTotemPush(net.minecraft.core.BlockPos pos,
                                                                              net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.AuraTotemPushTile(AURA_TOTEM_PUSH.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.AuraTotemPoleTile createAuraTotemPole(net.minecraft.core.BlockPos pos,
                                                                              net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.AuraTotemPoleTile(AURA_TOTEM_POLE.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.EldritchAltarTile createEldritchAltar(net.minecraft.core.BlockPos pos,
                                                                              net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchAltarTile(ELDRITCH_ALTAR.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.NodeConverterTile createNodeConverter(net.minecraft.core.BlockPos pos,
                                                                               net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.NodeConverterTile(NODE_CONVERTER.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.VisRelayTile createVisRelay(net.minecraft.core.BlockPos pos,
                                                                               net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.VisRelayTile(VIS_RELAY.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.EldritchPortalTile createEldritchPortal(net.minecraft.core.BlockPos pos,
                                                                                 net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchPortalTile(ELDRITCH_PORTAL.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.EldritchTrapTile createEldritchTrap(net.minecraft.core.BlockPos pos,
                                                                            net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchTrapTile(ELDRITCH_TRAP.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.EldritchCrabTile createEldritchCrab(net.minecraft.core.BlockPos pos,
                                                                            net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchCrabTile(ELDRITCH_CRAB.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.EldritchObeliskTile createEldritchObelisk(net.minecraft.core.BlockPos pos,
                                                                                 net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchObeliskTile(ELDRITCH_OBELISK.get(), pos, state);
    }
    private static arcaneresearch.common.tiles.aura.EldritchCapTile createEldritchCap(net.minecraft.core.BlockPos pos,
                                                                          net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchCapTile(ELDRITCH_CAP.get(), pos, state);
    }

    private static arcaneresearch.common.tiles.aura.EldritchLockTile createEldritchLock(net.minecraft.core.BlockPos pos,
                                                                            net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchLockTile(ELDRITCH_LOCK.get(), pos, state);
    }

    private static arcaneresearch.common.tiles.aura.EldritchNothingTile createEldritchNothing(net.minecraft.core.BlockPos pos,
                                                                                  net.minecraft.world.level.block.state.BlockState state) {
        return new arcaneresearch.common.tiles.aura.EldritchNothingTile(ELDRITCH_NOTHING.get(), pos, state);
    }
}
