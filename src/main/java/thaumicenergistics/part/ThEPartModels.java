package thaumicenergistics.part;

// EN: Cached IPartModel sets for the three visual states of ThaumicEnergistics parts (RV6 parity).
// RU: Кэшированные наборы IPartModel для трёх визуальных состояний частей ThaumicEnergistics (паритет RV6).
// EN: AEBasePart in 1.20.1 already syncs powered/missing-channel flags to the client, so selecting a
// RU: AEBasePart в 1.20.1 уже синхронизирует клиенту флаги питания/канала, поэтому выбор
// EN: different IPartModel in getStaticModels() is the correct modern mechanism (no ModelData needed).
// RU: другого IPartModel в getStaticModels() — правильный современный механизм (ModelData не нужен).
// EN: TODO(PART-VIS-01): the RV6 aspect-coloured terminal overlay (tint 8191818) is kept as-is;
// RU: TODO(PART-VIS-01): оверлей терминала с цветом аспекта из RV6 (tint 8191818) оставлен без изменений;
// EN: TODO(PART-VIS-01): a dedicated ArcaneResearch colour handler for that tint is still missing.
// RU: TODO(PART-VIS-01): отдельный color-handler ArcaneResearch для этого tint'а ещё не добавлен.

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import appeng.api.parts.IPartModel;
import appeng.parts.PartModel;
import net.minecraft.resources.ResourceLocation;

import thaumicenergistics.ThaumicEnergistics;

public final class ThEPartModels {
    /** EN: Unpowered overlay. RU: Оверлей без питания. */
    public static final int OFF = 0;
    /** EN: Powered, but no channel. RU: С питанием, но без канала. */
    public static final int ON = 1;
    /** EN: Powered and active (has channel). RU: С питанием и каналом. */
    public static final int HAS_CHANNEL = 2;

    private static final Map<String, IPartModel[]> BUS_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, IPartModel[]> TERMINAL_CACHE = new ConcurrentHashMap<>();

    private ThEPartModels() {
    }

    /**
     * EN: Bus models: base + one of off/on/has_channel overlay JSONs (all in our namespace).
     * RU: Модели шины: base + один из оверлеев off/on/has_channel (в нашем namespace).
     */
    public static IPartModel[] bus(String modelPath) {
        String prefix = modelPath.endsWith("/base")
                ? modelPath.substring(0, modelPath.length() - "/base".length())
                : modelPath;
        return BUS_CACHE.computeIfAbsent(prefix, p -> new IPartModel[] {
                new PartModel(mod(p + "/base"), mod(p + "/off")),
                new PartModel(mod(p + "/base"), mod(p + "/on")),
                new PartModel(mod(p + "/base"), mod(p + "/has_channel"))
        });
    }

    /**
     * EN: Terminal models: base + our screen overlay + AE2 status-light overlay, exactly as in RV6.
     * RU: Модели терминала: base + наш экран + оверлей индикатора AE2, как в RV6.
     */
    public static IPartModel[] terminal(String prefix) {
        return TERMINAL_CACHE.computeIfAbsent(prefix, p -> new IPartModel[] {
                new PartModel(mod(p + "/base"), mod(p + "/off"), ae2("part/display_status_off")),
                new PartModel(mod(p + "/base"), mod(p + "/on"), ae2("part/display_status_on")),
                new PartModel(mod(p + "/base"), mod(p + "/on"), ae2("part/display_status_has_channel"))
        });
    }

    /** EN: Choose the state model from the flags synced by AEBasePart. RU: Выбор модели по флагам AEBasePart. */
    public static IPartModel select(IPartModel[] models, boolean powered, boolean active) {
        if (!powered) {
            return models[OFF];
        }
        return active ? models[HAS_CHANNEL] : models[ON];
    }

    private static ResourceLocation mod(String path) {
        return ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, path);
    }

    private static ResourceLocation ae2(String path) {
        // EN: AE2 1.20.1 uses the short mod id "ae2" (not "appliedenergistics2" as in RV6).
        // RU: В AE2 1.20.1 используется короткий id "ae2" (а не "appliedenergistics2" как в RV6).
        return ResourceLocation.fromNamespaceAndPath("ae2", path);
    }
}
