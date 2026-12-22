package arcaneresearch.common.lib.wands;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import arcaneresearch.proxies.Proxies;

import javax.annotation.Nullable;

/**
 * Registry-aware (de)serialization of {@link ItemStack}s that are stored inside
 * item custom data (wand foci, pouch contents, picked blocks, ...).
 *
 * <p>Plain {@link NbtOps} cannot resolve registry-backed components such as
 * enchantments, stored enchantments or potion contents: saving silently drops
 * them and loading fails the whole stack. Every path that touches those stacks
 * must therefore use the registry access of the level (or player) that owns the
 * stack.</p>
 */
public final class StackSerialization {

    private StackSerialization() {
    }

    /**
     * Registry access for a known level, or the best available fallback when
     * no level is at hand (see {@link #registryAccess()}).
     */
    public static RegistryAccess registryAccess(@Nullable Level level) {
        return level != null ? level.registryAccess() : registryAccess();
    }

    /**
     * Best-effort registry access for code paths that only receive an
     * {@link ItemStack}: the client level when on a client, otherwise the
     * current server. Falls back to {@link RegistryAccess#EMPTY} so callers
     * never crash before a level exists.
     */
    public static RegistryAccess registryAccess() {
        try {
            Level clientLevel = Proxies.get().getClientLevel();
            if (clientLevel != null) {
                return clientLevel.registryAccess();
            }
        } catch (Throwable ignored) {
            // No client level (dedicated server or unit test).
        }
        try {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                return server.registryAccess();
            }
        } catch (Throwable ignored) {
            // No server yet (main menu or unit test).
        }
        return RegistryAccess.EMPTY;
    }

    public static ItemStack load(CompoundTag tag, HolderLookup.Provider registries) {
        return ItemStack.CODEC
                .parse(registries.createSerializationContext(NbtOps.INSTANCE), tag)
                .result().orElse(ItemStack.EMPTY);
    }

    public static CompoundTag save(ItemStack stack, HolderLookup.Provider registries) {
        return ItemStack.CODEC
                .encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack)
                .result().filter(CompoundTag.class::isInstance).map(CompoundTag.class::cast)
                .orElseGet(CompoundTag::new);
    }
}
