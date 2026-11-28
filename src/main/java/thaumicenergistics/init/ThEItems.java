package thaumicenergistics.init;

// EN: Item registration, replacing the old ThEItems init class.
// RU: Регистрация предметов, заменяет старый класс ThEItems.
// EN: Items from the old addon are registered here; part items live in ThEParts.
// RU: Предметы старого аддона регистрируются здесь; части — в ThEParts.

import appeng.core.definitions.AEItems;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.item.ItemDummyAspect;
import thaumicenergistics.item.ItemEssentiaCell;

public final class ThEItems {
    private ThEItems() {
    }

    public static final RegistryObject<Item> ESSENTIA_CELL_1K = ThaumicEnergistics.ITEMS.register(
            "essentia_cell_1k", () -> new ItemEssentiaCell(1, 0.5, AEItems.CELL_COMPONENT_1K));

    public static final RegistryObject<Item> ESSENTIA_CELL_4K = ThaumicEnergistics.ITEMS.register(
            "essentia_cell_4k", () -> new ItemEssentiaCell(4, 1.0, AEItems.CELL_COMPONENT_4K));

    public static final RegistryObject<Item> ESSENTIA_CELL_16K = ThaumicEnergistics.ITEMS.register(
            "essentia_cell_16k", () -> new ItemEssentiaCell(16, 1.5, AEItems.CELL_COMPONENT_16K));

    public static final RegistryObject<Item> ESSENTIA_CELL_64K = ThaumicEnergistics.ITEMS.register(
            "essentia_cell_64k", () -> new ItemEssentiaCell(64, 2.0, AEItems.CELL_COMPONENT_64K));

    public static final RegistryObject<Item> DUMMY_ASPECT = ThaumicEnergistics.ITEMS.register(
            "dummy_aspect", ItemDummyAspect::new);

    public static final RegistryObject<Item> ESSENTIA_COMPONENT = ThaumicEnergistics.ITEMS.register(
            "essentia_component", () -> new Item(new Item.Properties()));

    // EN: Materials from the old ItemMaterial class (simple items with textures and recipes).
    // RU: Материалы из старого класса ItemMaterial.
    public static final RegistryObject<Item> COALESCENCE_CORE = ThaumicEnergistics.ITEMS.register(
            "coalescence_core", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DIFFUSION_CORE = ThaumicEnergistics.ITEMS.register(
            "diffusion_core", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ARCANE_UPGRADE = ThaumicEnergistics.ITEMS.register(
            "upgrade_arcane", () -> new Item(new Item.Properties()));

    public static void register() {
        // EN: Registrations are static; this method exists so the mod class can force class loading.
        // RU: Регистрации статические; этот метод нужен, чтобы мод-класс мог загрузить класс.
    }
}
