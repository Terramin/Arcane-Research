package arcaneresearch.client.fx;

import arcaneresearch.common.entities.EntityPortal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PortalChargeFx {
    private static final Map<UUID, Integer> CHARGE = new HashMap<>();
    private static final Map<Integer, Integer> CHARGE_BY_ENTITY = new HashMap<>();

    private PortalChargeFx() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) {
            return;
        }
        Set<UUID> inside = new HashSet<>();
        Set<Integer> insideIds = new HashSet<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof EntityPortal portal)) {
                continue;
            }
            if (portal.isClosing() || portal.tickCount < EntityPortal.OPEN_ANIMATION_TICKS) {
                continue;
            }
            AABB slab = EntityPortal.screenBounds(
                    portal.getX(), portal.getY(), portal.getZ(),
                    portal.getPortalYaw(0f), portal.getPortalWidth(), portal.getPortalHeight());
            for (Player player : level.players()) {
                if (!player.isAlive() || player.isSpectator()) {
                    continue;
                }
                if (player.getBoundingBox().intersects(slab)) {
                    inside.add(player.getUUID());
                    insideIds.add(player.getId());
                }
            }
        }
        for (UUID id : inside) {
            CHARGE.merge(id, 1, Integer::sum);
        }
        CHARGE.keySet().removeIf(u -> !inside.contains(u));
        for (Integer id : insideIds) {
            CHARGE_BY_ENTITY.merge(id, 1, Integer::sum);
        }
        CHARGE_BY_ENTITY.keySet().removeIf(id -> !insideIds.contains(id));
    }

    public static float getAmount(UUID id) {
        if (id == null) {
            return 0.0F;
        }
        return amount(CHARGE.getOrDefault(id, 0));
    }

     



    public static float getAmountById(int entityId) {
        return amount(CHARGE_BY_ENTITY.getOrDefault(entityId, 0));
    }

    private static float amount(int ticks) {
        if (ticks <= 0) {
            return 0.0F;
        }
        float progress = Math.min(ticks / (float) EntityPortal.STAND_TELEPORT_TICKS, 1.0F);
        return 0.25F + 0.75F * progress;
    }
}
