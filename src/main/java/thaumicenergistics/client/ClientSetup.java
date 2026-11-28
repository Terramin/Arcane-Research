package thaumicenergistics.client;

// EN: Client-only setup: bind menu types to screens and register render handlers.
// RU: Клиентская инициализация: привязать типы меню к экранам и зарегистрировать рендеры.
// EN: TODO(MAIN-08): register ItemColor handlers and AEKeyRendering for EssentiaKeyType here.
// RU: TODO(MAIN-08): зарегистрировать ItemColor и AEKeyRendering для EssentiaKeyType здесь.
// EN: TODO(ASSET-10): replace temporary AE2 item textures with the addon's own textures.
// RU: TODO(ASSET-10): заменить временные текстуры предметов AE2 на текстуры аддона.

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.gui.screens.MenuScreens;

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
            MenuScreens.register(ThEMenus.ESSENTIA_TERMINAL.get(), EssentiaTerminalScreen::new);
            MenuScreens.register(ThEMenus.ARCANE_TERMINAL.get(), GuiArcaneTerminal::new);
            MenuScreens.register(ThEMenus.ESSENTIA_BUS.get(), GuiEssentiaBus::new);
        });
    }
}
