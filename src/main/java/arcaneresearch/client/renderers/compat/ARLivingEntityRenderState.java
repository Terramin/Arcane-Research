package arcaneresearch.client.renderers.compat;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

 
public class ARLivingEntityRenderState extends LivingEntityRenderState {
    public LivingEntity entity;
    public float partialTick;
}
