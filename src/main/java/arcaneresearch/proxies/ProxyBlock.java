package arcaneresearch.proxies;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
@OnlyIn(Dist.CLIENT)
public class ProxyBlock {
    public static final String[] CRYSTALS = {
            "crystal_air", "crystal_fire", "crystal_water", "crystal_earth",
            "crystal_order", "crystal_entropy", "crystal_flux",
            "crystal_nether", "crystal_ender"
    };
    public static void registerDomain() {
    }
    public static void setupBlocksClient() {
    }
    public static String[] crystalModelPaths() {
        return CRYSTALS.clone();
    }
}
