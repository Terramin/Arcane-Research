package thaumicenergistics.item;

// EN: Essentia storage cell. Uses AE2's generic BasicStorageCell with our custom AEKeyType.
// RU: Ячейка хранения эссенции. Использует универсальный BasicStorageCell AE2 с нашим AEKeyType.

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
                63,
                EssentiaKeyType.INSTANCE);
    }
}
