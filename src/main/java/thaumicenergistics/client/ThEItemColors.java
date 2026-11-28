package thaumicenergistics.client;

// EN: Item colour handlers replacing the old ThEItemColors registration.
// RU: Обработчики цветов предметов вместо старой регистрации ThEItemColors.
// EN: Dummy aspect items are tinted with their aspect colour; terminal/bus items use a neutral tint.
// RU: Предметы-аспекты окрашиваются в цвет аспекта; предметы терминалов и шин — нейтральным цветом.
// TODO(CL-01): terminal part items are not tinted per part model; colour is fixed white here.
// TODO(CL-01): предметы частей терминалов не окрашиваются по модели — здесь фиксированный белый цвет.

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.init.ThEItems;
import thaumicenergistics.init.ThEParts;
import thaumicenergistics.item.ItemDummyAspect;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ThaumicEnergistics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ThEItemColors {
    private ThEItemColors() {
    }

    @SubscribeEvent
    public static void register(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintColor(stack, tintIndex), ThEItems.DUMMY_ASPECT.get());
        if (ThEParts.ARCANE_TERMINAL != null) {
            event.register((stack, tintIndex) -> 0xFFFFFF, ThEParts.ARCANE_TERMINAL.get());
        }
    }

    private static int tintColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 0) {
            return 0xFFFFFF;
        }
        var aspect = ItemDummyAspect.getAspect(stack);
        return aspect == null ? 0xFFFFFF : aspect.getColor();
    }
}
