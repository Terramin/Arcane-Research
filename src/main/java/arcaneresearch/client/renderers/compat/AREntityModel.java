package arcaneresearch.client.renderers.compat;
import arcaneresearch.client.renderers.compat.AREntityModel;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

 




public abstract class AREntityModel<T extends Entity> extends EntityModel<ARLivingEntityRenderState> {
    protected AREntityModel(ModelPart root) {
        super(root);
    }

    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
    }

    @Override
    public void setupAnim(ARLivingEntityRenderState state) {
        if (state.entity instanceof Entity entity) {
            @SuppressWarnings("unchecked")
            T cast = (T) entity;
            this.setupAnim(cast, state.walkAnimationPos, state.walkAnimationSpeed,
                    state.ageInTicks, state.yRot, state.xRot);
        }
    }
}
