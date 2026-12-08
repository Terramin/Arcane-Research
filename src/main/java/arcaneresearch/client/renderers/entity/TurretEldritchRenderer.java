package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.construct.EntityTurretEldritch;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class TurretEldritchRenderer extends EntityRenderer<EntityTurretEldritch> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/focus_turret_eldritch.png");

    public TurretEldritchRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull EntityTurretEldritch entity) {
        return TEXTURE;
    }

    @Override
    public void render(@NotNull EntityTurretEldritch turret, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        TurretFocusRender.render(turret, partialTicks, poseStack, buffer, packedLight, TEXTURE);
    }

    @Override
    protected boolean shouldShowName(@NotNull EntityTurretEldritch entity) {
        return false;
    }
}
