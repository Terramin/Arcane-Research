package thaumicenergistics.integration.appeng;

// EN: AE2 storage key for a single Arcane Research aspect (replaces the old AEEssentiaStack).
// RU: Ключ хранилища AE2 для одного аспекта Arcane Research (заменяет старый AEEssentiaStack).
// EN: TODO(AE2-02): implement AEKeyRendering on the client or AE2 terminals will throw for this key type.
// RU: TODO(AE2-02): реализовать AEKeyRendering на клиенте, иначе терминалы AE2 будут падать для этого типа ключа.
// EN: TODO(AE2-20): the old bug where fromNBT dropped requestable/craftable must not reappear here.
// RU: TODO(AE2-20): не допустить повторения старого бага, когда fromNBT терял requestable/craftable.

import java.util.List;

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
    private final Aspect aspect;

    private AEEssentiaKey(Aspect aspect) {
        this.aspect = aspect;
    }

    public static AEEssentiaKey of(Aspect aspect) {
        // EN: TODO(AE2-21): cache keys per aspect (AEItemKey uses a cache) to keep KeyCounter hashing cheap.
        // RU: TODO(AE2-21): кэшировать ключи по аспекту (как AEItemKey), чтобы хэширование KeyCounter было дешёвым.
        return new AEEssentiaKey(aspect);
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
        // EN: TODO(AE2-22): use ArcaneResearch's translation key "tc.aspect.<tag>" once en_us.json is ported.
        // RU: TODO(AE2-22): использовать ключ ArcaneResearch "tc.aspect.<tag>" после переноса en_us.json.
        return Component.literal(aspect.getName());
    }

    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {
        // EN: TODO(AE2-23): essentia has no item form by default; add crystal drops if the old behaviour is wanted.
        // RU: TODO(AE2-23): у эссенции нет предметной формы; добавить дропажи кристаллов, если нужно старое поведение.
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
