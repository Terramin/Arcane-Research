package thaumicenergistics.integration.appeng;

// EN: Replaces the RV6 custom IStorageChannel: a modern AE2 AEKeyType for essentia.
// RU: Заменяет кастомный IStorageChannel из RV6: современный AEKeyType AE2 для эссенции.

import arcaneresearch.api.aspects.Aspect;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import thaumicenergistics.ThaumicEnergistics;

public final class EssentiaKeyType extends AEKeyType {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumicenergistics");
    public static final EssentiaKeyType INSTANCE = new EssentiaKeyType();

    private EssentiaKeyType() {
        super(ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "essentia"),
                AEEssentiaKey.class,
                Component.translatable("itemGroup.thaumicenergistics.essentia"));
    }

    @Override
    public AEKey readFromPacket(FriendlyByteBuf input) {
        Aspect aspect = Aspect.getAspect(input.readUtf());
        if (aspect == null) {
            LOGGER.warn("Received unknown essentia aspect over the network");
            return AEEssentiaKey.of(Aspect.getAspect("aer"));
        }
        return AEEssentiaKey.of(aspect);
    }

    @Override
    public AEKey loadKeyFromTag(CompoundTag tag) {
        Aspect aspect = Aspect.getAspect(tag.getString("aspect"));
        if (aspect == null) {
            LOGGER.warn("Unknown essentia aspect in NBT: {}", tag.getString("aspect"));
            return AEEssentiaKey.of(Aspect.getAspect("aer"));
        }
        return AEEssentiaKey.of(aspect);
    }

    @Override
    public int getAmountPerOperation() {
        return 1;
    }

    @Override
    public int getAmountPerByte() {
        return 1;
    }

    @Override
    public int getAmountPerUnit() {
        return 1;
    }
}
