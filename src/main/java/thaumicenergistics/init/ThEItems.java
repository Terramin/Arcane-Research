package thaumicenergistics.init;

// EN: Item registration, replacing the old ThEItems init class.
// RU: Регистрация предметов, заменяет старый класс ThEItems.
// EN: TODO(INIT-04): register the remaining 18 old items (part items, materials, creative cell, dummy aspect).
// RU: TODO(INIT-04): зарегистрировать остальные 18 старых предметов (части, материалы, креативная ячейка, dummy).
// EN: TODO(INIT-04B): item models/lang entries must be added in phase 8 for every registered item.
// RU: TODO(INIT-04B): для каждого предмета добавить модели и записи в lang в фазе 8.

import appeng.core.definitions.AEItems;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import thaumicenergistics.ThaumicEnergistics;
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

    // EN: TODO(ITEM-03): the old ItemDummyAspect carried an aspect in NBT and rendered its icon.
    // RU: TODO(ITEM-03): старый ItemDummyAspect хранил аспект в NBT и рисовал его иконку.
    public static final RegistryObject<Item> DUMMY_ASPECT = ThaumicEnergistics.ITEMS.register(
            "dummy_aspect", () -> new Item(new Item.Properties()));

    // EN: TODO(ITEM-05): the old ItemMaterial had seven distinct material items with recipes.
    // RU: TODO(ITEM-05): старый ItemMaterial имел семь разных материалов с рецептами.
    public static final RegistryObject<Item> ESSENTIA_COMPONENT = ThaumicEnergistics.ITEMS.register(
            "essentia_component", () -> new Item(new Item.Properties()));

    public static void register() {
        // EN: Registrations are static; this method exists so the mod class can force class loading.
        // RU: Регистрации статические; этот метод нужен, чтобы мод-класс мог загрузить класс.
        // EN: TODO(INIT-04C): replace with explicit DeferredRegister wiring once all items are ported.
        // RU: TODO(INIT-04C): заменить на явную привязку DeferredRegister после переноса всех предметов.
    }
}
