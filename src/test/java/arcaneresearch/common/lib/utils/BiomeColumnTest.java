package arcaneresearch.common.lib.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Биомы: колонка setBiomeAt заполняет весь 16x16x16-срез")
class BiomeColumnTest {

    private static final HolderOwner<Biome> OWNER = new HolderOwner<>() {
    };
    private static final Holder<Biome> PLAINS = Holder.Reference.createStandAlone(OWNER,
            ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace("plains")));
    private static final Holder<Biome> TAINT = Holder.Reference.createStandAlone(OWNER,
            ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("arcaneresearch", "taint")));

    private static <T> IdMap<T> idMap(List<T> values) {
        return new IdMap<>() {
            @Override
            public int getId(T thing) {
                return values.indexOf(thing);
            }

            @Override
            public T byId(int id) {
                return id >= 0 && id < values.size() ? values.get(id) : null;
            }

            @Override
            public int size() {
                return values.size();
            }

            @Override
            public Iterator<T> iterator() {
                return values.iterator();
            }
        };
    }

    private static PalettedContainer<Holder<Biome>> container() {
        Strategy<Holder<Biome>> strategy = Strategy.createForBiomes(idMap(List.of(PLAINS, TAINT)));
        return new PalettedContainer<>(PLAINS, strategy);
    }

    @Test
    @DisplayName("resolver красит все 16 блоков по Y в целевой колонке и ничего вокруг")
    void resolverPaintsEveryYOfTheTargetColumn() {
        PalettedContainer<Holder<Biome>> biomes = container();
        int minX = 32;
        int minY = 96;
        int minZ = -16;
        int targetX = minX + 5;
        int targetZ = minZ + 11;

        BiomeResolver resolver = Utils.columnBiomeResolver(biomes, targetX, targetZ, TAINT);
        PalettedContainer<Holder<Biome>> result = resolver.fillSection(biomes, minX, minY, minZ);

        for (int y = 0; y < 16; y++) {
            assertSame(TAINT, result.get(5, y, 11), "y=" + y + " must be tainted");
        }

        int tainted = 0;
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    if (result.get(x, y, z) == TAINT) {
                        tainted++;
                    }
                }
            }
        }
        assertEquals(16, tainted, "exactly one full block column must change");
    }

    @Test
    @DisplayName("локальные координаты считаются через &15 для отрицательных блоков")
    void negativeBlockCoordinatesStayInsideTheSection() {
        PalettedContainer<Holder<Biome>> biomes = container();
        int minX = -16;
        int minZ = -16;
        int targetX = -1;
        int targetZ = -16;

        BiomeResolver resolver = Utils.columnBiomeResolver(biomes, targetX, targetZ, TAINT);
        PalettedContainer<Holder<Biome>> result = resolver.fillSection(biomes, minX, 0, minZ);

        for (int y = 0; y < 16; y++) {
            assertSame(TAINT, result.get(15, y, 0), "y=" + y);
        }
        assertSame(PLAINS, result.get(14, 0, 0));
    }
}
