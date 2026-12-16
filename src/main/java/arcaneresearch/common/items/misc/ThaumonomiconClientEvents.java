package arcaneresearch.common.items.misc;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.gui.screens.ResearchBrowserScreen;
import arcaneresearch.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;









@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ThaumonomiconClientEvents {
    private ThaumonomiconClientEvents() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getItemStack().getItem() instanceof ThaumonomiconItem)) {
            return;
        }
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            return;
        }
        SoundEvent page = ModSounds.PAGE.get();
        player.level().playLocalSound(
                player.getX(),
                player.getY(),
                player.getZ(),
                page,
                SoundSource.PLAYERS,
                1.0f,
                1.0f,
                false
        );
        Minecraft.getInstance().setScreenAndShow(new ResearchBrowserScreen());
    }
}
