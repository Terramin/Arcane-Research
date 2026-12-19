package arcaneresearch.client;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModFluids;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Vector4f;

/**
 * Client-side fluid extensions ported from the 1.20.1 fluid types.
 * <p>
 * The fog colors are the ones the 1.20.1 {@code IClientFluidTypeExtensions}
 * applied while the camera was inside the fluid. Tints are handled by the
 * fluid models in {@link ClientFluidModels}.
 */
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ClientFluidExtensions {

    private ClientFluidExtensions() {
    }

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        // 0xF0440099
        event.registerFluid(new FogColor(0x44 / 255.0f, 0.0f, 0x99 / 255.0f),
                ModFluids.LIQUID_DEATH.get());
        // 0x77FFCCAA
        event.registerFluid(new FogColor(1.0f, 0xCC / 255.0f, 0xAA / 255.0f),
                ModFluids.PURIFYING_FLUID.get());
        // 0x3F76E4, the water fog color used by the liquid aspect
        event.registerFluid(new FogColor(0x3F / 255.0f, 0x76 / 255.0f, 0xE4 / 255.0f),
                ModFluids.LIQUID_ASPECT.get());
    }

    private record FogColor(float red, float green, float blue) implements IClientFluidExtensions {
        @Override
        public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance,
                                   float darkenWorldAmount, Vector4f fluidFogColor) {
            fluidFogColor.set(red, green, blue, fluidFogColor.w);
        }
    }
}
