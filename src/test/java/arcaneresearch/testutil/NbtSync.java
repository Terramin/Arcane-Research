package arcaneresearch.testutil;

import arcaneresearch.common.tiles.TileArcaneresearch;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

 









public final class NbtSync {

    private NbtSync() {
    }

    public static CompoundTag save(TileArcaneresearch tile) {
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        tile.saveCustomOnly(output);
        return output.buildResult();
    }

    public static void load(TileArcaneresearch tile, CompoundTag tag) {
        tile.loadCustomOnly(TagValueInput.create(
                ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag));
    }
}
