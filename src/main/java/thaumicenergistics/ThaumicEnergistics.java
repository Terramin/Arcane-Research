package thaumicenergistics;

// EN: Main entry point of the ThaumicEnergistics port.
// RU: Главный класс-точка входа порта ThaumicEnergistics.

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(ThaumicEnergistics.MOD_ID)
public class ThaumicEnergistics {
    public static final String MOD_ID = "thaumicenergistics";
    public static final Logger LOGGER = LogUtils.getLogger();

    // EN: Deferred registers for the objects migrated from the old definitions/init classes.
    // RU: Отложенные регистры для объектов, перенесённых из старых definitions/init классов.
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);

    public ThaumicEnergistics(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        ITEMS.register(modEventBus);
        BLOCKS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        MENUS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);

        // EN: AE2 key type + part models are registered in RegisterEvent (after AE2's registry is created).
        // RU: Тип ключа AE2 и модели частей регистрируем в RegisterEvent (после создания реестра AE2).
        modEventBus.addListener(this::registerAe2KeyType);

        // EN: Force class loading so the static RegistryObjects are attached to the registers.
        // RU: Принудительная загрузка классов, чтобы статические RegistryObjects попали в регистры.
        thaumicenergistics.init.ThEBlocks.register();
        thaumicenergistics.init.ThEItems.register();
        thaumicenergistics.init.ThEParts.register();
        thaumicenergistics.init.ThEMenus.register();
        thaumicenergistics.init.ModCreativeTabs.init();

        context.registerConfig(ModConfig.Type.COMMON, thaumicenergistics.config.ThEConfig.COMMON_SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, thaumicenergistics.config.ThEConfig.CLIENT_SPEC);

        modEventBus.addListener(this::commonSetup);

        thaumicenergistics.network.PacketHandler.init();
    }

    private void registerAe2KeyType(final RegisterEvent event) {
        if (event.getRegistryKey() == Registries.BLOCK) {
            thaumicenergistics.integration.appeng.ThEAppliedEnergistics.bootstrap();
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // EN: Stub: old mod did its cross-mod integration here.
        // RU: Заглушка: старый мод здесь выполнял интеграцию с другими модами.
        thaumicenergistics.integration.appeng.ThEAppliedEnergistics.init();
        thaumicenergistics.integration.arcaneresearch.ThEArcaneResearch.registerResearchAndScanning();
    }
}
