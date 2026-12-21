package arcaneresearch.common.world.biomeid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/**
 * Inert biome modifier used to disable an obsolete datapack entry without removing it
 * from the registry (registry entries cannot be unregistered safely).
 */
public enum NoopBiomeModifier implements BiomeModifier {
    INSTANCE;

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase,
            ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        // Intentionally does nothing.
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return MapCodec.unit(this);
    }
}
