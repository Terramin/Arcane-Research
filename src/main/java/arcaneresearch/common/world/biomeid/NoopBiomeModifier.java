package arcaneresearch.common.world.biomeid;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

/**
 * Inert biome modifier used to disable an obsolete datapack entry without removing it
 * from the registry (registry entries cannot be unregistered safely).
 */
public enum NoopBiomeModifier implements BiomeModifier {
    INSTANCE;

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        // Intentionally does nothing.
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return Codec.unit(this);
    }
}
