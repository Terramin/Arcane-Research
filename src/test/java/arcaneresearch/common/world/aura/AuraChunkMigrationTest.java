package arcaneresearch.common.world.aura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Аура: миграция данных чанка из формата 1.20.1")
class AuraChunkMigrationTest {

    private static final ResourceKey<Level> DIMENSION = ResourceKey.create(
            Registries.DIMENSION, Identifier.fromNamespaceAndPath("arcaneresearch", "outer_lands"));

    private static CompoundTag legacyTag(String root, boolean nested) {
        CompoundTag aura = new CompoundTag();
        aura.putShort("base", (short) 321);
        aura.putFloat("vis", 123.5f);
        aura.putFloat("flux", 7.25f);
        CompoundTag data = new CompoundTag();
        if (nested) {
            data.put("aura", aura);
        } else {
            data.putShort("base", (short) 321);
            data.putFloat("vis", 123.5f);
            data.putFloat("flux", 7.25f);
        }
        CompoundTag rootTag = new CompoundTag();
        rootTag.put(root, data);
        return rootTag;
    }

    @Test
    @DisplayName("читается вложенный формат arcaneresearch.aura")
    void readsNestedLegacyLayout() {
        AuraChunkMigration.LegacyAura aura = AuraChunkMigration.readLegacyAura(legacyTag("arcaneresearch", true));
        assertNotNull(aura);
        assertEquals((short) 321, aura.base());
        assertEquals(123.5f, aura.vis());
        assertEquals(7.25f, aura.flux());
    }

    @Test
    @DisplayName("читается старый плоский формат Arcaneresearch")
    void readsFlatLegacyLayout() {
        AuraChunkMigration.LegacyAura aura = AuraChunkMigration.readLegacyAura(legacyTag("Arcaneresearch", false));
        assertNotNull(aura);
        assertEquals((short) 321, aura.base());
        assertEquals(123.5f, aura.vis());
        assertEquals(7.25f, aura.flux());
    }

    @Test
    @DisplayName("чанк без ауры ничего не возвращает")
    void ignoresChunksWithoutAura() {
        assertNull(AuraChunkMigration.readLegacyAura(new CompoundTag()));
        CompoundTag other = new CompoundTag();
        other.putInt("something", 1);
        assertNull(AuraChunkMigration.readLegacyAura(other));
        assertNull(AuraChunkMigration.readLegacyAura(null));
    }

    @Test
    @DisplayName("захваченная аура выдаётся один раз и не теряет vis/flux")
    void capturedAuraIsConsumedOncePerChunk() {
        int before = AuraChunkMigration.pendingCount();
        CompoundTag chunkData = legacyTag("arcaneresearch", true);
        chunkData.putInt("xPos", 4);
        chunkData.putInt("zPos", -7);
        ChunkPos pos = new ChunkPos(4, -7);

        AuraChunkMigration.capture(DIMENSION, chunkData);
        assertEquals(before + 1, AuraChunkMigration.pendingCount());

        AuraChunkMigration.LegacyAura aura = AuraChunkMigration.consume(DIMENSION, pos);
        assertNotNull(aura);
        assertEquals(123.5f, aura.vis());
        assertEquals(7.25f, aura.flux());
        assertNull(AuraChunkMigration.consume(DIMENSION, pos), "must not migrate twice");
    }

    @Test
    @DisplayName("аура другого измерения не подхватывается")
    void auraIsScopedToItsDimension() {
        CompoundTag chunkData = legacyTag("arcaneresearch", true);
        chunkData.putInt("xPos", 1);
        chunkData.putInt("zPos", 2);
        AuraChunkMigration.capture(DIMENSION, chunkData);

        assertNull(AuraChunkMigration.consume(
                ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("overworld")),
                new ChunkPos(1, 2)));
        assertNotNull(AuraChunkMigration.consume(DIMENSION, new ChunkPos(1, 2)));
    }
}
