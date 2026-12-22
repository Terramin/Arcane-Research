package arcaneresearch.common.lib.events;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.event.RiftJarVoidItemEvent;
import arcaneresearch.common.blocks.essentia.BlockRiftJarItem;
import arcaneresearch.common.entities.EntityRiftJarItem;





@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class RiftJarEvents {
    static {
        RiftJarVoidItemEvent.BUS.addListener(RiftJarEvents::onItemVoid);
    }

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
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BlockRiftJarItem)
                || !BlockRiftJarItem.hasRift(stack)) {
            return;
        }
        Level level = event.getWorld();
        net.minecraft.core.BlockPos pos = event.getPosition();
        net.neoforged.neoforge.transfer.transaction.TransactionContext transaction = event.getTransaction();
        if (transaction == null) {
            if (event.isSimulated()) {
                return;
            }
            destroyJar(level, pos);
            return;
        }
        // The insert may still be rolled back (a simulated probe), so the
        // destructive part is deferred to the commit of the root transaction.
        new net.neoforged.neoforge.transfer.transaction.SnapshotJournal<Void>() {
            @Override
            protected Void createSnapshot() {
                return null;
            }

            @Override
            protected void revertToSnapshot(Void snapshot) {
            }

            @Override
            protected void onRootCommit(Void originalState) {
                destroyJar(level, pos);
            }
        }.updateSnapshots(transaction);
    }

    private static void destroyJar(Level level, net.minecraft.core.BlockPos pos) {
        level.destroyBlock(pos, false);
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                3.0f, Level.ExplosionInteraction.NONE);
        EntityRiftJarItem.spawnWisp(level, net.minecraft.world.phys.Vec3.atCenterOf(pos));
    }
}
