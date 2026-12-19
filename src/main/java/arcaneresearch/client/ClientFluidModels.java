package arcaneresearch.client;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.lib.liquid.LiquidAspectState;
import arcaneresearch.init.ModFluids;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.client.fluid.FluidTintSources;

public final class ClientFluidModels {
    private ClientFluidModels() {
    }

    public static void register(RegisterFluidModelsEvent event) {
        event.register(ModFluids.LIQUID_DEATH,
                model(id("block/animatedglow"), id("block/animatedglow"), FluidTintSources.constant(0xF0440099)));
        event.register(ModFluids.PURIFYING_FLUID,
                model(Identifier.withDefaultNamespace("block/water_still"),
                        Identifier.withDefaultNamespace("block/water_flow"), FluidTintSources.constant(0x77FFCCAA)));
        event.register(ModFluids.FLUX_GOO,
                model(id("block/flux_goo"), id("block/flux_goo"), FluidTintSources.constant(-1)));
        event.register(ModFluids.LIQUID_ASPECT,
                model(id("block/liquid_aspect_still"), id("block/liquid_aspect_flow"), new LiquidAspectTint()));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static FluidModel.Unbaked model(Identifier still, Identifier flowing, FluidTintSource tint) {
        return new FluidModel.Unbaked(
                new Material(still, true),
                new Material(flowing, true),
                null,
                tint);
    }

    private record LiquidAspectTint() implements FluidTintSource {
        @Override
        public int color(FluidState state) {
            // 0xCC alpha: translucent, but less transparent than water.
            return 0xCCFFFFFF;
        }

        @Override
        public int colorInWorld(FluidState fluidState, BlockState blockState, BlockAndTintGetter level, BlockPos pos) {
            Aspect aspect = LiquidAspectState.getAspect(blockState);
            return aspect == null ? 0xCCFFFFFF : 0xCC000000 | aspect.getColor();
        }
    }
}
