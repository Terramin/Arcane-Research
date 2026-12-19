package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.items.IGoggles;
import arcaneresearch.api.items.IRevealer;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.IVisDiscountGear;
import arcaneresearch.api.items.IWarpingGear;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class TaintedFortressArmor extends ArcaneArmorItem implements IVisDiscountGear, IWarpingGear,
        IRunicArmor, IGoggles, IRevealer {
    private static final String ARMOR_TEXTURE_PREFIX = "arcaneresearch:textures/entity/armor/";
    private static final String TAG_GOGGLES = "goggles";
    private static final String TAG_MASK = "mask";
    private static final int MAX_MASK_TYPE = 3;

    private final String armorTexture;
    private final int visDiscount;
    private final int warp;
    private final boolean selfRepair;
    private final boolean shadow;

    public TaintedFortressArmor(ArmorMaterial material, ArmorType type, String texture,
                                Rarity rarity, int visDiscount, int warp, boolean selfRepair, boolean shadow) {
        super(equipmentMaterial(material), type, RegistrationId.item(new net.minecraft.world.item.Item.Properties()).stacksTo(1).rarity(rarity),
                legacyDurability(material, type), repairItemsFor(material));
        this.armorTexture = texture;
        this.visDiscount = visDiscount;
        this.warp = warp;
        this.selfRepair = selfRepair;
        this.shadow = shadow;
    }







    private static ArmorMaterial equipmentMaterial(ArmorMaterial material) {
        if (material == arcaneresearch.common.items.tainted.TaintedMaterials.ARMOR_SHADOWFORTRESS) {
            return ArcaneArmorItem.withAsset(material, ArcaneArmorMaterials.SHADOW_FORTRESS_ASSET);
        }
        if (material == arcaneresearch.common.items.tainted.TaintedMaterials.ARMOR_VOIDFORTRESS) {
            return ArcaneArmorItem.withAsset(material, ArcaneArmorMaterials.VOID_FORTRESS_ASSET);
        }
        return material;
    }

    private static int legacyDurability(ArmorMaterial material, ArmorType type) {
        if (material == arcaneresearch.common.items.tainted.TaintedMaterials.ARMOR_SHADOWFORTRESS
                || material == arcaneresearch.common.items.tainted.TaintedMaterials.ARMOR_VOIDFORTRESS) {
            return arcaneresearch.common.items.tainted.TaintedMaterials.durability(type, material.durability());
        }
        return 0;
    }





    private static net.minecraft.world.item.Item[] repairItemsFor(ArmorMaterial material) {
        if (material == arcaneresearch.common.items.tainted.TaintedMaterials.ARMOR_SHADOWFORTRESS) {
            return new net.minecraft.world.item.Item[]{
                    arcaneresearch.common.items.tainted.TaintedItems.SHADOWMETAL_INGOT.get()};
        }
        if (material == arcaneresearch.common.items.tainted.TaintedMaterials.ARMOR_VOIDFORTRESS) {
            return new net.minecraft.world.item.Item[]{arcaneresearch.init.ModItems.VOID_METAL_INGOT.get()};
        }
        return null;
    }

    @Override
    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return ARMOR_TEXTURE_PREFIX + armorTexture + ".png";
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player) {
        return visDiscount;
    }

    @Override
    public int getWarp(ItemStack stack, Player player) {
        return warp;
    }

    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    @Override
    public boolean showNodes(ItemStack stack, LivingEntity entity) {
        return hasGoggles(stack);
    }

    @Override
    public boolean showIngamePopups(ItemStack stack, LivingEntity entity) {
        return hasGoggles(stack);
    }

    public static boolean hasGoggles(ItemStack stack) {
        return stack != null && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getBooleanOr(TAG_GOGGLES, false);
    }

    public static void attachGoggles(ItemStack stack) {
        if (stack != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_GOGGLES, true));
        }
    }

    public static void removeGoggles(ItemStack stack) {
        if (stack != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_GOGGLES));
        }
    }

    public static boolean hasMask(ItemStack stack) {
        return stack != null && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().contains(TAG_MASK);
    }

    public static int getMaskType(ItemStack stack) {
        if (stack == null) {
            return -1;
        }
        int mask = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr(TAG_MASK, 0);
        return mask >= 0 && mask < MAX_MASK_TYPE ? mask : -1;
    }

    public static void setMask(ItemStack stack, int maskType) {
        if (stack != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_MASK, maskType));
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        // 1.20.1 repaired these only with the set's own ingot (shadowmetal / void metal);
        // the material's generic iron tag must not leak in as an extra repair option.
        return super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        if (warp > 0) {
            tooltip.accept(Component.translatable("armor.tainted.warp", warp)
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (hasGoggles(stack)) {
            tooltip.accept(Component.translatable("item.arcaneresearch.goggles")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        int mask = getMaskType(stack);
        if (mask >= 0) {
            tooltip.accept(Component.translatable("item.fortress_helm.mask." + mask)
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!selfRepair || !(entity instanceof LivingEntity living)
                || !stack.isDamaged() || living.tickCount % 20 != 0) {
            return;
        }
        for (ItemStack equipped : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(living)) {
            if (equipped == stack) {
                stack.setDamageValue(stack.getDamageValue() - 1);
                return;
            }
        }
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static final class SetBonusHandler {
        @SubscribeEvent
        public static void onHurt(LivingDamageEvent.Pre event) {
            LivingEntity living = event.getEntity();
            if (living == null || living.level().isClientSide()) {
                return;
            }
            int count = 0;
            boolean shadow = false;
            int masked = 0;
            float fortArmor = 0.0F;
            float fortToughness = 0.0F;
            double remaining = 1.0D;
            DamageSource source = event.getSource();
            if (source == null || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                    || source.is(DamageTypeTags.BYPASSES_ARMOR)) {
                return;
            }
            for (ItemStack piece : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(living)) {
                if (piece.isEmpty() || !(piece.getItem() instanceof TaintedFortressArmor armor)) {
                    continue;
                }
                count++;
                shadow = armor.shadow;
                if (hasMask(piece)) {
                    masked++;
                }
                fortArmor += armor.getDefense();
                fortToughness += armor.getMaterial().toughness();
                int defense = armor.getDefense();
                double ratio = defense / 25.0D;
                if (source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
                    ratio = defense / 35.0D;
                }
                if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION)) {
                    ratio = defense / 20.0D;
                }
                remaining *= (1.0D - ratio);
            }
            if (count == 0) {
                return;
            }
            float amount = event.getNewDamage();
            float armorValue = (float) living.getArmorValue();
            float toughness = (float) living.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            float vanillaFactor = CombatRules.getDamageAfterAbsorb(living, 1.0F, source, armorValue, toughness);
            if (vanillaFactor <= 1.0E-6F) {
                return;
            }
            double otherFactor = CombatRules.getDamageAfterAbsorb(living, 1.0F, source,
                    Math.max(0.0F, armorValue - fortArmor),
                    Math.max(0.0F, toughness - fortToughness));
            double set = shadow ? 0.75D + 0.15D * count : 0.875D + 0.125D * count;
            set += 0.05D * masked;
            double specialFactor = otherFactor * remaining * set;
            event.setNewDamage((float) (amount * specialFactor / vanillaFactor));
        }

        private SetBonusHandler() {
        }
    }
}
