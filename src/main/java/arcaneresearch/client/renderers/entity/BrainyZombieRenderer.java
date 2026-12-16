package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.monster.EntityBrainyZombie;
import arcaneresearch.common.entities.monster.EntityGiantBrainyZombie;

public class BrainyZombieRenderer extends HumanoidMobRenderer<EntityBrainyZombie, BrainyZombieRenderer.State, ZombieModel<BrainyZombieRenderer.State>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/bzombie.png");

    public static class State extends ZombieRenderState {
        public EntityBrainyZombie entity;
        public float partialTick;
    }

    public BrainyZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<State>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EntityBrainyZombie entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    protected void scale(State state, PoseStack poseStack) {
        EntityBrainyZombie entity = state.entity;
        if (entity instanceof EntityGiantBrainyZombie giant) {
            float s = giant.getScale();
            poseStack.scale(s, s, s);
        }
        super.scale(state, poseStack);
    }
}
