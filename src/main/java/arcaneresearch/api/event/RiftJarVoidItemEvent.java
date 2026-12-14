package arcaneresearch.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import arcaneresearch.api.capabilities.IRiftJar;

/**
 * Fired when an item is inserted into a Rift in a Jar's void inventory.
 * Cancelling keeps the item instead of destroying it.
 */
@Cancelable
public class RiftJarVoidItemEvent extends Event {
    /** The live item-handler input; listeners must treat it as read-only. */
    protected final ItemStack stack;
    protected final IRiftJar jar;
    protected final Level world;
    protected final BlockPos pos;
    protected final boolean simulate;

    public RiftJarVoidItemEvent(ItemStack toVoid, IRiftJar jarCap, Level jarWorld,
                                BlockPos jarPos, boolean simulated) {
        this.stack = toVoid;
        this.jar = jarCap;
        this.world = jarWorld;
        this.pos = jarPos;
        this.simulate = simulated;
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
}
