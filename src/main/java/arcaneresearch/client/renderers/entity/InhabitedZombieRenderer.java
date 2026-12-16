package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
public class InhabitedZombieRenderer extends ZombieRenderer {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/czombie.png");
    public InhabitedZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
    @Override
    public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.ZombieRenderState state) {
        return TEXTURE;
    }
}
