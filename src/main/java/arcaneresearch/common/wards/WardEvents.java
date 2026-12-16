package arcaneresearch.common.wards;

import arcaneresearch.Arcaneresearch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;





@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class WardEvents {
    private WardEvents() {
    }

     
    @SubscribeEvent
    public static void onBlockBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)
                || !WardManager.isWarded(serverLevel, event.getPos())) {
            return;
        }
        if (!event.getPlayer().isCreative()) {
            event.setCanceled(true);
            return;
        }
        WardStorage storage = WardManager.get(serverLevel);
        if (storage.forceRemove(event.getPos())) {
            WardManager.syncRemove(serverLevel, event.getPos(), null);
        }
    }

     
    @SubscribeEvent
    public static void onPiston(net.neoforged.neoforge.event.level.PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        WardStorage storage = WardManager.get(serverLevel);
        if (storage.isWarded(event.getPos()) || storage.isWarded(event.getFaceOffsetPos())) {
            event.setCanceled(true);
            return;
        }
        net.minecraft.world.level.block.piston.PistonStructureResolver resolver = event.getStructureHelper();
        if (resolver != null) {
            for (net.minecraft.core.BlockPos pushed : resolver.getToPush()) {
                if (storage.isWarded(pushed)) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
    }

     
    @SubscribeEvent
    public static void onEntityDestroy(net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel
                && WardManager.isWarded(serverLevel, event.getPos())) {
            event.setCanceled(true);
        }
    }

     
    @SubscribeEvent
    public static void onExplosion(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        WardStorage storage = WardManager.get(serverLevel);
        if (!storage.entries().isEmpty()) {
            event.getAffectedBlocks().removeIf(storage::isWarded);
        }
    }

     
    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        WardEntry entry = WardManager.getEntry(serverLevel, event.getPos());
        if (entry != null && !entry.isOwnedBy(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.level() instanceof ServerLevel level) {
            WardManager.syncFull(level, player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.level() instanceof ServerLevel level) {
            WardManager.syncFull(level, player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        WardControlState.clear(event.getEntity());
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.getGameTime() % 20L != 0L) {
            return;
        }
        WardStorage storage = WardManager.get(level);


        java.util.List<net.minecraft.core.BlockPos> stale = new java.util.ArrayList<>();
        for (net.minecraft.core.BlockPos pos : storage.entries().keySet()) {
            if (level.isLoaded(pos) && level.getBlockState(pos).isAir()) {
                stale.add(pos);
            }
        }
        for (net.minecraft.core.BlockPos pos : stale) {
            WardEntry entry = storage.get(pos);
            if (storage.forceRemove(pos)) {
                WardManager.syncRemove(level, pos, entry);
            }
        }
    }
}
