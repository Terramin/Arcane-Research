package thaumicenergistics.integration.appeng;

// EN: AE2 storage key for a single Arcane Research aspect (replaces the old AEEssentiaStack).
// RU: Ключ хранилища AE2 для одного аспекта Arcane Research (заменяет старый AEEssentiaStack).

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import thaumicenergistics.ThaumicEnergistics;

public final class AEEssentiaKey extends AEKey {
    private static final Map<Aspect, AEEssentiaKey> CACHE = new IdentityHashMap<>();

    private final Aspect aspect;

    private AEEssentiaKey(Aspect aspect) {
        this.aspect = aspect;
    }

    public static AEEssentiaKey of(Aspect aspect) {
        if (aspect == null) {
            return null;
        }
        synchronized (CACHE) {
            return CACHE.computeIfAbsent(aspect, AEEssentiaKey::new);
        }
    }

    public static AEEssentiaKey fromTag(CompoundTag tag) {
        return of(Aspect.getAspect(tag.getString("aspect")));
    }

    public static AEEssentiaKey fromPacket(FriendlyByteBuf buf) {
        return of(Aspect.getAspect(buf.readUtf()));
    }

    public Aspect getAspect() {
        return aspect;
    }

    @Override
    public AEKeyType getType() {
        return EssentiaKeyType.INSTANCE;
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    @Override
    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("aspect", aspect.getTag());
        return tag;
    }

    @Override
    public Object getPrimaryKey() {
        return aspect.getTag();
    }

    @Override
    public ResourceLocation getId() {
        return ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "essentia/" + aspect.getTag());
    }

    @Override
    public void writeToPacket(FriendlyByteBuf data) {
        data.writeUtf(aspect.getTag());
    }

    @Override
    protected Component computeDisplayName() {
        return Component.translatable("tc.aspect." + aspect.getTag());
    }

    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {
        // EN: Essentia is represented by essence crystals when a storage cell is broken.
        // RU: Эссенция представляется кристаллами при разрушении ячейки.
        int crystals = (int) Math.min(64, Math.max(0, amount));
        for (int i = 0; i < crystals; i++) {
            drops.add(ArcaneresearchApiHelper.makeCrystal(aspect));
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof AEEssentiaKey key)) return false;
        return aspect == key.aspect;
    }

    @Override
    public int hashCode() {
        return aspect.hashCode();
    }

    @Override
    public String toString() {
        return "essentia:" + aspect.getTag();
    }
}
