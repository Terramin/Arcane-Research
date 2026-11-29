package arcaneresearch.common.items.tools;

import arcaneresearch.Arcaneresearch;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** Ported from EnchantingFeature/GearFeature: Spellbinding Cloth and Blood Sword. */
public final class GearExtras {
    public static final ResourceLocation BLOOD_SWORD = id("blood_sword");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private static final UUID SPEED_UUID = UUID.fromString("54ac2ac0-2ded-4d33-b8bd-70e94d1ff65d");

    public static final Tier BLOOD_TOOL = new Tier() {
        @Override
        public int getUses() {
            return 950;
        }

        @Override
        public float getSpeed() {
            return 0.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0.0F;
        }

        @Override
        public int getLevel() {
            return 1;
        }

        @Override
        public int getEnchantmentValue() {
            return 22;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }
    };

    private GearExtras() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void register(net.minecraftforge.registries.DeferredRegister<Item> items) {
        items.register(BLOOD_SWORD.getPath(), () -> new BloodSwordItem(BLOOD_TOOL,
                new Item.Properties().durability(950).rarity(Rarity.UNCOMMON)));
    }

    public static final class BloodSwordItem extends SwordItem {
        private static final Multimap<Attribute, AttributeModifier> ATTRIBUTES =
                ImmutableMultimap.<Attribute, AttributeModifier>builder()
                        .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID,
                                "Blood sword damage", 10.0D, AttributeModifier.Operation.ADDITION))
                        .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID,
                                "Blood sword speed", -2.4D, AttributeModifier.Operation.ADDITION))
                        .put(Attributes.MOVEMENT_SPEED, new AttributeModifier(SPEED_UUID,
                                "Blood sword movement", 0.25D, AttributeModifier.Operation.MULTIPLY_BASE))
                        .build();

        public BloodSwordItem(Tier tier, Properties properties) {
            super(tier, 10, -2.4F, properties);
        }

        public static boolean isActivated(ItemStack stack) {
            return stack.hasTag() && stack.getTag().getBoolean("arcaneresearch:active");
        }

        private static void setActivated(ItemStack stack, boolean activated) {
            if (activated) {
                stack.getOrCreateTag().putBoolean("arcaneresearch:active", true);
            } else if (stack.hasTag()) {
                stack.getTag().remove("arcaneresearch:active");
            }
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.BLOCK;
        }

        @Override
        public int getUseDuration(ItemStack stack) {
            return 72000;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.isShiftKeyDown() && !level.isClientSide) {
                boolean was = isActivated(stack);
                setActivated(stack, !was);
                player.sendSystemMessage(Component.translatable(was
                        ? "arcaneresearch.misc.bloodSword.deactivateEssentiaHarvest"
                        : "arcaneresearch.misc.bloodSword.activateEssentiaHarvest"));
            }
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        @Override
        public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
            return slot == EquipmentSlot.MAINHAND ? ATTRIBUTES : super.getDefaultAttributeModifiers(slot);
        }
    }
}
