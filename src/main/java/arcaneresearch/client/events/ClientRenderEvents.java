package arcaneresearch.client.events;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectContainer;
import arcaneresearch.api.golems.ISealDisplayer;
import arcaneresearch.api.items.IArchitect;
import arcaneresearch.api.items.IGogglesDisplayExtended;
import arcaneresearch.client.renderers.ArchitectOverlayRenderer;
import arcaneresearch.client.renderers.ScanPopupRenderer;
import arcaneresearch.client.renderers.SealRenderer;
import arcaneresearch.client.renderers.WorldAspectRenderer;
import arcaneresearch.common.items.tools.ItemThaumometer;
import arcaneresearch.common.lib.utils.EntityUtils;
import arcaneresearch.common.tiles.devices.TileArcaneEar;
import arcaneresearch.common.tiles.devices.TileRechargePedestal;
import arcaneresearch.common.tiles.devices.TileRedstoneRelay;
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public class ClientRenderEvents {
    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;
        if (!isHoldingThaumometer(player)) {
            ScanPopupRenderer.reset();
        }
        WorldAspectRenderer.tick();
        
        
    }

     




    @SubscribeEvent
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;
        PoseStack poseStack = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        if (isHoldingSealDisplayer(player)) {
            SealRenderer.renderSeals(poseStack, partialTick, player, collector);
        }
        ItemStack archStack = ArchitectOverlayRenderer.getHeldArchitectStack(player);
        if (!archStack.isEmpty()) {
            
            
            ArchitectOverlayRenderer.renderArchitect(poseStack, player, archStack,
                    partialTick, collector);
        }
        
        
        
        if (EntityUtils.hasGoggles(player) && mc.hitResult instanceof BlockHitResult hit) {
            renderContainerTags(player, poseStack, hit, partialTick, collector);
        }
        if (mc.hitResult instanceof BlockHitResult hit) {
            renderHitText(player, poseStack, collector, hit, partialTick);
        }
    }

     



    private static void renderHitText(Player player, PoseStack poseStack, SubmitNodeCollector collector,
                                      BlockHitResult hit, float partialTick) {
        BlockPos pos = hit.getBlockPos();
        BlockEntity te = player.level().getBlockEntity(pos);
        if (te instanceof TileRedstoneRelay relay) {
            WorldAspectRenderer.drawTextInAir(collector, poseStack, pos.getX(), pos.getY() + 0.3,
                    pos.getZ(), partialTick, "Out: " + relay.getOutputStrength());
            WorldAspectRenderer.drawTextInAir(collector, poseStack, pos.getX(), pos.getY() + 0.55,
                    pos.getZ(), partialTick, "In: " + relay.getInputThreshold());
        }
        if (!EntityUtils.hasGoggles(player)) {
            return;
        }
        if (te instanceof IGogglesDisplayExtended ext) {
            String[] lines = ext.getIGogglesText();
            if (lines != null) {
                net.minecraft.world.phys.Vec3 off = ext.getIGogglesTextOffset();
                for (int i = 0; i < lines.length; i++) {
                    WorldAspectRenderer.drawTextInAir(collector, poseStack,
                            pos.getX() + off.x, pos.getY() + off.y + i * 0.25, pos.getZ() + off.z,
                            partialTick, lines[i]);
                }
            }
        } else if (player.level().getBlockState(pos).getBlock()
                instanceof IGogglesDisplayExtended extBlock) {
            String[] lines = extBlock.getIGogglesText();
            if (lines != null) {
                net.minecraft.world.phys.Vec3 off = extBlock.getIGogglesTextOffset();
                for (int i = 0; i < lines.length; i++) {
                    WorldAspectRenderer.drawTextInAir(collector, poseStack,
                            pos.getX() + off.x, pos.getY() + off.y + i * 0.25, pos.getZ() + off.z,
                            partialTick, lines[i]);
                }
            }
        }
        if (te instanceof TileArcaneEar ear) {
            WorldAspectRenderer.drawTextInAir(collector, poseStack, pos.getX(), pos.getY() + 1,
                    pos.getZ(), partialTick, "Note: " + ear.getNote());
        }
        net.minecraft.world.level.block.state.BlockState targetState =
                player.level().getBlockState(pos);
        if (targetState.is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK)
                && targetState.hasProperty(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTE)) {
            WorldAspectRenderer.drawTextInAir(collector, poseStack, pos.getX(), pos.getY() + 1,
                    pos.getZ(), partialTick, "Note: " + targetState.getValue(
                            net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTE));
        }
    }
    @SubscribeEvent
    public static void onBlockHighlight(ExtractBlockOutlineRenderStateEvent event) {
        if (!(event.getCamera().entity() instanceof Player player)) {
            return;
        }
        BlockPos pos = event.getHitResult().getBlockPos();
        
        
        if (EntityUtils.hasGoggles(player)
                && player.level().getBlockState(pos).is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK)
                && player.tickCount % 5 == 0) {
            arcaneresearch.common.lib.network.PacketHandler.sendToServer(
                    new arcaneresearch.common.lib.network.misc.PacketNote(pos.getX(), pos.getY(),
                            pos.getZ(), player.level().dimension().identifier().toString()));
        }
        ItemStack archStack = ArchitectOverlayRenderer.getHeldArchitectStack(player);
        if (!archStack.isEmpty() && ((IArchitect) archStack.getItem()).useBlockHighlight(archStack)
                && ArchitectOverlayRenderer.shouldRender(player, archStack)) {
            event.setCanceled(true);
        }
    }
    private static void renderContainerTags(Player player, PoseStack poseStack, BlockHitResult hit,
                                            float partialTick, SubmitNodeCollector collector) {
        BlockPos pos = hit.getBlockPos();
        BlockEntity te = player.level().getBlockEntity(pos);
        if (!(te instanceof IAspectContainer container)) {
            return;
        }
        AspectList aspects = container.getAspects();
        if (aspects == null || aspects.size() == 0) {
            return;
        }
        boolean spaceAbove = player.level().isEmptyBlock(pos.above());
        Direction face = spaceAbove ? Direction.UP : hit.getDirection();
        double yOff = spaceAbove ? 0.4 : 0.0;
        if (te instanceof TileRechargePedestal) {
            yOff = 1.1;
        }
        WorldAspectRenderer.drawTagsOnContainer(collector, poseStack,
                pos.getX(), pos.getY() + yOff, pos.getZ(),
                aspects, face, partialTick);
    }

    private static boolean isHoldingSealDisplayer(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && mainHand.getItem() instanceof ISealDisplayer) {
            return true;
        }
        ItemStack offHand = player.getOffhandItem();
        return !offHand.isEmpty() && offHand.getItem() instanceof ISealDisplayer;
    }
    private static boolean isHoldingThaumometer(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && mainHand.getItem() instanceof ItemThaumometer) {
            return true;
        }
        ItemStack offHand = player.getOffhandItem();
        return !offHand.isEmpty() && offHand.getItem() instanceof ItemThaumometer;
    }
}
