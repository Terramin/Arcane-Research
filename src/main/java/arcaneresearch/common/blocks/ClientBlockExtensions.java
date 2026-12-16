package arcaneresearch.common.blocks;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;




@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ClientBlockExtensions {

    private ClientBlockExtensions() {
    }

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        IClientBlockExtensions noDestroyEffects = new IClientBlockExtensions() {




            @Override
            public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos,
                                             net.minecraft.client.particle.ParticleEngine manager) {
                return true;
            }
        };
        event.registerBlock(noDestroyEffects, AuraBlocks.AURA_NODE.get(), AuraBlocks.ENERGIZED_NODE.get());
    }
}
