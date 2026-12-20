package arcaneresearch.common.items.tainted;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.compat.RegistryObject;
import arcaneresearch.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class TaintedItems {
    public static RegistryObject<Item> SHADOWMETAL_INGOT;
    public static RegistryObject<Item> SHADOW_CLOTH;
    public static RegistryObject<Item> CRIMSON_STAINED_CLOTH;
    public static RegistryObject<Item> WARPED_UNBALANCED_SHARD;
    public static RegistryObject<Item> TAINTED_UNBALANCED_SHARD;
    public static RegistryObject<Item> SHARD_OF_CREATION;
    public static RegistryObject<Item> THAUMIC_ALLOY_PLATING;
    public static RegistryObject<Item> CRIMSON_PLATING;
    public static RegistryObject<Item> SHADOWMETAL_NUGGET;
    public static RegistryObject<Item> PRIMORDIAL_NODULE;
    public static RegistryObject<Item> PRIMORDIAL_MOTE;
    public static RegistryObject<Item> FRAGMENT_OF_CREATION;

    public static RegistryObject<Item> SHADOWMETAL_PICK;
    public static RegistryObject<Item> SHADOWMETAL_SHOVEL;
    public static RegistryObject<Item> SHADOWMETAL_AXE;
    public static RegistryObject<Item> SHADOWMETAL_HOE;
    public static RegistryObject<Item> SHADOWMETAL_SWORD;
    public static RegistryObject<Item> HOLLOW_DAGGER;

    public static RegistryObject<Item> SHADOWFORTRESS_HELMET;
    public static RegistryObject<Item> SHADOWFORTRESS_CHESTPLATE;
    public static RegistryObject<Item> SHADOWFORTRESS_LEGGINGS;
    public static RegistryObject<Item> VOIDFORTRESS_HELMET;
    public static RegistryObject<Item> VOIDFORTRESS_CHESTPLATE;
    public static RegistryObject<Item> VOIDFORTRESS_LEGGINGS;

    public static RegistryObject<Item> WARP_FERTILIZER;
    public static RegistryObject<Item> CRIMSON_BLOOD;
    public static RegistryObject<Item> MAGIC_FUNGUAR;
    public static RegistryObject<Item> VOID_BLOOD;

    public static RegistryObject<Item> FOCUS_LUMOS;
    public static RegistryObject<Item> FOCUS_MAGE_MACE;
    public static RegistryObject<Item> FOCUS_TAINT_SWARM;
    public static RegistryObject<Item> FOCUS_VIS_SHARD;
    public static RegistryObject<Item> LUMOS_RING;

    private static RegistryObject<Item> reg(DeferredRegister<Item> items, String name, Supplier<Item> supplier) {
        return RegistryObject.of(RegistrationId.register(items, name, supplier));
    }

    public static void register(DeferredRegister<Item> items) {
        SHADOWMETAL_INGOT = reg(items, "shadowmetal_ingot", () -> simple(Rarity.UNCOMMON));
        SHADOW_CLOTH = reg(items, "shadow_cloth", () -> simple(Rarity.UNCOMMON));
        CRIMSON_STAINED_CLOTH = reg(items, "crimson_stained_cloth", () -> simple(Rarity.UNCOMMON));
        WARPED_UNBALANCED_SHARD = reg(items, "warped_unbalanced_shard", () -> new Item(RegistrationId.item(new Item.Properties())));
        TAINTED_UNBALANCED_SHARD = reg(items, "tainted_unbalanced_shard", () -> new Item(RegistrationId.item(new Item.Properties())));
        SHARD_OF_CREATION = reg(items, "shard_of_creation", () -> simple(Rarity.EPIC));
        THAUMIC_ALLOY_PLATING = reg(items, "thaumic_alloy_plating", () -> simple(Rarity.UNCOMMON));
        CRIMSON_PLATING = reg(items, "crimson_plating", () -> simple(Rarity.UNCOMMON));
        SHADOWMETAL_NUGGET = reg(items, "shadowmetal_nugget", () -> simple(Rarity.UNCOMMON));
        PRIMORDIAL_NODULE = reg(items, "primordial_nodule", () -> simple(Rarity.EPIC));
        PRIMORDIAL_MOTE = reg(items, "primordial_mote", () -> simple(Rarity.EPIC));
        FRAGMENT_OF_CREATION = reg(items, "fragment_of_creation", () -> simple(Rarity.EPIC));

        SHADOWMETAL_PICK = reg(items, "shadowmetal_pickaxe",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalPickaxeItem::new);
        SHADOWMETAL_SHOVEL = reg(items, "shadowmetal_shovel",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalShovelItem::new);
        SHADOWMETAL_AXE = reg(items, "shadowmetal_axe",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalAxeItem::new);
        SHADOWMETAL_HOE = reg(items, "shadowmetal_hoe",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalHoeItem::new);
        SHADOWMETAL_SWORD = reg(items, "shadowmetal_sword",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalSwordItem::new);
        HOLLOW_DAGGER = reg(items, "hollow_dagger", HollowDaggerItem::new);

        SHADOWFORTRESS_HELMET = reg(items, "shadowfortress_helmet",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_SHADOWFORTRESS, ArmorType.HELMET, "shadow_fortress_armor", Rarity.EPIC, 5, 5, false, true));
        SHADOWFORTRESS_CHESTPLATE = reg(items, "shadowfortress_chestplate",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_SHADOWFORTRESS, ArmorType.CHESTPLATE, "shadow_fortress_armor", Rarity.EPIC, 5, 5, false, true));
        SHADOWFORTRESS_LEGGINGS = reg(items, "shadowfortress_leggings",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_SHADOWFORTRESS, ArmorType.LEGGINGS, "shadow_fortress_armor", Rarity.EPIC, 5, 5, false, true));
        VOIDFORTRESS_HELMET = reg(items, "voidfortress_helmet",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_VOIDFORTRESS, ArmorType.HELMET, "void_fortress_armor", Rarity.RARE, 5, 3, true, false));
        VOIDFORTRESS_CHESTPLATE = reg(items, "voidfortress_chestplate",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_VOIDFORTRESS, ArmorType.CHESTPLATE, "void_fortress_armor", Rarity.RARE, 5, 3, true, false));
        VOIDFORTRESS_LEGGINGS = reg(items, "voidfortress_leggings",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_VOIDFORTRESS, ArmorType.LEGGINGS, "void_fortress_armor", Rarity.RARE, 5, 3, true, false));

        WARP_FERTILIZER = reg(items, "warp_fertilizer", WarpFertilizerItem::new);
        CRIMSON_BLOOD = reg(items, "crimson_blood", () -> simple(Rarity.UNCOMMON));
        MAGIC_FUNGUAR = reg(items, "magic_funguar", MagicFunguarItem::new);
        VOID_BLOOD = reg(items, "void_blood", () -> simple(Rarity.EPIC));

        FOCUS_LUMOS = reg(items, "focus_lumos",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.LumosFocus::new);
        FOCUS_MAGE_MACE = reg(items, "focus_mage_mace",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.MageMaceFocus::new);
        FOCUS_TAINT_SWARM = reg(items, "focus_taint_swarm",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.TaintSwarmFocus::new);
        FOCUS_VIS_SHARD = reg(items, "focus_vis_shard",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.VisShardFocus::new);
        LUMOS_RING = reg(items, "lumos_ring", LumosRingItem::new);
    }


    private static Item.Properties epic() {
        return RegistrationId.item(new Item.Properties()).rarity(Rarity.EPIC).stacksTo(1);
    }

    private static Item simple(Rarity rarity) {
        return new Item(RegistrationId.item(new Item.Properties()).rarity(rarity));
    }

    public static class WarpFertilizerItem extends Item {
        public WarpFertilizerItem() {
            super(RegistrationId.item(new Item.Properties()).rarity(Rarity.UNCOMMON));
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            BlockPos pos = context.getClickedPos();
            if (context.getLevel().getBlockState(pos).is(ModBlocks.SILVERWOOD_SAPLING.get())) {
                context.getLevel().setBlock(pos, ModBlocks.WARPWOOD_SAPLING.get().defaultBlockState(), 3);
                if (context.getPlayer() != null) {
                    context.getItemInHand().shrink(1);
                }
                return context.getLevel().isClientSide()
                        ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
    }

    public static class MagicFunguarItem extends Item {
        public MagicFunguarItem() {
            super(RegistrationId.item(new Item.Properties()).rarity(Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder()
                                    .nutrition(2)
                                    .saturationModifier(0.3F)
                                    .build(),
                            Consumable.builder()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(
                                            new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F))
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(
                                            new MobEffectInstance(MobEffects.LUCK, 100, 0), 0.5F))
                                    .build()));
        }
    }
}
