package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.items.IVisDiscountGear;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.EnumMap;
import java.util.Map;







public final class IchorGear {
    public static final Identifier ICHORIUM_PICKAXE = id("ichorium_pickaxe");
    public static final Identifier ICHORIUM_SHOVEL = id("ichorium_shovel");
    public static final Identifier ICHORIUM_AXE = id("ichorium_axe");
    public static final Identifier ICHORIUM_SWORD = id("ichorium_sword");
    public static final Identifier ICHORCLOTH_COWL = id("ichorcloth_cowl");
    public static final Identifier ICHORCLOTH_ROBE = id("ichorcloth_robe");
    public static final Identifier ICHORCLOTH_LEGGINGS = id("ichorcloth_leggings");
    public static final Identifier ICHORCLOTH_BOOTS = id("ichorcloth_boots");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    public static final ToolMaterial ICHOR_TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1, 10.0F, 5.0F, 25, ItemTags.NETHERITE_TOOL_MATERIALS);

    public static final ArmorMaterial ICHORCLOTH_ARMOR = new ArmorMaterial(
            1,
            defense(3, 8, 6, 3),
            20,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0F,
            0.0F,
            ItemTags.REPAIRS_IRON_ARMOR,
            EquipmentAssets.IRON);

    private static Map<ArmorType, Integer> defense(int helmet, int chestplate, int leggings, int boots) {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.HELMET, helmet);
        map.put(ArmorType.CHESTPLATE, chestplate);
        map.put(ArmorType.LEGGINGS, leggings);
        map.put(ArmorType.BOOTS, boots);
        return map;
    }

    private IchorGear() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static Item.Properties properties() {
        return RegistrationId.item(new Item.Properties()).stacksTo(1).rarity(Rarity.EPIC);
    }

    private static Item.Properties unbreakable(Item.Properties properties) {
        return properties.component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, ICHORIUM_PICKAXE.getPath(), () -> new IchorPickaxe(ICHOR_TOOL, properties()));
        RegistrationId.register(items, ICHORIUM_SHOVEL.getPath(), () -> new IchorShovel(ICHOR_TOOL, properties()));
        RegistrationId.register(items, ICHORIUM_AXE.getPath(), () -> new IchorAxe(ICHOR_TOOL, properties()));
        RegistrationId.register(items, ICHORIUM_SWORD.getPath(), () -> new IchorSword(ICHOR_TOOL, properties()));
        RegistrationId.register(items, ICHORCLOTH_COWL.getPath(), () -> new IchorclothArmor(ArmorType.HELMET, 4));
        RegistrationId.register(items, ICHORCLOTH_ROBE.getPath(), () -> new IchorclothArmor(ArmorType.CHESTPLATE, 4));
        RegistrationId.register(items, ICHORCLOTH_LEGGINGS.getPath(), () -> new IchorclothArmor(ArmorType.LEGGINGS, 4));
        RegistrationId.register(items, ICHORCLOTH_BOOTS.getPath(), () -> new IchorclothArmor(ArmorType.BOOTS, 3));
    }

    public static ItemStack creativeStack(BuildCreativeModeTabContentsEvent event, Item item) {
        for (ItemStack stack : event.getParentEntries()) {
            if (stack.is(item)) {
                return stack;
            }
        }
        return null;
    }

    public static final class IchorPickaxe extends Item {
        public IchorPickaxe(ToolMaterial tier, Properties properties) {
            super(unbreakable(properties).pickaxe(tier, 2.0F, -2.8F));
        }
    }

    public static final class IchorShovel extends Item {
        public IchorShovel(ToolMaterial tier, Properties properties) {
            super(unbreakable(properties).shovel(tier, 1.0F, -3.0F));
        }
    }

    public static final class IchorAxe extends Item {
        public IchorAxe(ToolMaterial tier, Properties properties) {
            super(unbreakable(properties).axe(tier, 3.0F, -3.0F));
        }
    }

    public static final class IchorSword extends Item {
        public IchorSword(ToolMaterial tier, Properties properties) {
            super(unbreakable(properties).sword(tier, 4.0F, -2.4F));
        }
    }

    public static final class IchorclothArmor extends Item implements IVisDiscountGear {
        private static final String ARMOR_TEXTURE = Arcaneresearch.MODID + ":textures/entity/armor/ichor_1.png";
        private static final String ARMOR_TEXTURE_OVERLAY = Arcaneresearch.MODID + ":textures/entity/armor/ichor_2.png";

        private final int visDiscount;

        public IchorclothArmor(ArmorType type, int visDiscount) {
            super(unbreakable(properties()).humanoidArmor(ICHORCLOTH_ARMOR, type));
            this.visDiscount = visDiscount;
        }

        public String getArmorTexture(ItemStack stack, net.minecraft.world.entity.Entity entity,
                                      net.minecraft.world.entity.EquipmentSlot slot, String type) {
            return type == null ? ARMOR_TEXTURE : ARMOR_TEXTURE_OVERLAY;
        }

        @Override
        public int getVisDiscount(ItemStack stack, Player player) {
            return visDiscount;
        }
    }
}
