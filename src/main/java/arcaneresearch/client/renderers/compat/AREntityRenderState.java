package arcaneresearch.client.renderers.compat;
import arcaneresearch.client.renderers.compat.AREntityRenderState;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

 
public class AREntityRenderState extends EntityRenderState {
    public Entity entity;
    public float partialTick;
}
