package arcaneresearch.api.golems.parts;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import arcaneresearch.api.golems.EnumGolemTrait;

import java.util.Locale;

public class GolemLeg {
    private static final GolemPartRegistry<GolemLeg> REGISTRY =
            new GolemPartRegistry<>((leg, id) -> leg.id = id);
    public int id;
    public String key;
    public String[] research;
    public ResourceLocation icon;
    public Object[] components;
    public EnumGolemTrait[] traits;
    public ILegFunction function;
    public PartModel model;

    public GolemLeg(String key, String[] research, ResourceLocation icon, PartModel model,
                    Object[] components, EnumGolemTrait[] traits) {
        this.key = key;
        this.research = research;
        this.icon = icon;
        this.components = components;
        this.traits = traits;
        this.model = model;
        this.function = null;
    }

    public GolemLeg(String key, String[] research, ResourceLocation icon, PartModel model,
                    Object[] components, ILegFunction function, EnumGolemTrait[] traits) {
        this(key, research, icon, model, components, traits);
        this.function = function;
    }

    public static void register(GolemLeg leg) {
        REGISTRY.register(leg);
    }

    public Component getLocalizedName() {
        return Component.translatable("golem.leg." + key.toLowerCase(Locale.ROOT));
    }

    public Component getLocalizedDescription() {
        return Component.translatable("golem.leg.text." + key.toLowerCase(Locale.ROOT));
    }

    public static GolemLeg[] getLegs() {
        return REGISTRY.toArray(new GolemLeg[0]);
    }

    public static GolemLeg getById(int id) {
        return REGISTRY.get(id);
    }

    public interface ILegFunction extends IGenericFunction {
    }
}
