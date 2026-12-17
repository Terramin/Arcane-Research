package arcaneresearch.client.fx.particles;

import arcaneresearch.Arcaneresearch;
import net.minecraft.client.particle.ParticleRenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class LegacyParticleTypes {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("arcaneresearch_legacy", "ARL");

    private LegacyParticleTypes() {
    }

    @SubscribeEvent
    public static void onRegisterParticleGroups(RegisterParticleGroupsEvent event) {
        event.register(GROUP, LegacyParticleGroup::new);
    }
}
