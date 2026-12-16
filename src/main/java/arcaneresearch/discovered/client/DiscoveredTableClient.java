package arcaneresearch.discovered.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.discovered.table.CognitionNoteTableMenu;
import arcaneresearch.discovered.table.DiscoveredTableSetup;
import arcaneresearch.discovered.table.HexResearchNoteData;
import arcaneresearch.discovered.table.HexResearchTableMenu;
import arcaneresearch.discovered.table.MsgSyncNote;

 





@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public class DiscoveredTableClient {

     





    public static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(Arcaneresearch.MODID);
    public static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(Arcaneresearch.MODID);

    static {
        MenuScreens.ScreenConstructor<CognitionNoteTableMenu, CognitionNoteTableScreen> cognitionScreen =
                CognitionNoteTableScreen::new;
        MENU_SCREENS.register(DiscoveredTableSetup.TABLE_ID, () -> cognitionScreen);

        MenuScreens.ScreenConstructor<HexResearchTableMenu, HexResearchTableScreen> hexScreen =
                HexResearchTableScreen::new;
        MENU_SCREENS.register("hex_note_table", () -> hexScreen);

        registerBlockEntity(DiscoveredTableSetup.TABLE_ID, CognitionNoteTableRenderer::new);
        registerBlockEntity("hex_note_table", HexNoteTableRenderer::new);
    }

    public static void registerRegistries(IEventBus modBus) {
        MENU_SCREENS.register(modBus);
        BLOCK_ENTITY_RENDERERS.register(modBus);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MsgSyncNote.setClientHandler(DiscoveredTableClient::handleSyncNote));
    }

    private static <B extends BlockEntity,
            S extends BlockEntityRenderState> void registerBlockEntity(
            String name,
            BlockEntityRendererProvider<B, S> provider) {
        BLOCK_ENTITY_RENDERERS.register(name, () -> provider);
    }

    private static void handleSyncNote(CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || tag == null) {
            return;
        }
        try {
            if (mc.player.containerMenu instanceof HexResearchTableMenu menu) {
                ItemStack stack = menu.getSlot(1).getItem();
                if (!stack.isEmpty()) {
                    HexResearchNoteData data = new HexResearchNoteData();
                    data.readFromNBT(tag);
                    HexResearchNoteData.updateData(stack, data);
                }
            }
        } catch (Exception ignored) {
        }
        if (mc.gui.screen() instanceof HexResearchTableScreen screen) {
            screen.applySync(tag);
        }
    }
}
