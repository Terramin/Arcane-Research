package arcaneresearch.common.world.biomeid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/**
 * Runtime-only wrapper that keeps the original modifier active under the canonical id
 * while its legacy entry is disabled. It is never serialized back to a datapack.
 */
public record DelegatingBiomeModifier(BiomeModifier delegate) implements BiomeModifier {
    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase,
            ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        this.delegate.modify(registries, biome, phase, builder);
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return this.delegate.codec();
    }
}
