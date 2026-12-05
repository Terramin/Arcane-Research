package arcaneresearch.common.lib.events;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
import arcaneresearch.common.entities.monster.EntityMindSpider;
import arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.misc.PacketMiscEvent;
import arcaneresearch.message.api.StoryMessage;
import arcaneresearch.message.api.StoryTellingAPI;
import arcaneresearch.init.ModEffects;
import arcaneresearch.init.ModEntities;

import java.util.List;

public class WarpEvents {
    public static void checkWarpEvent(Player player) {
        if (player.level().isClientSide) return;
        IPlayerWarp wc = ArcaneresearchCapabilities.getWarp(player);
        if (wc == null) return;
        ArcaneresearchApi.internalMethods.addWarpToPlayer(player, -1, IPlayerWarp.EnumWarpType.TEMPORARY);
        int tw = wc.get(IPlayerWarp.EnumWarpType.TEMPORARY);
        int nw = wc.get(IPlayerWarp.EnumWarpType.NORMAL);
        int pw = wc.get(IPlayerWarp.EnumWarpType.PERMANENT);
        int warp = tw + nw + pw;
        int actualwarp = pw + nw;
        int gearWarp = getWarpFromGear(player);
        warp += gearWarp;
        int warpCounter = wc.getCounter();
        int r = player.level().random.nextInt(100);
        if (warpCounter > 0 && warp > 0 && r <= Math.sqrt(warpCounter)) {
            warp = Math.min(100, (warp + warp + warpCounter) / 3);
            warpCounter = arcaneresearch.common.lib.utils.WarpRules.nextCounter(
                    warpCounter, gearWarp);
            wc.setCounter(warpCounter);
            int eff = player.level().random.nextInt(warp) + gearWarp;
            net.minecraft.world.item.ItemStack helm = player.getInventory().armor.get(3);
            if (helm.getItem() instanceof arcaneresearch.common.items.armor.ItemFortressArmor
                    && arcaneresearch.common.items.armor.ItemFortressArmor.hasMask(helm)
                    && arcaneresearch.common.items.armor.ItemFortressArmor.getMaskType(helm) == 0) {
                eff -= 2 + player.level().random.nextInt(4);
            }
            if (player instanceof ServerPlayer serverPlayer) {
                PacketHandler.sendToPlayer(new PacketMiscEvent(PacketMiscEvent.WARP_EVENT), serverPlayer);
            }
            if (eff > 0) {
                triggerWarpEffect(player, eff, warp, nw);
            }
            if (actualwarp > 10 && !ArcaneresearchCapabilities.knowsResearch(player, "BATHSALTS")
                    && !ArcaneresearchCapabilities.knowsResearch(player, "!BATHSALTS")) {
                sendWarpText(player, 8);
                ArcaneresearchApi.internalMethods.completeResearch(player, "!BATHSALTS");
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            wc.sync(serverPlayer);
        }
    }

    /**
     * Grants the warp-gated lore research deterministically. Unlike the random
     * warp event above, this runs on every scheduled check, so reaching the
     * threshold can never be missed because of an unlucky die roll, an empty
     * warp counter, wuss mode or a warp ward.
     */
    public static void checkWarpResearch(Player player) {
        if (player.level().isClientSide) return;
        if (ArcaneresearchApi.internalMethods == null) return;
        IPlayerWarp wc = ArcaneresearchCapabilities.getWarp(player);
        if (wc == null) return;

        // Only permanent and normal warp count - temporary warp and gear warp
        // are deliberately excluded, exactly as in the original warp event.
        int actualwarp = wc.get(IPlayerWarp.EnumWarpType.PERMANENT)
                + wc.get(IPlayerWarp.EnumWarpType.NORMAL);
        grantWarpResearch(player, actualwarp);
    }

    private static void grantWarpResearch(Player player, int actualwarp) {
        // Strict '>' thresholds are intentional: 26+ / 51+ is required.
        if (actualwarp > 25 && !ArcaneresearchCapabilities.knowsResearchStrict(player, "ELDRITCHMINOR")) {
            ArcaneresearchApi.internalMethods.completeResearch(player, "ELDRITCHMINOR");
        }
        if (actualwarp > 50 && !ArcaneresearchCapabilities.knowsResearchStrict(player, "ELDRITCHMAJOR")) {
            ArcaneresearchApi.internalMethods.completeResearch(player, "ELDRITCHMAJOR");
        }
    }

    /**
     * Removes milk from an effect's curative items. Hunger additionally gets
     * bread and zombie brain as the only cures, exactly as in the 1.12.2 tables.
     */
    private static MobEffectInstance warpEffect(MobEffectInstance effect, boolean hunger) {
        return arcaneresearch.common.lib.utils.WarpRules.applyWarpCuratives(effect, hunger);
    }

    private static void triggerWarpEffect(Player player, int eff, int warp, int nw) {
        Level level = player.level();
        if (eff <= 4) {
            if (!arcaneresearch.common.config.ModConfig.CONFIG_GRAPHICS.nostress) {
                level.playSound(null, player.blockPosition(), SoundEvents.CREEPER_PRIMED,
                        SoundSource.AMBIENT, 1.0f, 0.5f);
            }
        } else if (eff <= 8) {
            if (!arcaneresearch.common.config.ModConfig.CONFIG_GRAPHICS.nostress) {
                double rx = player.getX() + (level.random.nextFloat() - level.random.nextFloat()) * 10.0f;
                double ry = player.getY() + (level.random.nextFloat() - level.random.nextFloat()) * 10.0f;
                double rz = player.getZ() + (level.random.nextFloat() - level.random.nextFloat()) * 10.0f;
                level.playSound(null, rx, ry, rz, SoundEvents.GENERIC_EXPLODE,
                        SoundSource.AMBIENT, 4.0f, (1.0f + (level.random.nextFloat() - level.random.nextFloat()) * 0.2f) * 0.7f);
            }
        } else if (eff <= 12) {
            sendWarpText(player, 11);
        } else if (eff <= 16) {
            MobEffectInstance pe = warpEffect(new MobEffectInstance(ModEffects.VIS_EXHAUST.get(),
                    5000, Math.min(3, warp / 15), true, true), false);
            try {
                player.addEffect(pe);
            } catch (Exception ignored) {
            }
            sendWarpText(player, 1);
        } else if (eff <= 20) {
            MobEffectInstance pe = warpEffect(new MobEffectInstance(ModEffects.THAUMARHIA.get(),
                    Math.min(32000, 10 * warp), 0, true, true), false);
            try {
                player.addEffect(pe);
            } catch (Exception ignored) {
            }
            sendWarpText(player, 15);
        } else if (eff <= 24) {
            MobEffectInstance pe = warpEffect(new MobEffectInstance(ModEffects.UNNATURAL_HUNGER.get(),
                    5000, Math.min(3, warp / 15), true, true), true);
            try {
                player.addEffect(pe);
            } catch (Exception ignored) {
            }
            sendWarpText(player, 2);
        } else if (eff <= 28) {
            sendWarpText(player, 12);
        } else if (eff <= 32) {
            spawnMist(player, warp, 1);
        } else if (eff <= 36) {
            try {
                player.addEffect(new MobEffectInstance(ModEffects.BLURRED_VISION.get(), Math.min(32000, 10 * warp), 0, true, true));
            } catch (Exception ignored) {
            }
        } else if (eff <= 40) {
            MobEffectInstance pe = warpEffect(new MobEffectInstance(ModEffects.SUN_SCORNED.get(),
                    5000, Math.min(3, warp / 15), true, true), false);
            try {
                player.addEffect(pe);
            } catch (Exception ignored) {
            }
            sendWarpText(player, 5);
        } else if (eff <= 44) {
            try {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1200, Math.min(3, warp / 15), true, true));
            } catch (Exception ignored) {
            }
            sendWarpText(player, 9);
        } else if (eff <= 48) {
            MobEffectInstance pe = warpEffect(new MobEffectInstance(ModEffects.INFECTIOUS_VIS_EXHAUST.get(),
                    6000, Math.min(3, warp / 15), true, true), false);
            try {
                player.addEffect(pe);
            } catch (Exception ignored) {
            }
            sendWarpText(player, 1);
        } else if (eff <= 52) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, Math.min(40 * warp, 6000), 0, true, true));
            sendWarpText(player, 10);
        } else if (eff <= 56) {
            MobEffectInstance pe = warpEffect(new MobEffectInstance(ModEffects.DEATH_GAZE.get(),
                    6000, Math.min(3, warp / 15), true, true), false);
            try {
                player.addEffect(pe);
            } catch (Exception ignored) {
            }
            sendWarpText(player, 4);
        } else if (eff <= 60) {
            suddenlySpiders(player, warp, false);
        } else if (eff <= 64) {
            sendWarpText(player, 13);
        } else if (eff <= 68) {
            spawnMist(player, warp, warp / 30);
        } else if (eff <= 72) {
            try {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, Math.min(32000, 5 * warp), 0, true, true));
            } catch (Exception ignored) {
            }
        } else if (eff == 76) {
            if (nw > 0) {
                ArcaneresearchApi.internalMethods.addWarpToPlayer(player, -1, IPlayerWarp.EnumWarpType.NORMAL);
            }
            sendWarpText(player, 14);
        } else if (eff <= 80) {
            MobEffectInstance pe = warpEffect(new MobEffectInstance(ModEffects.UNNATURAL_HUNGER.get(),
                    6000, Math.min(3, warp / 15), true, true), true);
            try {
                player.addEffect(pe);
            } catch (Exception ignored) {
            }
            sendWarpText(player, 2);
        } else if (eff <= 88) {
            spawnPortal(player);
        } else if (eff <= 92) {
            suddenlySpiders(player, warp, true);
        } else {
            spawnMist(player, warp, warp / 15);
        }
    }

    private static void spawnMist(Player player, int warp, int guardian) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(new PacketMiscEvent(PacketMiscEvent.MIST_EVENT), serverPlayer);
        }
        if (guardian > 0) {
            guardian = Math.min(8, guardian);
            for (int a = 0; a < guardian; ++a) {
                spawnGuardian(player);
            }
        }
        sendWarpText(player, 6);
    }

    private static void spawnPortal(Player player) {
        Level level = player.level();
        EntityCultistPortalLesser portal = new EntityCultistPortalLesser(ModEntities.CULTIST_PORTAL_LESSER.get(), level);
        int i = Mth.floor(player.getX());
        int j = Mth.floor(player.getY());
        int k = Mth.floor(player.getZ());
        for (int l = 0; l < 50; ++l) {
            int i2 = i + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
            int j2 = j + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
            int k2 = k + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
            BlockPos pos = new BlockPos(i2, j2, k2);
            portal.setPos(i2 + 0.5, j2 + 1.0, k2 + 0.5);
            if (level.getBlockState(pos.below()).isSolidRender(level, pos.below())
                    && level.noCollision(portal)
                    && !level.containsAnyLiquid(portal.getBoundingBox())) {
                portal.finalizeSpawn(
                        (net.minecraft.server.level.ServerLevel) level,
                        level.getCurrentDifficultyAt(pos),
                        net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED,
                        null, null);
                level.addFreshEntity(portal);
                sendWarpText(player, 16);
                break;
            }
        }
    }

    private static void spawnGuardian(Player player) {
        Level level = player.level();
        EntityEldritchGuardian guardian = new EntityEldritchGuardian(ModEntities.ELDRITCH_GUARDIAN.get(), level);
        int i = Mth.floor(player.getX());
        int j = Mth.floor(player.getY());
        int k = Mth.floor(player.getZ());
        for (int l = 0; l < 50; ++l) {
            int i2 = i + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
            int j2 = j + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
            int k2 = k + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
            BlockPos pos = new BlockPos(i2, j2, k2);
            if (level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
                guardian.setPos(i2, j2, k2);
                if (level.noCollision(guardian)
                        && !level.containsAnyLiquid(guardian.getBoundingBox())) {
                    guardian.setTarget(player);
                    level.addFreshEntity(guardian);
                    break;
                }
            }
        }
    }

    private static void suddenlySpiders(Player player, int warp, boolean real) {
        Level level = player.level();
        int spawns = Math.min(50, warp);
        for (int a = 0; a < spawns; ++a) {
            EntityMindSpider spider = new EntityMindSpider(ModEntities.MIND_SPIDER.get(), level);
            int i = Mth.floor(player.getX());
            int j = Mth.floor(player.getY());
            int k = Mth.floor(player.getZ());
            boolean success = false;
            for (int l = 0; l < 50; ++l) {
                int i2 = i + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
                int j2 = j + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
                int k2 = k + Mth.nextInt(level.random, 7, 24) * Mth.nextInt(level.random, -1, 1);
                BlockPos pos = new BlockPos(i2, j2, k2);
                if (level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
                    spider.setPos(i2, j2, k2);
                    if (level.noCollision(spider)
                            && !level.containsAnyLiquid(spider.getBoundingBox())) {
                        success = true;
                        break;
                    }
                }
            }
            if (success) {
                spider.setTarget(player);
                if (!real) {
                    spider.setViewer(player.getName().getString());
                    spider.setHarmless(true);
                }
                level.addFreshEntity(spider);
            }
        }
        sendWarpText(player, 7);
    }

    /** Applies Death Gaze to living entities inside the cone and line of sight. */
    public static void checkDeathGaze(Player player) {
        if (player.level().isClientSide) return;
        MobEffectInstance effect = player.getEffect(ModEffects.DEATH_GAZE.get());
        if (effect == null) return;
        int amplifier = effect.getAmplifier();
        int range = Math.min(8 + amplifier * 3, 24);
        Level level = player.level();
        AABB searchBox = player.getBoundingBox().inflate(range, range, range);
        List<Entity> entities = level.getEntities(player, searchBox);
        Vec3 playerLook = player.getLookAngle();
        Vec3 playerEyes = player.getEyePosition();
        // 0.75 is a cone aperture in radians in the original, not a cosine.
        double[] apex = {playerEyes.x, playerEyes.y, playerEyes.z};
        Vec3 axisEnd = playerLook.scale(range).add(playerEyes);
        double[] axis = {axisEnd.x, axisEnd.y, axisEnd.z};
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity living)) continue;
            if (!entity.isAlive()) continue;
            if (living.hasEffect(MobEffects.WITHER)) continue;
            double[] target = {entity.getX(),
                    entity.getBoundingBox().minY + entity.getBbHeight() / 2, entity.getZ()};
            if (!arcaneresearch.common.lib.utils.WarpVisionRules.isLyingInCone(
                    target, apex, axis, 0.75f)) {
                continue;
            }
            if (level.clip(new ClipContext(playerEyes, entity.getEyePosition(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType()
                    != HitResult.Type.MISS) {
                continue;
            }
            if (entity instanceof Player targetPlayer) {
                if (level.getServer() != null && !level.getServer().isPvpAllowed()) {
                    continue;
                }
            }
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            living.setLastHurtByPlayer(player);
            if (living instanceof PathfinderMob mob) {
                mob.setTarget(player);
            }
        }
    }

    private static int getWarpFromGear(Player player) {
        int w = PlayerEvents.getFinalWarp(player.getMainHandItem(), player);
        for (ItemStack armor : player.getInventory().armor) {
            w += PlayerEvents.getFinalWarp(armor, player);
        }
        final int[] curiosWarp = {0};
        arcaneresearch.common.lib.compat.CuriosCompat.forEachCuriosItem(player,
                stack -> curiosWarp[0] += PlayerEvents.getFinalWarp(stack, player));
        w += curiosWarp[0];
        return w;
    }

    private static void sendWarpText(Player player, int index) {
        if (player instanceof ServerPlayer serverPlayer) {
            net.minecraft.network.chat.Component msg = getWarpText(index);
            StoryTellingAPI.send(new StoryMessage(StoryMessage.NO_TITLE, msg, StoryMessage.NONE,
                    0xFFFFFF, 0xFFFFFF, Math.max(300, msg.getString().length() * 5), 100, false, true), serverPlayer);
        }
    }

    private static net.minecraft.network.chat.Component getWarpText(int index) {
        if (index >= 1 && index <= 16) {
            return net.minecraft.network.chat.Component.literal("§5§o")
                    .append(net.minecraft.network.chat.Component.translatable("warp.text." + index));
        }
        return net.minecraft.network.chat.Component.literal("§5§oThe warp consumes you...");
    }
}
