package arcaneresearch.api.golems.parts;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import arcaneresearch.api.golems.EnumGolemTrait;

import java.util.Locale;

public class GolemAddon {
    private static final GolemPartRegistry<GolemAddon> REGISTRY =
            new GolemPartRegistry<>((addon, id) -> addon.id = id);
    public int id;
    public String key;
    public String[] research;
    public ResourceLocation icon;
    public Object[] components;
    public EnumGolemTrait[] traits;
    public IAddonFunction function;
    public PartModel model;

    public GolemAddon(String key, String[] research, ResourceLocation icon, PartModel model,
                      Object[] components, EnumGolemTrait[] traits) {
        this.key = key;
        this.research = research;
        this.icon = icon;
        this.components = components;
        this.traits = traits;
        this.model = model;
        this.function = null;
    }

    public GolemAddon(String key, String[] research, ResourceLocation icon, PartModel model,
                      Object[] components, IAddonFunction function, EnumGolemTrait[] traits) {
        this(key, research, icon, model, components, traits);
        this.function = function;
    }

    public static void register(GolemAddon addon) {
        REGISTRY.register(addon);
    }

    public Component getLocalizedName() {
        return Component.translatable("golem.addon." + key.toLowerCase(Locale.ROOT));
    }

    public Component getLocalizedDescription() {
        return Component.translatable("golem.addon.text." + key.toLowerCase(Locale.ROOT));
    }

    public static GolemAddon[] getAddons() {
        return REGISTRY.toArray(new GolemAddon[0]);
    }

    public static GolemAddon getById(int id) {
        return REGISTRY.get(id);
    }

    public interface IAddonFunction extends IGenericFunction {
    }
}
