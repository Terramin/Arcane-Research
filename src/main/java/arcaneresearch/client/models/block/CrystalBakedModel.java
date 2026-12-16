package arcaneresearch.client.models.block;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import arcaneresearch.client.renderers.block.CrystalModel;
import javax.annotation.Nullable;



public class CrystalBakedModel extends CrystalModel {
    public CrystalBakedModel(@Nullable TextureAtlasSprite sprite) {
        super(sprite);
    }
    public static CrystalBakedModel create() {
        return new CrystalBakedModel(null);
    }
}
