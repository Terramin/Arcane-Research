package arcaneresearch.common.blocks.devices;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Block item of the Extradimensional Monitor, which also renders its thaumometer meter. */
public class RiftMonitorItem extends BlockItem {
    public RiftMonitorItem(Block block) {
        super(block, new Properties());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private arcaneresearch.client.renderers.item.RiftMonitorItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new arcaneresearch.client.renderers.item.RiftMonitorItemRenderer();
                }
                return renderer;
            }
        });
    }
}
