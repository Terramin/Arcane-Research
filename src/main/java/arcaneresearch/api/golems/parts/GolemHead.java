package arcaneresearch.api.golems.parts;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import arcaneresearch.api.golems.EnumGolemTrait;

import java.util.Locale;

public class GolemHead {
    private static final GolemPartRegistry<GolemHead> REGISTRY =
            new GolemPartRegistry<>((head, id) -> head.id = id);
    public int id;
    public String key;
    public String[] research;
    public ResourceLocation icon;
    public Object[] components;
    public EnumGolemTrait[] traits;
    public IHeadFunction function;
    public PartModel model;

    public GolemHead(String key, String[] research, ResourceLocation icon, PartModel model,
                     Object[] components, EnumGolemTrait[] traits) {
        this.key = key;
        this.research = research;
        this.icon = icon;
        this.components = components;
        this.traits = traits;
        this.model = model;
        this.function = null;
    }

    public GolemHead(String key, String[] research, ResourceLocation icon, PartModel model,
                     Object[] components, IHeadFunction function, EnumGolemTrait[] traits) {
        this(key, research, icon, model, components, traits);
        this.function = function;
    }

    public static void register(GolemHead head) {
        REGISTRY.register(head);
    }

    public Component getLocalizedName() {
        return Component.translatable("golem.head." + key.toLowerCase(Locale.ROOT));
    }

    public Component getLocalizedDescription() {
        return Component.translatable("golem.head.text." + key.toLowerCase(Locale.ROOT));
    }

    public static GolemHead[] getHeads() {
        return REGISTRY.toArray(new GolemHead[0]);
    }

    public static GolemHead getById(int id) {
        return REGISTRY.get(id);
    }

    public interface IHeadFunction extends IGenericFunction {
    }
}
