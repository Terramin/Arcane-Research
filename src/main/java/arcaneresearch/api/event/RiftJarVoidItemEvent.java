package arcaneresearch.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import arcaneresearch.api.capabilities.IRiftJar;





public class RiftJarVoidItemEvent extends Event implements ICancellableEvent {
    public static final ModEventBus<RiftJarVoidItemEvent> BUS = ModEventBus.create(RiftJarVoidItemEvent.class);
     
    protected final ItemStack stack;
    protected final IRiftJar jar;
    protected final Level world;
    protected final BlockPos pos;
    protected final boolean simulate;
    @javax.annotation.Nullable
    protected final net.neoforged.neoforge.transfer.transaction.TransactionContext transaction;

    public RiftJarVoidItemEvent(ItemStack toVoid, IRiftJar jarCap, Level jarWorld,
                                BlockPos jarPos, boolean simulated) {
        this(toVoid, jarCap, jarWorld, jarPos, simulated, null);
    }

    public RiftJarVoidItemEvent(ItemStack toVoid, IRiftJar jarCap, Level jarWorld,
                                BlockPos jarPos, boolean simulated,
                                @javax.annotation.Nullable net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
        this.stack = toVoid;
        this.jar = jarCap;
        this.world = jarWorld;
        this.pos = jarPos;
        this.simulate = simulated;
        this.transaction = transaction;
    }

    public ItemStack getItemStack() {
        return stack;
    }

    public IRiftJar getRiftJar() {
        return jar;
    }

    public Level getWorld() {
        return world;
    }

    public BlockPos getPosition() {
        return pos;
    }

    public boolean isSimulated() {
        return simulate;
    }

    /**
     * The transfer transaction this insertion belongs to, or null for direct
     * (non-transactional) calls. Side effects that touch the world should be
     * deferred to this transaction's commit instead of running eagerly.
     */
    public @javax.annotation.Nullable net.neoforged.neoforge.transfer.transaction.TransactionContext getTransaction() {
        return transaction;
    }
}
