package arcaneresearch.client.renderers.compat;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

 



public class ARBlockEntityRenderState<T extends BlockEntity> extends BlockEntityRenderState {
    public T blockEntity;
    public float partialTick;
}
