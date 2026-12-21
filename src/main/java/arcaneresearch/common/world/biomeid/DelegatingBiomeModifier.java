package arcaneresearch.common.world.biomeid;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

/**
 * Runtime-only wrapper that keeps the original modifier active under the canonical id
 * while its legacy entry is disabled. It is never serialized back to a datapack.
 */
public record DelegatingBiomeModifier(BiomeModifier delegate) implements BiomeModifier {
    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        this.delegate.modify(biome, phase, builder);
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return this.delegate.codec();
    }
}
