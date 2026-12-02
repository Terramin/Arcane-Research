package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.items.IGoggles;
import arcaneresearch.api.items.IRevealer;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.IVisDiscountGear;
import arcaneresearch.api.items.IWarpingGear;
import arcaneresearch.client.models.armor.FortressArmorModel;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class TaintedFortressArmor extends ArmorItem implements IVisDiscountGear, IWarpingGear,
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

    @OnlyIn(Dist.CLIENT)
    private static FortressArmorModel model;

    public TaintedFortressArmor(ArmorMaterial material, ArmorItem.Type type, String texture,
                                Rarity rarity, int visDiscount, int warp, boolean selfRepair, boolean shadow) {
        super(material, type, new Properties().stacksTo(1).rarity(rarity));
        this.armorTexture = texture;
        this.visDiscount = visDiscount;
        this.warp = warp;
        this.selfRepair = selfRepair;
        this.shadow = shadow;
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
        return stack != null && stack.hasTag() && stack.getTag().getBoolean(TAG_GOGGLES);
    }

    public static void attachGoggles(ItemStack stack) {
        if (stack != null) {
            stack.getOrCreateTag().putBoolean(TAG_GOGGLES, true);
        }
    }

    public static void removeGoggles(ItemStack stack) {
        if (stack != null && stack.hasTag()) {
            stack.getTag().remove(TAG_GOGGLES);
        }
    }

    public static boolean hasMask(ItemStack stack) {
        return stack != null && stack.hasTag() && stack.getTag().contains(TAG_MASK);
    }

    public static int getMaskType(ItemStack stack) {
        if (stack == null || !stack.hasTag()) {
            return -1;
        }
        int mask = stack.getTag().getInt(TAG_MASK);
        return mask >= 0 && mask < MAX_MASK_TYPE ? mask : -1;
    }

    public static void setMask(ItemStack stack, int maskType) {
        if (stack != null) {
            stack.getOrCreateTag().putInt(TAG_MASK, maskType);
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return getMaterial().getRepairIngredient().test(repair)
                || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.visdiscount").copy()
                .append(": " + getVisDiscount(stack, null) + "%"));
        if (warp > 0) {
            tooltip.add(Component.translatable("armor.tainted.warp", warp)
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (hasGoggles(stack)) {
            tooltip.add(Component.translatable("item.arcaneresearch.goggles")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        int mask = getMaskType(stack);
        if (mask >= 0) {
            tooltip.add(Component.translatable("item.fortress_helm.mask." + mask)
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!selfRepair || level.isClientSide || !(entity instanceof LivingEntity living)
                || !stack.isDamaged() || living.tickCount % 20 != 0) {
            return;
        }
        for (ItemStack equipped : living.getArmorSlots()) {
            if (equipped == stack) {
                stack.setDamageValue(stack.getDamageValue() - 1);
                return;
            }
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            @Nonnull
            @OnlyIn(Dist.CLIENT)
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                          EquipmentSlot slot, HumanoidModel<?> original) {
                Minecraft mc = Minecraft.getInstance();
                if (model == null) {
                    model = new FortressArmorModel(
                            mc.getEntityModels().bakeLayer(FortressArmorModel.LAYER_LOCATION));
                }
                if (original != null) {
                    model.crouching = original.crouching;
                    model.riding = original.riding;
                    model.young = original.young;
                    model.rightArmPose = original.rightArmPose;
                    model.leftArmPose = original.leftArmPose;
                    model.attackTime = original.attackTime;
                }
                model.setAllVisible(false);
                switch (slot) {
                    case HEAD -> {
                        model.head.visible = true;
                        model.hat.visible = true;
                    }
                    case CHEST -> {
                        model.body.visible = true;
                        model.rightArm.visible = true;
                        model.leftArm.visible = true;
                    }
                    case LEGS -> {
                        model.body.visible = true;
                        model.rightLeg.visible = true;
                        model.leftLeg.visible = true;
                    }
                    default -> {
                    }
                }
                int setCount = 0;
                boolean goggles = false;
                int mask = -1;
                if (entity != null) {
                    for (ItemStack piece : entity.getArmorSlots()) {
                        if (!piece.isEmpty() && piece.getItem() instanceof TaintedFortressArmor) {
                            setCount++;
                        }
                    }
                    ItemStack helm = entity.getItemBySlot(EquipmentSlot.HEAD);
                    if (!helm.isEmpty() && helm.getItem() instanceof TaintedFortressArmor) {
                        goggles = hasGoggles(helm);
                        mask = getMaskType(helm);
                    }
                }
                model.applyVariant(setCount, goggles, mask);
                return model;
            }
        });
    }

    @Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class SetBonusHandler {
        @SubscribeEvent
        public static void onHurt(LivingHurtEvent event) {
            LivingEntity living = event.getEntity();
            if (living == null || living.level().isClientSide) {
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
            for (ItemStack piece : living.getArmorSlots()) {
                if (piece.isEmpty() || !(piece.getItem() instanceof TaintedFortressArmor armor)) {
                    continue;
                }
                count++;
                shadow = armor.shadow;
                if (hasMask(piece)) {
                    masked++;
                }
                fortArmor += armor.getDefense();
                fortToughness += armor.getToughness();
                int defense = armor.getMaterial().getDefenseForType(armor.getType());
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
            float amount = event.getAmount();
            float armorValue = (float) living.getArmorValue();
            float toughness = (float) living.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            float vanillaFactor = CombatRules.getDamageAfterAbsorb(1.0F, armorValue, toughness);
            if (vanillaFactor <= 1.0E-6F) {
                return;
            }
            double otherFactor = CombatRules.getDamageAfterAbsorb(1.0F,
                    Math.max(0.0F, armorValue - fortArmor),
                    Math.max(0.0F, toughness - fortToughness));
            double set = shadow ? 0.75D + 0.15D * count : 0.875D + 0.125D * count;
            set += 0.05D * masked;
            double specialFactor = otherFactor * remaining * set;
            event.setAmount((float) (amount * specialFactor / vanillaFactor));
        }

        private SetBonusHandler() {
        }
    }
}
