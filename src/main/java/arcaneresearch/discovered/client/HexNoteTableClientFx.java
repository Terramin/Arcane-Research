package arcaneresearch.discovered.client;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.fx.particles.FXGeneric;
import arcaneresearch.discovered.table.HexNoteTableBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

 





@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class HexNoteTableClientFx {

    private HexNoteTableClientFx() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> HexNoteTableBlock.setClientFx(HexNoteTableClientFx::animate));
    }

    private static void animate(Level level, BlockPos pos, RandomSource random) {
        if (!(level instanceof ClientLevel clientLevel)) {
            return;
        }
        double xx = random.nextGaussian() / 2.0;
        double zz = random.nextGaussian() / 2.0;
        double yy = 1.5 + random.nextFloat();
        int a = 40 + random.nextInt(20);

        FXGeneric fb = new FXGeneric(
                clientLevel,
                pos.getX() + 0.5 + xx, pos.getY() + yy, pos.getZ() + 0.5 + zz,
                -xx / a, -(yy - 0.85) / a, -zz / a);
        fb.setMaxAge(a);
        fb.setColor(0.5f + random.nextFloat() * 0.5f,
                0.5f + random.nextFloat() * 0.5f,
                0.5f + random.nextFloat() * 0.5f);
        fb.setAlphaKeyframes(0.0f, 0.25f, 0.5f, 0.75f, 0.0f);
        fb.setParticles(384 + random.nextInt(16), 1, 1);
        fb.setScaleKeyframes((0.8f + random.nextFloat() * 0.3f) * 0.1f, 0.3f * 0.1f);
        fb.setLayer(0);

        Minecraft.getInstance().particleEngine.add(fb);
    }
}
