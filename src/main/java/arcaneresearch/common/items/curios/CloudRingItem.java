package arcaneresearch.common.items.curios;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.CommonHooks;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.playerdata.PacketPlayerFlagToServer;
import arcaneresearch.init.ModSounds;
import java.util.HashMap;
import java.util.Objects;

public class CloudRingItem extends EquippableCurioItem {
    private static final HashMap<String, Boolean> jumpList = new HashMap<>();
    public CloudRingItem() {
        super(RegistrationId.item(new Item.Properties())
                .rarity(Rarity.RARE), CurioSlot.RING);
    }
    public static void tickClient(Player player, boolean spacePressed) {
        String name = player.getGameProfile().name();
        if (spacePressed && !jumpList.containsKey(name)) {
            jumpList.put(name, true);
        }
        if (spacePressed && !player.onGround() && !player.isInWater()
                && jumpList.containsKey(name) && jumpList.get(name)) {
            Level level = player.level();
            FXDispatcher.INSTANCE.drawBamf(player.getX(), player.getY() + 0.5D, player.getZ(),
                    1.0F, 1.0F, 1.0F, false, false, Direction.UP);
            level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                    ModSounds.POOF.get(), SoundSource.PLAYERS, 0.1F,
                    1.0F + (float) level.getRandom().nextGaussian() * 0.05F, false);
            jumpList.put(name, false);
            Vec3 motion = player.getDeltaMovement();
            double boost = 0.75D;
            if (player.hasEffect(MobEffects.JUMP_BOOST)) {
                boost += (Objects.requireNonNull(player.getEffect(MobEffects.JUMP_BOOST)).getAmplifier() + 1) * 0.1F;
            }
            player.setDeltaMovement(motion.x, boost, motion.z);
            if (player.isSprinting()) {
                float yaw = player.getYRot() * 0.017453292F;
                Vec3 moved = player.getDeltaMovement();
                player.setDeltaMovement(moved.x - Mth.sin(yaw) * 0.2F, moved.y,
                        moved.z + Mth.cos(yaw) * 0.2F);
            }
            player.fallDistance = 0.0F;
            PacketHandler.sendToServer(new PacketPlayerFlagToServer(
                    PacketPlayerFlagToServer.FLAG_RESET_FALL_DISTANCE));
            CommonHooks.onLivingJump(player);
        }
        if (player.onGround()) {
            jumpList.remove(name);
        }
    }
}
