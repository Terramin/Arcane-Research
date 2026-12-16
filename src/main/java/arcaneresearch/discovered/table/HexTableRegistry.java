package arcaneresearch.discovered.table;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.helper.MenuHelper;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class HexTableRegistry {
    public static MenuType<HexResearchTableMenu> MENU;
    public static Block NOTE_BLOCK;
    public static BlockEntityType<HexNoteTableTile> TILE;

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static class Reg {
        @SubscribeEvent
        public static void onRegister(RegisterEvent event) {
            if (event.getRegistryKey().equals(Registries.MENU)) {
                MENU = MenuHelper.createType(HexResearchTableMenu::new);
                final MenuType<HexResearchTableMenu> type = MENU;
                event.register(Registries.MENU,
                        net.minecraft.resources.Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "hex_note_table"),
                        () -> type);
            }
            if (event.getRegistryKey().equals(Registries.BLOCK)) {
                final net.minecraft.resources.Identifier noteId =
                        net.minecraft.resources.Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "hex_note_table");
                event.register(Registries.BLOCK, noteId, () -> {
                    NOTE_BLOCK = RegistrationId.with(noteId, HexNoteTableBlock::new);
                    return NOTE_BLOCK;
                });
            }
            if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
                if (NOTE_BLOCK == null) {
                    Arcaneresearch.LOGGER.error("Cannot register BlockEntityType: NOTE_BLOCK is null. Registration order issue.");
                    return;
                }
                final Block note = NOTE_BLOCK;
                TILE = new BlockEntityType<>(HexNoteTableTile::new, note);
                final BlockEntityType<HexNoteTableTile> tile = TILE;
                event.register(Registries.BLOCK_ENTITY_TYPE,
                        net.minecraft.resources.Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "hex_note_table"),
                        () -> tile);
            }
        }
    }
}