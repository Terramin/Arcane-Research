package arcaneresearch.common.items.tainted;

import arcaneresearch.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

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

    public static RegistryObject<Item> SHADOWMETAL_WAND_CAP;
    public static RegistryObject<Item> CLOTH_WAND_CAP;
    public static RegistryObject<Item> CRIMSON_CLOTH_WAND_CAP;
    public static RegistryObject<Item> SHADOW_CLOTH_WAND_CAP;
    public static RegistryObject<Item> WARP_FERTILIZER;
    public static RegistryObject<Item> CRIMSON_BLOOD;
    public static RegistryObject<Item> MAGIC_FUNGUAR;
    public static RegistryObject<Item> VOID_BLOOD;

    public static RegistryObject<Item> FOCUS_LUMOS;
    public static RegistryObject<Item> FOCUS_MAGE_MACE;
    public static RegistryObject<Item> FOCUS_TAINT_SWARM;
    public static RegistryObject<Item> FOCUS_VIS_SHARD;
    public static RegistryObject<Item> LUMOS_RING;

    public static void register(DeferredRegister<Item> items) {
        SHADOWMETAL_INGOT = items.register("shadowmetal_ingot", () -> simple(Rarity.UNCOMMON));
        SHADOW_CLOTH = items.register("shadow_cloth", () -> simple(Rarity.UNCOMMON));
        CRIMSON_STAINED_CLOTH = items.register("crimson_stained_cloth", () -> simple(Rarity.UNCOMMON));
        WARPED_UNBALANCED_SHARD = items.register("warped_unbalanced_shard", () -> new Item(new Item.Properties()));
        TAINTED_UNBALANCED_SHARD = items.register("tainted_unbalanced_shard", () -> new Item(new Item.Properties()));
        SHARD_OF_CREATION = items.register("shard_of_creation", () -> simple(Rarity.EPIC));
        THAUMIC_ALLOY_PLATING = items.register("thaumic_alloy_plating", () -> simple(Rarity.UNCOMMON));
        CRIMSON_PLATING = items.register("crimson_plating", () -> simple(Rarity.UNCOMMON));
        SHADOWMETAL_NUGGET = items.register("shadowmetal_nugget", () -> simple(Rarity.UNCOMMON));
        PRIMORDIAL_NODULE = items.register("primordial_nodule", () -> simple(Rarity.EPIC));
        PRIMORDIAL_MOTE = items.register("primordial_mote", () -> simple(Rarity.EPIC));
        FRAGMENT_OF_CREATION = items.register("fragment_of_creation", () -> simple(Rarity.EPIC));

        SHADOWMETAL_PICK = items.register("shadowmetal_pickaxe",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalPickaxeItem::new);
        SHADOWMETAL_SHOVEL = items.register("shadowmetal_shovel",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalShovelItem::new);
        SHADOWMETAL_AXE = items.register("shadowmetal_axe",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalAxeItem::new);
        SHADOWMETAL_HOE = items.register("shadowmetal_hoe",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalHoeItem::new);
        SHADOWMETAL_SWORD = items.register("shadowmetal_sword",
                arcaneresearch.common.items.tools.shadowmetal.ShadowmetalSwordItem::new);
        HOLLOW_DAGGER = items.register("hollow_dagger", HollowDaggerItem::new);

        SHADOWFORTRESS_HELMET = items.register("shadowfortress_helmet",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_SHADOWFORTRESS, ArmorItem.Type.HELMET, "shadow_fortress_armor", Rarity.EPIC, 5, 5, false, true));
        SHADOWFORTRESS_CHESTPLATE = items.register("shadowfortress_chestplate",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_SHADOWFORTRESS, ArmorItem.Type.CHESTPLATE, "shadow_fortress_armor", Rarity.EPIC, 5, 5, false, true));
        SHADOWFORTRESS_LEGGINGS = items.register("shadowfortress_leggings",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_SHADOWFORTRESS, ArmorItem.Type.LEGGINGS, "shadow_fortress_armor", Rarity.EPIC, 5, 5, false, true));
        VOIDFORTRESS_HELMET = items.register("voidfortress_helmet",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_VOIDFORTRESS, ArmorItem.Type.HELMET, "void_fortress_armor", Rarity.RARE, 5, 3, true, false));
        VOIDFORTRESS_CHESTPLATE = items.register("voidfortress_chestplate",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_VOIDFORTRESS, ArmorItem.Type.CHESTPLATE, "void_fortress_armor", Rarity.RARE, 5, 3, true, false));
        VOIDFORTRESS_LEGGINGS = items.register("voidfortress_leggings",
                () -> new arcaneresearch.common.items.armor.TaintedFortressArmor(TaintedMaterials.ARMOR_VOIDFORTRESS, ArmorItem.Type.LEGGINGS, "void_fortress_armor", Rarity.RARE, 5, 3, true, false));

        SHADOWMETAL_WAND_CAP = items.register("shadowmetal_wand_cap", () -> simple(Rarity.RARE));
        CLOTH_WAND_CAP = items.register("cloth_wand_cap", () -> simple(Rarity.RARE));
        CRIMSON_CLOTH_WAND_CAP = items.register("crimson_cloth_wand_cap", () -> simple(Rarity.RARE));
        SHADOW_CLOTH_WAND_CAP = items.register("shadow_cloth_wand_cap", () -> simple(Rarity.RARE));
        WARP_FERTILIZER = items.register("warp_fertilizer", WarpFertilizerItem::new);
        CRIMSON_BLOOD = items.register("crimson_blood", () -> simple(Rarity.UNCOMMON));
        MAGIC_FUNGUAR = items.register("magic_funguar", MagicFunguarItem::new);
        VOID_BLOOD = items.register("void_blood", () -> simple(Rarity.EPIC));

        FOCUS_LUMOS = items.register("focus_lumos",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.LumosFocus::new);
        FOCUS_MAGE_MACE = items.register("focus_mage_mace",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.MageMaceFocus::new);
        FOCUS_TAINT_SWARM = items.register("focus_taint_swarm",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.TaintSwarmFocus::new);
        FOCUS_VIS_SHARD = items.register("focus_vis_shard",
                arcaneresearch.common.items.wands.foci.tainted.TaintedFoci.VisShardFocus::new);
        LUMOS_RING = items.register("lumos_ring", LumosRingItem::new);
    }


    private static Item.Properties epic() {
        return new Item.Properties().rarity(Rarity.EPIC).stacksTo(1);
    }

    private static Item simple(Rarity rarity) {
        return new Item(new Item.Properties().rarity(rarity));
    }

    public static class WarpFertilizerItem extends Item {
        public WarpFertilizerItem() {
            super(new Item.Properties().rarity(Rarity.UNCOMMON));
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            BlockPos pos = context.getClickedPos();
            if (context.getLevel().getBlockState(pos).is(ModBlocks.SILVERWOOD_SAPLING.get())) {
                context.getLevel().setBlock(pos, ModBlocks.WARPWOOD_SAPLING.get().defaultBlockState(), 3);
                if (context.getPlayer() != null) {
                    context.getItemInHand().shrink(1);
                }
                return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
            }
            return InteractionResult.PASS;
        }
    }

    public static class MagicFunguarItem extends Item {
        public MagicFunguarItem() {
            super(new Item.Properties().rarity(Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationMod(0.3F)
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.LUCK, 100, 0), 0.5F)
                            .build()));
        }
    }
}
