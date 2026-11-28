package thaumicenergistics.integration.arcaneresearch;

// EN: Bridge to the Arcane Research mod (Thaumcraft-like dependency of this addon).
// RU: Мост к моду Arcane Research (похожий на Thaumcraft мод — зависимость аддона).
// EN: TODO(TC-01): old ThEThaumcraft registered research/recipes programmatically; now data-driven JSON is preferred.
// RU: TODO(TC-01): старый ThEThaumcraft регистрировал исследования/рецепты программно; сейчас предпочтительны JSON.
// EN: TODO(AR-01): do NOT use AspectSourceHelper (its reflection calls a nonexistent overload) — call EssentiaHandler directly.
// RU: TODO(AR-01): НЕ использовать AspectSourceHelper (его reflection вызывает несуществующий метод) — звать EssentiaHandler напрямую.

import java.util.Collection;

import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectContainer;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.research.ScanningManager;
import arcaneresearch.api.research.theorycraft.TheorycraftManager;
import arcaneresearch.common.lib.events.EssentiaHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ThEArcaneResearch {
    private ThEArcaneResearch() {
    }

    public static Aspect getAspect(String tag) {
        // EN: TODO(AR-06): fall back to the "_unknown" aspect instead of returning null.
        // RU: TODO(AR-06): возвращать аспект "_unknown" вместо null.
        return Aspect.getAspect(tag);
    }

    public static Collection<Aspect> getAllAspects() {
        return Aspect.aspects.values();
    }

    public static AspectList getAspects(ItemStack stack) {
        AspectList aspects = AspectHelper.getObjectAspects(stack);
        // EN: TODO(AR-07): return an empty AspectList instead of null to avoid NPEs in slot rendering.
        // RU: TODO(AR-07): возвращать пустой AspectList вместо null, чтобы не было NPE в рендере слотов.
        return aspects;
    }

    public static void setAspects(ItemStack stack, AspectList aspects) {
        AspectHelper.putOverride(stack, aspects);
    }

    /**
     * EN: Adds essentia into a container. Returns the amount that was NOT accepted.
     * RU: Добавляет эссенцию в контейнер. Возвращает количество, которое НЕ было принято.
     */
    public static int addEssentia(IAspectContainer container, Aspect aspect, int amount) {
        return container.addToContainer(aspect, amount);
    }

    /**
     * EN: Removes essentia from a container. Returns true when exactly {@code amount} was taken.
     * RU: Извлекает эссенцию из контейнера. Возвращает true, если извлечено ровно {@code amount}.
     */
    public static boolean takeEssentia(IAspectContainer container, Aspect aspect, int amount) {
        return container.takeFromContainer(aspect, amount);
    }

    /**
     * EN: Ranged transfer helper. Uses ArcaneResearch's own routing instead of capabilities.
     * RU: Помощник дальнего переноса. Использует маршрутизацию ArcaneResearch, а не capability.
     * EN: TODO(AR-04): call refreshSources(...) when a new essentia source appears in the world.
     * RU: TODO(AR-04): вызывать refreshSources(...) при появлении нового источника эссенции в мире.
     */
    public static boolean addEssentia(Level level, BlockEntity tile, Aspect aspect, Direction side, int amount) {
        return EssentiaHandler.addEssentia(tile, aspect, side, 16, false, amount);
    }

    public static float drainVis(Level level, BlockPos pos, float amount, boolean simulate) {
        return AuraHelper.drainVis(level, pos, amount, simulate);
    }

    public static float getVis(Level level, BlockPos pos) {
        return AuraHelper.getVis(level, pos);
    }

    public static boolean knowsResearch(Player player, String key) {
        return ArcaneresearchCapabilities.knowsResearchStrict(player, key);
    }

    public static void registerResearchLocation(ResourceLocation location) {
        // EN: TODO(MAIN-10): call this in common setup once the research JSON is authored.
        // RU: TODO(MAIN-10): вызвать в common setup после создания JSON-исследований.
        ArcaneresearchApi.registerResearchLocation(location);
    }

    public static void registerResearchAndScanning() {
        // EN: Replaces ThEThaumcraft.init(): research location, scan trigger and theorycraft content.
        // RU: Заменяет ThEThaumcraft.init(): location исследований, скан-триггер и теорию.
        // EN: TODO(TC-01B): add assets/thaumicenergistics/research/*.json before calling registerResearchLocation.
        // RU: TODO(TC-01B): добавить assets/.../research/*.json до вызова registerResearchLocation.
        registerResearchLocation(ResourceLocation.fromNamespaceAndPath(
                thaumicenergistics.ThaumicEnergistics.MOD_ID, "research/thaumicenergistics"));
        ScanningManager.addScannableThing(new thaumicenergistics.integration.arcaneresearch.research.ScanMod());
        // EN: TODO(TC-03): register the card/aid once they do something useful.
        // RU: TODO(TC-03): зарегистрировать карточку/помощника, когда они будут делать что-то полезное.
        // TheorycraftManager.registerCard(CardTinkerAE.class);
        // TheorycraftManager.registerAid(new AidMEController());
    }
}
