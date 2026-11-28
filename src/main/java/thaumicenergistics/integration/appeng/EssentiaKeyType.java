package thaumicenergistics.integration.appeng;

// EN: Replaces the RV6 custom IStorageChannel: a modern AE2 AEKeyType for essentia.
// RU: Заменяет кастомный IStorageChannel из RV6: современный AEKeyType AE2 для эссенции.
// EN: TODO(AE2-13): register this via AEKeyTypes.register(...) during common setup (phase 2).
// RU: TODO(AE2-13): зарегистрировать через AEKeyTypes.register(...) в common setup (фаза 2).
// EN: TODO(AE2-24): tune getAmountPerByte/getAmountPerOperation against the old 1k/4k/16k/64k cell capacities.
// RU: TODO(AE2-24): подобрать getAmountPerByte/getAmountPerOperation под старые ёмкости 1k/4k/16k/64k.

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import thaumicenergistics.ThaumicEnergistics;

public final class EssentiaKeyType extends AEKeyType {
    public static final EssentiaKeyType INSTANCE = new EssentiaKeyType();

    private EssentiaKeyType() {
        super(ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "essentia"),
                AEEssentiaKey.class,
                Component.translatable("itemGroup.thaumicenergistics.essentia"));
    }

    @Override
    public AEKey readFromPacket(FriendlyByteBuf input) {
        // EN: TODO(AE2-25): reject unknown aspect tags with a warning instead of constructing a null key.
        // RU: TODO(AE2-25): отклонять неизвестные теги аспектов с предупреждением, а не создавать null-ключ.
        return AEEssentiaKey.fromPacket(input);
    }

    @Override
    public AEKey loadKeyFromTag(CompoundTag tag) {
        return AEEssentiaKey.fromTag(tag);
    }

    @Override
    public int getAmountPerOperation() {
        // EN: TODO(AE2-26): old import/export buses moved 1/4/16/64/128 essentia per operation by speed upgrades.
        // RU: TODO(AE2-26): старые шины переносили 1/4/16/64/128 эссенции за операцию в зависимости от апгрейдов.
        return 1;
    }

    @Override
    public int getAmountPerByte() {
        // EN: TODO(AE2-24): placeholder — 1 essentia per byte until cell capacities are rebalanced.
        // RU: TODO(AE2-24): заглушка — 1 эссенция на байт до пересчёта ёмкостей ячеек.
        return 1;
    }

    @Override
    public int getAmountPerUnit() {
        return 1;
    }
}
