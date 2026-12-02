package arcaneresearch.common.items.tainted;

import arcaneresearch.Arcaneresearch;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Tier;

public final class TaintedMaterials {
    public static final Tier TOOL_HOLLOW = new Tier() {
        public int getUses() { return 200; }
        public float getSpeed() { return 4.0F; }
        public float getAttackDamageBonus() { return -0.5F; }
        public int getLevel() { return 1; }
        public int getEnchantmentValue() { return 5; }
        public Ingredient getRepairIngredient() {
            return Ingredient.of(net.minecraft.world.item.Items.BONE);
        }
    };

    public static final Tier TOOL_SHADOW = new Tier() {
        public int getUses() { return 2500; }
        public float getSpeed() { return 17.0F; }
        public float getAttackDamageBonus() { return 6.0F; }
        public int getLevel() { return 3; }
        public int getEnchantmentValue() { return 30; }
        public Ingredient getRepairIngredient() {
            return Ingredient.of(TaintedItems.SHADOWMETAL_INGOT.get());
        }
    };

    public static final ArmorMaterial ARMOR_SHADOWFORTRESS = armor(
            "shadow_fortress", new int[]{4, 10, 6, 0}, 3000, 30,
            SoundEvents.ARMOR_EQUIP_IRON, TaintedItems.SHADOWMETAL_INGOT, 3.0F, 0.0F);

    public static final ArmorMaterial ARMOR_VOIDFORTRESS = armor(
            "void_fortress", new int[]{4, 8, 6, 0}, 300, 30,
            SoundEvents.ARMOR_EQUIP_IRON, arcaneresearch.init.ModItems.VOID_METAL_INGOT, 2.0F, 0.0F);

    private static ArmorMaterial armor(String name, int[] protection, int durabilityFactor,
                                       int enchantmentValue, net.minecraft.sounds.SoundEvent equipSound,
                                       net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item> repair,
                                       float toughness, float knockback) {
        int[] durability = {13, 15, 16, 11};
        return new ArmorMaterial() {
            public int getDurabilityForType(ArmorItem.Type type) {
                return durability[type.ordinal()] * durabilityFactor;
            }
            public int getDefenseForType(ArmorItem.Type type) {
                return protection[type.ordinal()];
            }
            public int getEnchantmentValue() { return enchantmentValue; }
            public net.minecraft.sounds.SoundEvent getEquipSound() { return equipSound; }
            public Ingredient getRepairIngredient() {
                return Ingredient.of(repair.get());
            }
            public String getName() { return Arcaneresearch.MODID + ":" + name; }
            public float getToughness() { return toughness; }
            public float getKnockbackResistance() { return knockback; }
        };
    }
}
