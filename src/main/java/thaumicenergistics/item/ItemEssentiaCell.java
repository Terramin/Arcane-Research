package thaumicenergistics.item;

// EN: Essentia storage cell. Uses AE2's generic BasicStorageCell with our custom AEKeyType.
// RU: Ячейка хранения эссенции. Использует универсальный BasicStorageCell AE2 с нашим AEKeyType.
// EN: TODO(ITEM-04): the old cell had its own ICellHandler + 63-slot EssentiaCellConfig; now delegated to AE2.
// RU: TODO(ITEM-04): старая ячейка имела свой ICellHandler и EssentiaCellConfig на 63 слота; теперь делегируем AE2.
// EN: TODO(ITEM-04B): rebalance bytes per type against 1k/4k/16k/64k capacities (see EssentiaKeyType.getAmountPerByte).
// RU: TODO(ITEM-04B): пересчитать байты на тип под ёмкости 1k/4k/16k/64k (см. EssentiaKeyType.getAmountPerByte).
// EN: TODO(ITEM-04C): restore shift-right-click disassembly into component + housing.
// RU: TODO(ITEM-04C): вернуть разборку Shift+ПКМ на компонент и корпус.

import appeng.core.definitions.AEItems;
import appeng.items.storage.BasicStorageCell;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import thaumicenergistics.integration.appeng.EssentiaKeyType;

public final class ItemEssentiaCell extends BasicStorageCell {
    public ItemEssentiaCell(int kilobytes, double idleDrain, ItemLike coreItem) {
        super(new Item.Properties().stacksTo(1),
                coreItem,
                AEItems.ITEM_CELL_HOUSING,
                idleDrain,
                kilobytes,
                kilobytes * 8,
                // EN: TODO(ITEM-04D): essentia cells used 63 config slots in RV6.
                // RU: TODO(ITEM-04D): ячейки эссенции в RV6 имели 63 слота конфигурации.
                63,
                EssentiaKeyType.INSTANCE);
    }
}
