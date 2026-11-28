package thaumicenergistics.client;

// EN: Client-only setup: bind menu types to screens and register render handlers.
// RU: Клиентская инициализация: привязать типы меню к экранам и зарегистрировать рендеры.

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import appeng.api.client.AEKeyRendering;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.client.gui.crafting.GuiArcaneTerminal;
import thaumicenergistics.client.gui.part.EssentiaTerminalScreen;
import thaumicenergistics.client.gui.part.GuiEssentiaBus;
import thaumicenergistics.init.ThEMenus;

@Mod.EventBusSubscriber(modid = ThaumicEnergistics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            AEKeyRendering.register(thaumicenergistics.integration.appeng.EssentiaKeyType.INSTANCE,
                    thaumicenergistics.integration.appeng.AEEssentiaKey.class,
                    EssentiaKeyRenderHandler.INSTANCE);
            MenuScreens.register(ThEMenus.ESSENTIA_TERMINAL.get(), EssentiaTerminalScreen::new);
            MenuScreens.register(ThEMenus.ARCANE_TERMINAL.get(), GuiArcaneTerminal::new);
            MenuScreens.register(ThEMenus.ESSENTIA_BUS.get(), GuiEssentiaBus::new);
        });
    }
}
