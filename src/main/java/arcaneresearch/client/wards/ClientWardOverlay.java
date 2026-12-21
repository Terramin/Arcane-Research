package arcaneresearch.client.wards;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.common.items.wands.foci.ItemFocusWarding;
import arcaneresearch.common.wards.WardClientRegistry;
import arcaneresearch.common.wards.WardEntry;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;

 





@EventBusSubscriber(modid = Arcaneresearch.MODID,
        value = Dist.CLIENT)
public final class ClientWardOverlay {
    private ClientWardOverlay() {
    }

    @SubscribeEvent
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null || !isHoldingWardingFocus(player)) {
            return;
        }

        Map<BlockPos, WardEntry> snapshot =
                WardClientRegistry.snapshot(mc.level.dimension().identifier().toString());
        if (snapshot.isEmpty()) {
            return;
        }

        var cameraPos = event.getLevelRenderState().cameraRenderState.pos;
        var frustum = event.getLevelRenderState().cameraRenderState.cullFrustum;
        var pose = event.getPoseStack();
        var collector = event.getSubmitNodeCollector();
        int tick = player.tickCount;
        for (Map.Entry<BlockPos, WardEntry> ward : snapshot.entrySet()) {
            BlockPos pos = ward.getKey();
            if (!frustum.isVisible(
                    new net.minecraft.world.phys.AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(pos),
                            net.minecraft.world.phys.Vec3.atLowerCornerOf(pos.offset(1, 1, 1))))) {
                continue;
            }
            WardEntry entry = ward.getValue();
            boolean owner = entry.isOwnedBy(player.getUUID());
            
            float r = (float) Math.sin(tick / 2.0F + pos.getX()) * 0.2F + 0.8F;
            float g = (float) Math.sin(tick / 3.0F + pos.getY()) * 0.2F + (owner ? 0.7F : 0.28F);
            float b = (float) Math.sin(tick / 4.0F + pos.getZ()) * 0.2F + 0.28F;
            float alpha = owner ? 0.5F : 0.25F;
            WardRenderHelper.renderBlock(pose, collector, pos,
                    other -> isConnected(snapshot, other, entry),
                    r, g, b, alpha, cameraPos,
                    arcaneresearch.client.renderers.ArcaneRenderTypes::additiveTexturedNoCullNoDepth);
        }
    }

    private static boolean isConnected(Map<BlockPos, WardEntry> wards, BlockPos pos, WardEntry entry) {
        WardEntry other = wards.get(pos);
        return other != null && other.getOwnerUuid().equals(entry.getOwnerUuid());
    }

     
    @SubscribeEvent
    public static void onLeftClick(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide()) {
            spawnWardHitFx(event.getLevel(), event.getPos(), event.getFace());
        }
    }

     
    public static void spawnWardHitFx(Level level, BlockPos pos, Direction face) {
        if (face != null && isWardedForClient(level.dimension().identifier().toString(), pos)) {
            arcaneresearch.client.fx.FXDispatcher.INSTANCE.blockWard(
                    pos.getX(), pos.getY(), pos.getZ(), face, 0.6F, 0.6F, 0.6F);
        }
    }

    private static boolean isWardedForClient(String dimension, BlockPos pos) {
        return WardClientRegistry.get(dimension, pos) != null;
    }

    private static boolean isHoldingWardingFocus(Player player) {
        
        ItemStack stack = player.getMainHandItem();
        return stack.getItem() instanceof IFocusHost wand
                && wand.getFocus(stack) instanceof ItemFocusWarding;
    }
}
