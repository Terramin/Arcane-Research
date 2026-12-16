package arcaneresearch.discovered.table;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.helper.IDsHelper;
import arcaneresearch.helper.MenuHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;
import arcaneresearch.Arcaneresearch;

@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class DiscoveredTableSetup {
    public static final String TABLE_ID = "cognition_note_table";
    public static final String SINGLE_TABLE_ID = "discovered_table";
    private static Block block;
    private static Block singleTable;
    private static Item singleTableItem;
    private static BlockEntityType<CognitionNoteTableTile> entityType;
    private static MenuType<CognitionNoteTableMenu> menuType;

    public static Block getBlock() {
        return block;
    }

    public static Block getSingleTable() {
        return singleTable;
    }

    public static Item getSingleTableItem() {
        return singleTableItem;
    }

    public static BlockEntityType<CognitionNoteTableTile> getEntityType() {
        return entityType;
    }

    public static MenuType<CognitionNoteTableMenu> getMenuType() {
        return menuType;
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onRegister(RegisterEvent event) {
        Identifier id = IDsHelper.mod(TABLE_ID);
        Identifier singleId = IDsHelper.mod(SINGLE_TABLE_ID);
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            event.register(Registries.BLOCK, id, () -> RegistrationId.with(id, CognitionNoteTableBlock::new));
            block = BuiltInRegistries.BLOCK.getValue(id);
            event.register(Registries.BLOCK, singleId, () -> RegistrationId.with(singleId, DiscoveredTableBlock::new));
            singleTable = BuiltInRegistries.BLOCK.getValue(singleId);
        } else if (event.getRegistryKey().equals(Registries.ITEM)) {
            event.register(Registries.ITEM, singleId,
                    () -> RegistrationId.with(singleId, () -> new BlockItem(singleTable, RegistrationId.item(new Item.Properties()))));
            singleTableItem = BuiltInRegistries.ITEM.getValue(singleId);
        } else if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
            BlockEntityType<CognitionNoteTableTile> beType =
                    new BlockEntityType<>(CognitionNoteTableTile::new, block);
            event.register(Registries.BLOCK_ENTITY_TYPE, id, () -> beType);
            entityType = (BlockEntityType<CognitionNoteTableTile>) (BlockEntityType<?>)
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(id);
        } else if (event.getRegistryKey().equals(Registries.MENU)) {
            MenuType<CognitionNoteTableMenu> menu = MenuHelper.createType(
                    (containerId, inventory, buf) -> new CognitionNoteTableMenu(
                            containerId, inventory, buf.readBlockPos()));
            event.register(Registries.MENU, id, () -> menu);
            menuType = (MenuType<CognitionNoteTableMenu>) (MenuType<?>)
                    BuiltInRegistries.MENU.getValue(id);
        }
    }
}
