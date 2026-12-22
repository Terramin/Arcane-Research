package arcaneresearch.common.world.mixin;

import arcaneresearch.common.world.aura.AuraChunkMigration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Captures the legacy 1.20.1 aura tag from the raw chunk NBT before
 * {@link SerializableChunkData#parse} reduces it to known fields and drops it.
 * {@link arcaneresearch.common.world.aura.AuraChunkHandler} consumes the captured value on chunk load.
 */
@Mixin(SerializableChunkData.class)
public abstract class SerializableChunkDataMixin {

    @Inject(method = "parse", at = @At("HEAD"))
    private static void arcaneresearch$captureLegacyAura(LevelHeightAccessor levelHeight,
            PalettedContainerFactory containerFactory, CompoundTag chunkData,
            CallbackInfoReturnable<SerializableChunkData> cir) {
        if (levelHeight instanceof ServerLevel level) {
            AuraChunkMigration.capture(level.dimension(), chunkData);
        }
    }
}
