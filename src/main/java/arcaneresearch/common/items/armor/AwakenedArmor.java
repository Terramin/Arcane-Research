package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchMaterials;
import arcaneresearch.api.items.IGoggles;
import arcaneresearch.api.items.IRevealer;
import arcaneresearch.api.items.IVisDiscountGear;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Ported from ThaumicTinkerBase AwakenedArmorFeature / AwakenedArmorItem /
 * AwakenedCowlItem: the four upgraded Ichorcloth armor pieces.
 */
public final class AwakenedArmor {
    public static final ResourceLocation COWL = id("cowl_of_the_abyssal_depths");
    public static final ResourceLocation ROBES = id("robes_of_the_stratosphere");
    public static final ResourceLocation LEGGINGS = id("leggings_of_the_burning_mantle");
    public static final ResourceLocation BOOTS = id("boots_of_the_horizontal_shield");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    public static final ArmorMaterial AWAKENED_ARMOR = new ArmorMaterial() {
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
            return Arcaneresearch.MODID + ":ichorcloth_gem";
        }
    };

    private AwakenedArmor() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static Item.Properties properties() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC);
    }

    public static void register(net.minecraftforge.registries.DeferredRegister<Item> items) {
        int vis = 4;
        int bootsVis = 3;
        items.register(COWL.getPath(), () -> new AwakenedCowlItem(vis));
        items.register(ROBES.getPath(), () -> new AwakenedArmorItem(ArmorItem.Type.CHESTPLATE, vis));
        items.register(LEGGINGS.getPath(), () -> new AwakenedArmorItem(ArmorItem.Type.LEGGINGS, vis));
        items.register(BOOTS.getPath(), () -> new AwakenedArmorItem(ArmorItem.Type.BOOTS, bootsVis));
    }

    public static Item cowl() {
        return ForgeRegistries.ITEMS.getValue(COWL);
    }

    public static Item robes() {
        return ForgeRegistries.ITEMS.getValue(ROBES);
    }

    public static Item leggings() {
        return ForgeRegistries.ITEMS.getValue(LEGGINGS);
    }

    public static Item boots() {
        return ForgeRegistries.ITEMS.getValue(BOOTS);
    }

    public static class AwakenedArmorItem extends ArmorItem implements IVisDiscountGear {
        public static final String PIECE_DISABLED_TAG = "PieceDisabled";
        private static final String ARMOR_TEXTURE =
                Arcaneresearch.MODID + ":textures/entity/armor/ichorgem1.png";
        private static final String ARMOR_TEXTURE_OVERLAY =
                Arcaneresearch.MODID + ":textures/entity/armor/ichorgem2.png";

        private final int visDiscount;

        public AwakenedArmorItem(Type type, int visDiscount) {
            super(AWAKENED_ARMOR, type, properties());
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

        public static boolean isPieceDisabled(ItemStack stack) {
            return stack.hasTag() && stack.getTag().getBoolean(PIECE_DISABLED_TAG);
        }

        public static void setPieceDisabled(ItemStack stack, boolean disabled) {
            stack.getOrCreateTag().putBoolean(PIECE_DISABLED_TAG, disabled);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!player.isShiftKeyDown()) {
                return super.use(level, player, hand);
            }
            ItemStack stack = player.getItemInHand(hand);
            boolean disabled = !isPieceDisabled(stack);
            setPieceDisabled(stack, disabled);
            if (player instanceof ServerPlayer serverPlayer) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, 0.1F);
                serverPlayer.displayClientMessage(
                        Component.translatable("arcaneresearch.misc.awakenedArmor" + (disabled ? 1 : 0)), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                   TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            tooltip.add(Component.translatable("tc.visdiscount").append(": " + visDiscount + "%")
                    .withStyle(ChatFormatting.DARK_PURPLE));
            if (isPieceDisabled(stack)) {
                tooltip.add(Component.translatable("arcaneresearch.misc.awakenedArmor1")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static final class AwakenedCowlItem extends AwakenedArmorItem implements IRevealer, IGoggles {
        public AwakenedCowlItem(int visDiscount) {
            super(ArmorItem.Type.HELMET, visDiscount);
        }

        @Override
        public boolean showNodes(ItemStack stack, LivingEntity entity) {
            return true;
        }

        @Override
        public boolean showIngamePopups(ItemStack stack, LivingEntity entity) {
            return true;
        }
    }
}
