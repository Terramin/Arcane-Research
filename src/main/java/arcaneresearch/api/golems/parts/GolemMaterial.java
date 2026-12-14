package arcaneresearch.api.golems.parts;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.golems.EnumGolemTrait;

import java.util.Locale;

public class GolemMaterial {
    private static final GolemPartRegistry<GolemMaterial> REGISTRY =
            new GolemPartRegistry<>((material, id) -> material.id = id);
    public int id;
    public String key;
    public String[] research;
    public ResourceLocation texture;
    public int itemColor;
    public int healthMod;
    public int armor;
    public int damage;
    public ItemStack componentBase;
    public ItemStack componentMechanism;
    public EnumGolemTrait[] traits;

    public GolemMaterial(String key, String[] research, ResourceLocation texture, int itemColor,
                         int hp, int armor, int damage, ItemStack compBase, ItemStack compMech,
                         EnumGolemTrait[] traits) {
        this.key = key;
        this.research = research;
        this.texture = texture;
        this.itemColor = itemColor;
        this.componentBase = compBase;
        this.componentMechanism = compMech;
        this.healthMod = hp;
        this.armor = armor;
        this.traits = traits;
        this.damage = damage;
    }

    public static void register(GolemMaterial material) {
        REGISTRY.register(material);
    }

    public Component getLocalizedName() {
        return Component.translatable("golem.material." + key.toLowerCase(Locale.ROOT));
    }

    public Component getLocalizedDescription() {
        return Component.translatable("golem.material.text." + key.toLowerCase(Locale.ROOT));
    }

    public static GolemMaterial[] getMaterials() {
        return REGISTRY.toArray(new GolemMaterial[0]);
    }

    public static GolemMaterial getById(int id) {
        return REGISTRY.get(id);
    }
}
