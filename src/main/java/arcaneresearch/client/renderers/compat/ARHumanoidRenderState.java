package arcaneresearch.client.renderers.compat;
import arcaneresearch.client.renderers.compat.ARHumanoidRenderState;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;

 
public class ARHumanoidRenderState extends HumanoidRenderState {
    public LivingEntity entity;
    public float partialTick;
}
