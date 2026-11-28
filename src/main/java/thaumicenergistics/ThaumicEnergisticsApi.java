package thaumicenergistics;

// EN: Implementation of the public API facade.
// RU: Реализация публичного фасада API.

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
