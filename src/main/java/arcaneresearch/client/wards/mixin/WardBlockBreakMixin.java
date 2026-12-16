package arcaneresearch.client.wards.mixin;

import arcaneresearch.client.wards.ClientWardOverlay;
import arcaneresearch.common.wards.WardManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

 






@Mixin(MultiPlayerGameMode.class)
public abstract class WardBlockBreakMixin {

    @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void arcaneresearch$skipWardedDig(BlockPos pos, Direction face,
                                              CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.player.isCreative()
                || !WardManager.isWarded(mc.level, pos)) {
            return;
        }
        
        
        ClientWardOverlay.spawnWardHitFx(mc.level, pos, face);
        cir.setReturnValue(false);
    }

     
    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void arcaneresearch$skipWardedBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.player.isCreative()
                || !WardManager.isWarded(mc.level, pos)) {
            return;
        }
        cir.setReturnValue(false);
    }
}
