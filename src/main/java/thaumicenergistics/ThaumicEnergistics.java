package thaumicenergistics;

// EN: Main entry point of the ThaumicEnergistics port.
// RU: Главный класс-точка входа порта ThaumicEnergistics.
// EN: TODO(MAIN-01): replace FMLInitializationEvent hooks from 1.12 with mod event bus listeners.
// RU: TODO(MAIN-01): заменить хуки FMLInitializationEvent из 1.12 на слушатели mod event bus.
// EN: TODO(MAIN-02): bind AE2 custom storage channel / part / cell registration once phase 2 starts.
// RU: TODO(MAIN-02): подключить регистрацию канала/частей/ячеек AE2 после начала фазы 2.
// EN: TODO(MAIN-03): add ArcaneResearch compatibility bridge (research, aspects, infusion) in phase 7.
// RU: TODO(MAIN-03): добавить мост совместимости с ArcaneResearch (исследования, аспекты, инфузия) в фазе 7.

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
    // TODO(MAIN-04): fill these from ThEItems / ThEBlocks / ThETileDefinition (phase 3).
    // EN: TODO(MAIN-11): DeferredRegister.createItems/createBlocks do not exist in Forge 1.20.1 — use ForgeRegistries.
    // RU: TODO(MAIN-11): createItems/createBlocks отсутствуют в Forge 1.20.1 — используем ForgeRegistries.
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    // TODO(MAIN-05): MenuType / BlockEntityType / Part registrations after phase 3.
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
        thaumicenergistics.init.ThEItems.register();
        thaumicenergistics.init.ThEParts.register();
        thaumicenergistics.init.ThEMenus.register();
        thaumicenergistics.init.ModCreativeTabs.init();

        // EN: TODO(MAIN-06): split CLIENT entries of ThEConfig into ModConfig.Type.CLIENT.
        // RU: TODO(MAIN-06): вынести CLIENT-поля ThEConfig в ModConfig.Type.CLIENT.
        context.registerConfig(ModConfig.Type.COMMON, thaumicenergistics.config.ThEConfig.COMMON_SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, thaumicenergistics.config.ThEConfig.CLIENT_SPEC);

        modEventBus.addListener(this::commonSetup);

        thaumicenergistics.network.PacketHandler.init();
        // EN: TODO(NET-00): packet payloads are mostly stubs — see PORTING_PLAN.md section 3.12.
        // RU: TODO(NET-00): большинство payload'ов пока заглушки — см. PORTING_PLAN.md раздел 3.12.
        // TODO(MAIN-08): register client setup listeners (colors, models, screens) in phase 5/8.
    }

    // EN: TODO(AE2-13C): hook into the AEKeyType registry event directly when Forge exposes it.
    // RU: TODO(AE2-13C): подключиться напрямую к событию реестра AEKeyType, когда Forge его откроет.
    private void registerAe2KeyType(final RegisterEvent event) {
        if (event.getRegistryKey() == Registries.BLOCK) {
            thaumicenergistics.integration.appeng.ThEAppliedEnergistics.bootstrap();
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // EN: Stub: old mod did its cross-mod integration here.
        // RU: Заглушка: старый мод здесь выполнял интеграцию с другими модами.
        thaumicenergistics.integration.appeng.ThEAppliedEnergistics.init();
        // EN: TODO(AE2-13B): AEKeyTypes registration moved to constructor (was too late in commonSetup).
        // RU: TODO(AE2-13B): регистрация AEKeyTypes перенесена в конструктор (в commonSetup было слишком поздно).
        thaumicenergistics.integration.arcaneresearch.ThEArcaneResearch.registerResearchAndScanning();
        // EN: TODO(MAIN-09): init ThEApi during common setup once all registries are ready.
        // RU: TODO(MAIN-09): инициализировать ThEApi в common setup после готовности всех реестров.
        // EN: TODO(MAIN-10): author assets/thaumicenergistics/research/*.json — registration currently points to a missing file.
        // RU: TODO(MAIN-10): создать assets/.../research/*.json — сейчас регистрация указывает на отсутствующий файл.
    }
}
