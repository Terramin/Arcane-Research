package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

 
public final class GearExtras {
    public static final Identifier BLOOD_SWORD = id("blood_sword");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private static final Identifier SPEED_ID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "blood_sword_speed");

    public static final ToolMaterial BLOOD_TOOL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_STONE_TOOL, 950, 0.0F, 0.0F, 22, ItemTags.STONE_TOOL_MATERIALS);

    private GearExtras() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, BLOOD_SWORD.getPath(), () -> new BloodSwordItem(BLOOD_TOOL,
                RegistrationId.item(new Item.Properties()).durability(950).stacksTo(1).rarity(Rarity.UNCOMMON)));
    }

    public static final class BloodSwordItem extends Item {
        private static final ItemAttributeModifiers ATTRIBUTES =
                ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 8.0D,
                                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED,
                                new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4D,
                                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.MOVEMENT_SPEED,
                                new AttributeModifier(SPEED_ID, 0.15D,
                                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.MAINHAND)
                        .build();

        public BloodSwordItem(ToolMaterial tier, Properties properties) {


            super(properties.sword(tier, 8.0F, -2.4F)
                    .component(DataComponents.REPAIRABLE, (net.minecraft.world.item.enchantment.Repairable) null)
                    .attributes(ATTRIBUTES));
        }

        public static boolean isActivated(ItemStack stack) {
            return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                    .copyTag().getBooleanOr("arcaneresearch:active", false);
        }

        private static void setActivated(ItemStack stack, boolean activated) {
            if (activated) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack,
                        tag -> tag.putBoolean("arcaneresearch:active", true));
            } else {
                CustomData.update(DataComponents.CUSTOM_DATA, stack,
                        tag -> tag.remove("arcaneresearch:active"));
            }
        }

        @Override
        public ItemUseAnimation getUseAnimation(ItemStack stack) {
            return ItemUseAnimation.BLOCK;
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity user) {
            return 72000;
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.isShiftKeyDown() && !level.isClientSide()) {
                boolean was = isActivated(stack);
                setActivated(stack, !was);
                player.sendSystemMessage(Component.translatable(was
                        ? "arcaneresearch.misc.bloodSword.deactivateEssentiaHarvest"
                        : "arcaneresearch.misc.bloodSword.activateEssentiaHarvest"));
            }
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
    }
}
