package arcaneresearch.common.items.tools;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchMaterials;
import arcaneresearch.api.items.IVisDiscountGear;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * Ported from ThaumicTinkerBase KamiFeature/IchoriumTools/IchorclothArmorItem:
 * four unbreakable Ichorium tools and four Ichorcloth armor pieces with vis discount.
 *
 * <p>Self-contained registration: no existing Java file is modified.</p>
 */
public final class IchorGear {
    public static final ResourceLocation ICHORIUM_PICKAXE = id("ichorium_pickaxe");
    public static final ResourceLocation ICHORIUM_SHOVEL = id("ichorium_shovel");
    public static final ResourceLocation ICHORIUM_AXE = id("ichorium_axe");
    public static final ResourceLocation ICHORIUM_SWORD = id("ichorium_sword");
    public static final ResourceLocation ICHORCLOTH_COWL = id("ichorcloth_cowl");
    public static final ResourceLocation ICHORCLOTH_ROBE = id("ichorcloth_robe");
    public static final ResourceLocation ICHORCLOTH_LEGGINGS = id("ichorcloth_leggings");
    public static final ResourceLocation ICHORCLOTH_BOOTS = id("ichorcloth_boots");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    public static final Tier ICHOR_TOOL = new Tier() {
        @Override
        public int getUses() {
            return 1;
        }

        @Override
        public float getSpeed() {
            return 10.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 5.0F;
        }

        @Override
        public int getLevel() {
            return 4;
        }

        @Override
        public int getEnchantmentValue() {
            return 25;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }
    };

    public static final ArmorMaterial ICHORCLOTH_ARMOR = new ArmorMaterial() {
        private static final int[] DEFENSE = {3, 8, 6, 3};
        private static final int[] DURABILITY = {11, 16, 15, 13};

        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return DURABILITY[type.ordinal()];
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return DEFENSE[type.ordinal()];
        }

        @Override
        public int getEnchantmentValue() {
            return 20;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }

        @Override
        public net.minecraft.sounds.SoundEvent getEquipSound() {
            return ArcaneresearchMaterials.ARMORMAT_THAUMIUM.getEquipSound();
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }

        @Override
        public String getName() {
            return Arcaneresearch.MODID + ":ichorcloth";
        }
    };

    private IchorGear() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static Item.Properties properties() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC);
    }

    public static void register(net.minecraftforge.registries.DeferredRegister<Item> items) {
        items.register(ICHORIUM_PICKAXE.getPath(), () -> new IchorPickaxe(ICHOR_TOOL, properties()));
        items.register(ICHORIUM_SHOVEL.getPath(), () -> new IchorShovel(ICHOR_TOOL, properties()));
        items.register(ICHORIUM_AXE.getPath(), () -> new IchorAxe(ICHOR_TOOL, properties()));
        items.register(ICHORIUM_SWORD.getPath(), () -> new IchorSword(ICHOR_TOOL, properties()));
        items.register(ICHORCLOTH_COWL.getPath(), () -> new IchorclothArmor(ArmorItem.Type.HELMET, 4));
        items.register(ICHORCLOTH_ROBE.getPath(), () -> new IchorclothArmor(ArmorItem.Type.CHESTPLATE, 4));
        items.register(ICHORCLOTH_LEGGINGS.getPath(), () -> new IchorclothArmor(ArmorItem.Type.LEGGINGS, 4));
        items.register(ICHORCLOTH_BOOTS.getPath(), () -> new IchorclothArmor(ArmorItem.Type.BOOTS, 3));
    }

    public static ItemStack creativeStack(BuildCreativeModeTabContentsEvent event, Item item) {
        for (Map.Entry<ItemStack, CreativeModeTab.TabVisibility> entry : event.getEntries()) {
            if (entry.getKey().is(item)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static final class IchorPickaxe extends PickaxeItem {
        public IchorPickaxe(Tier tier, Properties properties) {
            super(tier, 2, -2.8F, properties);
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }
    }

    public static final class IchorShovel extends ShovelItem {
        public IchorShovel(Tier tier, Properties properties) {
            super(tier, 1, -3.0F, properties);
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }
    }

    public static final class IchorAxe extends AxeItem {
        public IchorAxe(Tier tier, Properties properties) {
            super(tier, 3.0F, -3.0F, properties);
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }
    }

    public static final class IchorSword extends SwordItem {
        public IchorSword(Tier tier, Properties properties) {
            super(tier, 4, -2.4F, properties);
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }
    }

    public static final class IchorclothArmor extends ArmorItem implements IVisDiscountGear {
        private static final String ARMOR_TEXTURE = Arcaneresearch.MODID + ":textures/entity/armor/ichor_1.png";
        private static final String ARMOR_TEXTURE_OVERLAY = Arcaneresearch.MODID + ":textures/entity/armor/ichor_2.png";

        private final int visDiscount;

        public IchorclothArmor(Type type, int visDiscount) {
            super(ICHORCLOTH_ARMOR, type, properties());
            this.visDiscount = visDiscount;
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
            return type == null ? ARMOR_TEXTURE : ARMOR_TEXTURE_OVERLAY;
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }

        @Override
        public int getVisDiscount(ItemStack stack, Player player) {
            return visDiscount;
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                   TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            tooltip.add(Component.translatable("tc.visdiscount").append(": " + visDiscount + "%")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
