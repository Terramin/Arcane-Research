package arcaneresearch.client.events;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.lib.events.WandHudHandler;
import arcaneresearch.client.lib.events.WandRenderingHandler;
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public class WandClientEvents {
    private static final WandRenderingHandler WAND_HANDLER = new WandRenderingHandler();
    private static final WandHudHandler HUD_HANDLER = new WandHudHandler();
    @SubscribeEvent
    public static void renderHud(RenderHudEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ItemStack held = WandRenderingHandler.heldWand(mc.player);
        if (!held.isEmpty()) {
            HUD_HANDLER.renderCastingWandHud(mc, event.getGuiGraphics(),
                    mc.getDeltaTracker().getGameTimeDeltaPartialTick(true), mc.player,
                    System.nanoTime() / 1000000L, held);
        }
    }

    @SubscribeEvent
    public static void onMouseButton(net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre event) {
        if (event.getButton() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            WandRenderingHandler.leftMouseDown =
                    event.getAction() == com.mojang.blaze3d.platform.InputConstants.PRESS;
        }
    }

    @SubscribeEvent
    public static void renderRadial(RenderHudEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        WAND_HANDLER.handleFociRadial(mc, System.nanoTime() / 1000000L, event);
    }
}
