package arcaneresearch.common.lib.events;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.event.RiftJarVoidItemEvent;
import arcaneresearch.common.blocks.essentia.BlockRiftJarItem;
import arcaneresearch.common.entities.EntityRiftJarItem;

/**
 * Runtime glue for the Rift in a Jar: swaps dropped rift jars for the custom
 * item entity and handles the jar's void inventory destroying its own block.
 */
@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RiftJarEvents {
    private RiftJarEvents() {
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ItemEntity item)
                || item instanceof EntityRiftJarItem) {
            return;
        }
        ItemStack stack = item.getItem();
        if (!(stack.getItem() instanceof BlockRiftJarItem)
                || !BlockRiftJarItem.hasRift(stack)) {
            return;
        }
        EntityRiftJarItem replacement = new EntityRiftJarItem(event.getLevel(),
                item.getX(), item.getY(), item.getZ(), stack.copy());
        replacement.setDeltaMovement(item.getDeltaMovement());
        event.setCanceled(true);
        event.getLevel().addFreshEntity(replacement);
    }

    @SubscribeEvent
    public static void onItemVoid(RiftJarVoidItemEvent event) {
        if (event.isSimulated()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BlockRiftJarItem)
                || !BlockRiftJarItem.hasRift(stack)) {
            return;
        }
        Level level = event.getWorld();
        net.minecraft.core.BlockPos pos = event.getPosition();
        level.destroyBlock(pos, false);
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                3.0f, Level.ExplosionInteraction.NONE);
        EntityRiftJarItem.spawnWisp(level, net.minecraft.world.phys.Vec3.atCenterOf(pos));
    }
}
