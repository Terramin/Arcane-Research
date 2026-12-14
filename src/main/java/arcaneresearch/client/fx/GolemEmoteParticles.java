package arcaneresearch.client.fx;

import arcaneresearch.common.golems.EntityArcaneresearchGolem;
import arcaneresearch.common.golems.GolemEmotes;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Client-side particles for golem emotes. Lives in the client package so the common
 * {@link GolemEmotes} never touches client-only classes.
 */
@OnlyIn(Dist.CLIENT)
public final class GolemEmoteParticles {

    private GolemEmoteParticles() {
    }

    public static void spawn(EntityArcaneresearchGolem golem, byte id) {
        double x = golem.getX();
        double y = golem.getY() + golem.getBbHeight() + 0.1;
        double z = golem.getZ();
        RandomSource random = golem.getRandom();
        switch (id) {
            case GolemEmotes.FOLLOW -> FXDispatcher.INSTANCE.drawGenericParticles(x, y, z,
                    0.0, 0.0, 0.0, 1.0f, 1.0f, 1.0f, 0.5f, false,
                    704 + (random.nextBoolean() ? 0 : 3), 3, 1, 6, 0, 2.0f, 0.0f, 1);
            case GolemEmotes.BLOCKED -> FXDispatcher.INSTANCE.drawGenericParticles(x, y, z,
                    0.0, 0.025, 0.0, 0.1f, 1.0f, 1.0f, 0.5f, false, 15, 1, 1, 10, 0, 2.0f, 0.0f, 1);
            case GolemEmotes.CONFUSED -> FXDispatcher.INSTANCE.drawGenericParticles(x, y, z,
                    0.0, 0.05, 0.0, 1.0f, 1.0f, 1.0f, 0.5f, false, 640, 10, 1, 10, 0, 2.0f, 0.0f, 1);
            case GolemEmotes.STAY -> FXDispatcher.INSTANCE.drawGenericParticles(x, y, z,
                    0.0, 0.01, 0.0, 1.0f, 1.0f, 0.1f, 0.5f, false, 14, 1, 1, 20, 0, 2.0f, 0.0f, 1);
            default -> {
                for (int a = 0; a < 5; a++) {
                    FXDispatcher.INSTANCE.drawGenericParticles(x, y, z,
                            random.nextGaussian() * 0.01, random.nextFloat() * 0.02, random.nextGaussian() * 0.01,
                            1.0f, 1.0f, 1.0f, 0.5f, false, 13, 1, 1, 20 + random.nextInt(20), 0,
                            0.3f + random.nextFloat() * 0.4f, 0.0f, 1);
                }
            }
        }
    }
}
