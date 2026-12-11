package arcaneresearch.common.blocks.devices;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import arcaneresearch.client.renderers.item.RiftMoverItemRenderer;
import java.util.function.Consumer;

/** Block item of both rift mover devices, with their OBJ inventory renderer. */
public class RiftMoverBlockItem extends BlockItem {
    public enum Kind {
        INPUT,
        OUTPUT
    }

    private final Kind kind;

    public RiftMoverBlockItem(Block block, Kind kind) {
        super(block, new Properties());
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private RiftMoverItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new RiftMoverItemRenderer(kind == Kind.INPUT
                            ? arcaneresearch.client.renderers.tile.RiftMoverModels.Kind.INPUT
                            : arcaneresearch.client.renderers.tile.RiftMoverModels.Kind.OUTPUT);
                }
                return renderer;
            }
        });
    }
}
