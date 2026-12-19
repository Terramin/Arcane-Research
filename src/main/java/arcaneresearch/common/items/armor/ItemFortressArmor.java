package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.items.IGoggles;
import arcaneresearch.api.items.IRevealer;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;

@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class ItemFortressArmor extends ArcaneArmorItem implements IGoggles, IRevealer, IRunicArmor {

    private static final String ARMOR_TEXTURE = "arcaneresearch:textures/entity/armor/fortress_armor.png";
    private static final String TAG_GOGGLES = "goggles";
    private static final String TAG_MASK = "mask";
    private static final int MAX_MASK_TYPE = 3;

    public ItemFortressArmor(ArmorType type) {
        super(ArcaneArmorMaterials.FORTRESS, type,
                RegistrationId.item(new net.minecraft.world.item.Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.RARE), ModItems.THAUMIUM_INGOT.get());
    }

    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    public static ItemFortressArmor createHelmet() {
        return new ItemFortressArmor(ArmorType.HELMET);
    }

    public static ItemFortressArmor createChestplate() {
        return new ItemFortressArmor(ArmorType.CHESTPLATE);
    }

    public static ItemFortressArmor createLeggings() {
        return new ItemFortressArmor(ArmorType.LEGGINGS);
    }

    public static boolean hasGoggles(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(TAG_GOGGLES);
    }

    public static void attachGoggles(ItemStack stack) {
        if (stack != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_GOGGLES, true));
        }
    }

    public static void removeGoggles(ItemStack stack) {
        if (stack == null) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_GOGGLES));
    }

    public static boolean hasMask(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(TAG_MASK);
    }

    public static int getMaskType(ItemStack stack) {
        if (stack == null) {
            return 0;
        }
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getIntOr(TAG_MASK, 0);
    }

    public static void setMask(ItemStack stack, int maskType) {
        if (stack != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_MASK, maskType));
        }
    }

    public static int countFortressPieces(Player player) {
        if (player == null) {
            return 0;
        }
        int count = 0;
        for (ItemStack armor : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(player)) {
            if (!armor.isEmpty() && armor.getItem() instanceof ItemFortressArmor) {
                count++;
            }
        }
        return count;
    }

    public static int getSetBonus(Player player) {
        if (player == null) {
            return 0;
        }
        int q = 0;
        int ar = 0;
        for (ItemStack piece : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(player)) {
            if (!piece.isEmpty() && piece.getItem() instanceof ItemFortressArmor) {
                if (hasMask(piece)) {
                    ar++;
                }
                q++;
                if (q <= 1) {
                    ar++;
                }
            }
        }
        return ar;
    }

    public static int getSetToughness(Player player) {
        if (player == null) {
            return 0;
        }
        for (ItemStack piece : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(player)) {
            if (!piece.isEmpty() && piece.getItem() instanceof ItemFortressArmor) {
                return 1;
            }
        }
        return 0;
    }

    private static double getPieceRatio(DamageSource source, int defense) {
        if (source == null) {
            return defense / 25.0D;
        }
        if (source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            return defense / 35.0D;
        }
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION)) {
            return defense / 20.0D;
        }
        if (source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            return 0.0D;
        }
        return defense / 25.0D;
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        LivingEntity living = event.getEntity();
        if (living == null || living.level().isClientSide()) {
            return;
        }

        int count = 0;
        for (ItemStack armor : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(living)) {
            if (!armor.isEmpty() && armor.getItem() instanceof ItemFortressArmor) {
                count++;
            }
        }
        if (count == 0) {
            return;
        }

        DamageSource source = event.getSource();
        if (source == null || source.is(DamageTypeTags.IS_FALL)) {
            return;
        }

        float amount = event.getNewDamage();
        float armorValue = (float) living.getArmorValue();
        float toughnessValue = (float) living.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float vanillaFactor = CombatRules.getDamageAfterAbsorb(living, 1.0F, source, armorValue, toughnessValue);
        if (vanillaFactor <= 1.0E-6F) {
            return;
        }

        float fortArmor = 0.0F;
        float fortToughness = 0.0F;
        double remaining = 1.0D;

        for (ItemStack piece : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(living)) {
            if (piece.isEmpty() || !(piece.getItem() instanceof ItemFortressArmor armor)) {
                continue;
            }
            fortArmor += armor.getDefense();
            fortToughness += armor.getMaterial().toughness();
            int defenseForType = armor.getDefense();
            remaining *= (1.0D - getPieceRatio(source, defenseForType));
        }

        double otherFactor = CombatRules.getDamageAfterAbsorb(
                living,
                1.0F,
                source,
                Math.max(0.0F, armorValue - fortArmor),
                Math.max(0.0F, toughnessValue - fortToughness)
        );

        double bonusAbsorb = 0.0D;
        if (living instanceof Player player) {
            bonusAbsorb = Math.min(0.20D, (getSetBonus(player) + getSetToughness(player)) * 0.04D);
        }

        double specialFactor = otherFactor * remaining * (1.0D - bonusAbsorb);
        event.setNewDamage((float) (amount * specialFactor / vanillaFactor));
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, @NotNull ItemStack repair) {
        net.minecraft.world.item.Item thaumium = ModItems.THAUMIUM_INGOT.get();
        if (repair.is(thaumium)) {
            return true;
        }
        return super.isValidRepairItem(toRepair, repair);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return ARMOR_TEXTURE;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        if (hasGoggles(stack)) {
            tooltip.accept(Component.translatable("item.arcaneresearch.goggles")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (hasMask(stack)) {
            int maskType = getMaskType(stack);
            tooltip.accept(Component.translatable("item.fortress_helm.mask." + maskType)
                    .withStyle(ChatFormatting.GOLD));
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }

    @Override
    public boolean showNodes(ItemStack itemstack, LivingEntity player) {
        return hasGoggles(itemstack);
    }

    @Override
    public boolean showIngamePopups(ItemStack itemstack, LivingEntity player) {
        return hasGoggles(itemstack);
    }
}
