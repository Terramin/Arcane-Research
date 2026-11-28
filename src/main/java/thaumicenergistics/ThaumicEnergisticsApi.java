package thaumicenergistics;

// EN: Implementation of the public API facade.
// RU: Реализация публичного фасада API.
// EN: TODO(MAIN-03): the old implementation built ThEItems/ThEBlocks/ThEUpgrades/ThEConfig/ThELang here.
// RU: TODO(MAIN-03): старая реализация создавала здесь ThEItems/ThEBlocks/ThEUpgrades/ThEConfig/ThELang.
// EN: TODO(MAIN-03B): move those into registry classes in phase 3 instead of constructing them eagerly.
// RU: TODO(MAIN-03B): перенести их в классы регистрации в фазе 3, а не создавать жадно здесь.

import java.util.Collection;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.world.item.ItemStack;

import thaumicenergistics.api.EssentiaStack;
import thaumicenergistics.api.IThEApi;
import thaumicenergistics.integration.arcaneresearch.ThEArcaneResearch;

public final class ThaumicEnergisticsApi implements IThEApi {
    public static final ThaumicEnergisticsApi INSTANCE = new ThaumicEnergisticsApi();

    private ThaumicEnergisticsApi() {
    }

    @Override
    public Aspect getAspect(String tag) {
        return ThEArcaneResearch.getAspect(tag);
    }

    @Override
    public Collection<Aspect> getAllAspects() {
        return ThEArcaneResearch.getAllAspects();
    }

    @Override
    public AspectList getAspects(ItemStack stack) {
        return ThEArcaneResearch.getAspects(stack);
    }

    @Override
    public EssentiaStack essentia(Aspect aspect, int amount) {
        return new EssentiaStack(aspect, amount);
    }
}
