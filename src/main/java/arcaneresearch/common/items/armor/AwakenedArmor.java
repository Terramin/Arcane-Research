package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.items.IGoggles;
import arcaneresearch.api.items.IRevealer;
import arcaneresearch.api.items.IVisDiscountGear;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.Consumer;





public final class AwakenedArmor {
    public static final Identifier COWL = id("cowl_of_the_abyssal_depths");
    public static final Identifier ROBES = id("robes_of_the_stratosphere");
    public static final Identifier LEGGINGS = id("leggings_of_the_burning_mantle");
    public static final Identifier BOOTS = id("boots_of_the_horizontal_shield");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    public static final ArmorMaterial AWAKENED_ARMOR = ArcaneArmorItem.material(
            1, 3, 8, 6, 3, 20, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F,
            ArcaneArmorMaterials.AWAKENED_ASSET);

    private AwakenedArmor() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static Item.Properties properties() {
        return RegistrationId.item(new Item.Properties()).stacksTo(1).rarity(Rarity.EPIC)
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        int vis = 4;
        int bootsVis = 3;
        RegistrationId.register(items, COWL.getPath(), () -> new AwakenedCowlItem(vis));
        RegistrationId.register(items, ROBES.getPath(), () -> new AwakenedArmorItem(ArmorType.CHESTPLATE, vis));
        RegistrationId.register(items, LEGGINGS.getPath(), () -> new AwakenedArmorItem(ArmorType.LEGGINGS, vis));
        RegistrationId.register(items, BOOTS.getPath(), () -> new AwakenedArmorItem(ArmorType.BOOTS, bootsVis));
    }

    public static Item cowl() {
        return BuiltInRegistries.ITEM.getValue(COWL);
    }

    public static Item robes() {
        return BuiltInRegistries.ITEM.getValue(ROBES);
    }

    public static Item leggings() {
        return BuiltInRegistries.ITEM.getValue(LEGGINGS);
    }

    public static Item boots() {
        return BuiltInRegistries.ITEM.getValue(BOOTS);
    }

    public static class AwakenedArmorItem extends ArcaneArmorItem implements IVisDiscountGear {
        public static final String PIECE_DISABLED_TAG = "PieceDisabled";
        private static final String ARMOR_TEXTURE =
                Arcaneresearch.MODID + ":textures/entity/armor/ichorgem1.png";
        private static final String ARMOR_TEXTURE_OVERLAY =
                Arcaneresearch.MODID + ":textures/entity/armor/ichorgem2.png";

        private final int visDiscount;

        public AwakenedArmorItem(ArmorType type, int visDiscount) {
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
            return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                    .copyTag().getBooleanOr(PIECE_DISABLED_TAG, false);
        }

        public static void setPieceDisabled(ItemStack stack, boolean disabled) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack,
                    tag -> tag.putBoolean(PIECE_DISABLED_TAG, disabled));
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (!player.isShiftKeyDown()) {
                return super.use(level, player, hand);
            }
            ItemStack stack = player.getItemInHand(hand);
            boolean disabled = !isPieceDisabled(stack);
            setPieceDisabled(stack, disabled);
            if (player instanceof ServerPlayer serverPlayer) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, 0.1F);
                serverPlayer.sendOverlayMessage(
                        Component.translatable("arcaneresearch.misc.awakenedArmor" + (disabled ? 1 : 0)));
            }
            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                    Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            if (isPieceDisabled(stack)) {
                tooltip.accept(Component.translatable("arcaneresearch.misc.awakenedArmor1")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static final class AwakenedCowlItem extends AwakenedArmorItem implements IRevealer, IGoggles {
        public AwakenedCowlItem(int visDiscount) {
            super(ArmorType.HELMET, visDiscount);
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
