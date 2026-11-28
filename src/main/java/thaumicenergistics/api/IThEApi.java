package thaumicenergistics.api;

// EN: Public facade of ThaumicEnergistics (modernised from the RV6 API).
// RU: Публичный фасад ThaumicEnergistics (модернизированный из API RV6).
// EN: TODO(API-03): the old API exposed items/blocks/upgrades/lang accessors — re-add them as registration lands.
// RU: TODO(API-03): старый API открывал доступ к предметам/блокам/апгрейдам/языку — вернуть по мере регистрации.
// EN: TODO(API-03B): keep method names stable for addons that used ThEApi.instance().
// RU: TODO(API-03B): сохранить имена методов для аддонов, использовавших ThEApi.instance().

import java.util.Collection;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.world.item.ItemStack;

public interface IThEApi {
    Aspect getAspect(String tag);

    Collection<Aspect> getAllAspects();

    AspectList getAspects(ItemStack stack);

    EssentiaStack essentia(Aspect aspect, int amount);
}
