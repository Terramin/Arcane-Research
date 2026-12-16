package arcaneresearch.init;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import arcaneresearch.common.lib.compat.RegistryObject;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.potions.PotionFluxTaint;
import arcaneresearch.api.potions.PotionVisExhaust;
import arcaneresearch.common.lib.potions.*;
public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, Arcaneresearch.MODID);
    public static final RegistryObject<MobEffect> FLUX_TAINT =
            RegistryObject.of(MOB_EFFECTS.register("flux_taint", PotionFluxTaint::new));
    public static final RegistryObject<MobEffect> VIS_EXHAUST =
            RegistryObject.of(MOB_EFFECTS.register("vis_exhaust", PotionVisExhaust::new));
    public static final RegistryObject<MobEffect> WARP_WARD =
            RegistryObject.of(MOB_EFFECTS.register("warp_ward", PotionWarpWard::new));
    public static final RegistryObject<MobEffect> UNNATURAL_HUNGER =
            RegistryObject.of(MOB_EFFECTS.register("unnatural_hunger", PotionUnnaturalHunger::new));
    public static final RegistryObject<MobEffect> THAUMARHIA =
            RegistryObject.of(MOB_EFFECTS.register("thaumarhia", PotionThaumarhia::new));
    public static final RegistryObject<MobEffect> SUN_SCORNED =
            RegistryObject.of(MOB_EFFECTS.register("sun_scorned", PotionSunScorned::new));
    public static final RegistryObject<MobEffect> DEATH_GAZE =
            RegistryObject.of(MOB_EFFECTS.register("death_gaze", PotionDeathGaze::new));
    public static final RegistryObject<MobEffect> BLURRED_VISION =
            RegistryObject.of(MOB_EFFECTS.register("blurred_vision", PotionBlurredVision::new));
    public static final RegistryObject<MobEffect> INFECTIOUS_VIS_EXHAUST =
            RegistryObject.of(MOB_EFFECTS.register("infectious_vis_exhaust", PotionInfectiousVisExhaust::new));
    public static final RegistryObject<MobEffect> LIFE_LEACH =
            RegistryObject.of(MOB_EFFECTS.register("life_leach", PotionLifeLeach::new));
}
