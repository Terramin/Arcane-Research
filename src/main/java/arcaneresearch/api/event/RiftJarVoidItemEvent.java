package arcaneresearch.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import arcaneresearch.api.capabilities.IRiftJar;





public class RiftJarVoidItemEvent extends Event implements ICancellableEvent {
    /**
     * Posted on the game bus, where addons listened on 1.20.1
     * ({@code MinecraftForge.EVENT_BUS}) so their listeners keep working.
     */
    public static final IEventBus BUS = NeoForge.EVENT_BUS;
     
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

    /**
     * Whether the insertion is provisional. The transfer API has no per-call
     * simulate flag - a simulation is simply a transaction that is never
     * committed - so a transactional insert ({@link #getTransaction()} != null)
     * reports {@code true} and a direct insert reports {@code false}. Listeners
     * must defer world side effects to the transaction instead of relying on
     * this flag.
     */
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
