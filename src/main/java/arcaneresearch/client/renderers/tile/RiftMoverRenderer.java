package arcaneresearch.client.renderers.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.RiftGeometry;
import arcaneresearch.common.blocks.devices.BlockRiftMover;
import arcaneresearch.common.lib.utils.EntityUtils;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.common.tiles.devices.TileRiftMoverOutput;
import arcaneresearch.common.tiles.essentia.TileRiftJar;

/**
 * Draws the rift mover OBJ models and, for the Metaspatial Extruder, a grid
 * preview of the rift stored in the jar below when the player wears goggles.
 */
@OnlyIn(Dist.CLIENT)
public class RiftMoverRenderer implements BlockEntityRenderer<TileArcaneresearch> {
    private static final ResourceLocation GRID =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/gridblock.png");

    private final RiftMoverModels.Kind kind;
    private final RiftGeometry geometry = new RiftGeometry();

    public RiftMoverRenderer(BlockEntityRendererProvider.Context context) {
        this(context, RiftMoverModels.Kind.INPUT);
    }

    protected RiftMoverRenderer(BlockEntityRendererProvider.Context context, RiftMoverModels.Kind kind) {
        this.kind = kind;
    }

    @Override
    public void render(@NotNull TileArcaneresearch tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        boolean connector = tile.getBlockState().hasProperty(BlockRiftMover.CONNECTED)
                && tile.getBlockState().getValue(BlockRiftMover.CONNECTED);
        RiftMoverModels.render(poseStack, buffer, kind, connector, packedLight, packedOverlay);

        if (kind != RiftMoverModels.Kind.OUTPUT || !(tile instanceof TileRiftMoverOutput output)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !EntityUtils.hasGoggles(mc.player)) {
            return;
        }
        Vec3 origin = output.findLocalRiftPos();
        if (origin == null || tile.getLevel() == null) {
            return;
        }
        BlockEntity below = tile.getLevel().getBlockEntity(tile.getBlockPos().below());
        if (below instanceof TileRiftJar jar && jar.hasRift()) {
            poseStack.pushPose();
            try {
                poseStack.translate(origin.x, origin.y, origin.z);
                geometry.renderSolidLayer(poseStack, buffer, jar.getRift(), 0.0f,
                        tile.getLevel().getGameTime() + partialTicks, 6,
                        0.75f, 0.75f, 0.75f, 1.0f, GRID);
            } finally {
                poseStack.popPose();
            }
        }
    }
}
