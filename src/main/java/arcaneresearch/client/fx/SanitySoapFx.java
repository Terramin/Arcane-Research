package arcaneresearch.client.fx;

import arcaneresearch.init.ModSounds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

 



public final class SanitySoapFx {

     
    private static final int USE_BUBBLES = 10;
     
    private static final int RELEASE_BUBBLES = 40;

    private SanitySoapFx() {
    }

     
    public static void onUseTick(Level level, LivingEntity entity) {
        RandomSource random = level.getRandom();

        if (random.nextFloat() < 0.2F) {
            level.playLocalSound(
                    entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.1F,
                    1.5F + random.nextFloat() * 0.2F, false
            );
        }

        AABB box = entity.getBoundingBox();
        double minY = box.minY;
        double height = entity.getBbHeight();
        double baseX = entity.getX() - 0.5F;
        double baseZ = entity.getZ() - 0.5F;

        for (int a = 0; a < USE_BUBBLES; a++) {
            FXDispatcher.INSTANCE.crucibleBubble(
                    (float) (baseX + random.nextFloat()),
                    (float) (minY + random.nextFloat() * height),
                    (float) (baseZ + random.nextFloat()),
                    1.0F, 0.8F, 0.9F
            );
        }
    }

     
    public static void onRelease(Level level, Player player) {
        level.playLocalSound(
                player.getX(), player.getY(), player.getZ(),
                ModSounds.CRAFT_START.get(), SoundSource.PLAYERS, 0.25F, 1.0F, false
        );

        RandomSource random = level.getRandom();
        AABB box = player.getBoundingBox();
        double minY = box.minY;
        double height = player.getBbHeight();
        double baseX = player.getX() - 0.5F;
        double baseZ = player.getZ() - 0.5F;

        for (int a = 0; a < RELEASE_BUBBLES; a++) {
            FXDispatcher.INSTANCE.crucibleBubble(
                    (float) (baseX + random.nextFloat() * 1.5F),
                    (float) (minY + random.nextFloat() * height),
                    (float) (baseZ + random.nextFloat() * 1.5F),
                    1.0F, 0.7F, 0.9F
            );
        }
    }
}
