package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.api.items.IGoggles;
import arcaneresearch.api.items.IRevealer;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.IVisDiscountGear;
import arcaneresearch.api.items.IWarpingGear;
import arcaneresearch.init.ModItems;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemVoidRobeArmor extends ArcaneArmorItem
        implements IVisDiscountGear, IGoggles, IRevealer, IWarpingGear, IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    /** 0x6A3880, matching {@code equipment/void_robe.json} ({@code color_when_undyed}). */
    private static final int DEFAULT_COLOR = 6961280;

    public ItemVoidRobeArmor(ArmorType type) {
        super(ArcaneArmorMaterials.VOIDROBE, type,
                RegistrationId.item(new net.minecraft.world.item.Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.EPIC), ModItems.VOID_METAL_INGOT.get());
    }

    public static ItemVoidRobeArmor createHelmet() {
        return new ItemVoidRobeArmor(ArmorType.HELMET);
    }

    public static ItemVoidRobeArmor createChestplate() {
        return new ItemVoidRobeArmor(ArmorType.CHESTPLATE);
    }

    public static ItemVoidRobeArmor createLeggings() {
        return new ItemVoidRobeArmor(ArmorType.LEGGINGS);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.VOID_METAL_INGOT.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return type == null ? "arcaneresearch:textures/entity/armor/void_robe_armor_overlay.png"
                : "arcaneresearch:textures/entity/armor/void_robe_armor.png";
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull ServerLevel level, @NotNull Entity entity,
                              @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (stack.isDamaged() && entity.tickCount % 20 == 0
                && entity instanceof LivingEntity living) {
            stack.setDamageValue(stack.getDamageValue() - 1);
            for (ItemStack armorPiece : arcaneresearch.common.items.EquipmentHelper.getArmorSlots(living)) {
                if (armorPiece == stack && stack.isDamaged()) {
                    stack.setDamageValue(stack.getDamageValue() - 1);
                    break;
                }
            }
        }
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player) {
        return 5;
    }

    @Override
    public boolean showNodes(ItemStack itemstack, LivingEntity player) {
        return this.getType() == ArmorType.HELMET;
    }

    @Override
    public boolean showIngamePopups(ItemStack itemstack, LivingEntity player) {
        return this.getType() == ArmorType.HELMET;
    }

    @Override
    public int getWarp(ItemStack itemstack, Player player) {
        return 3;
    }

    public int getColor(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, DEFAULT_COLOR);
    }

    public boolean hasCustomColor(ItemStack stack) {
        return stack.has(DataComponents.DYED_COLOR);
    }

    public void clearColor(ItemStack stack) {
        stack.remove(DataComponents.DYED_COLOR);
    }

    public void setColor(ItemStack stack, int color) {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.WATER_CAULDRON)) {
            ItemStack stack = context.getItemInHand();
            if (hasCustomColor(stack)) {
                if (!level.isClientSide()) {
                    clearColor(stack);
                    LayeredCauldronBlock.lowerFillLevel(state, level, pos);
                }
                return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
        }
        return super.useOn(context);
    }
}
