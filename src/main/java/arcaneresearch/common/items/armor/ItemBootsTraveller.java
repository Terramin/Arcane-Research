package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IRechargable;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.RechargeHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class ItemBootsTraveller extends ArcaneArmorItem implements IRechargable, IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    private static final Identifier STEP_ID =
            Identifier.fromNamespaceAndPath("arcaneresearch", "traveller_step");
    private static final double STEP_BONUS = 0.4;

    /**
     * The armour material alone would give the boots 275 durability (11 * 25), but
     * 1.20.1 passed an explicit 350 to {@code Item.Properties#durability}, and
     * {@code ArmorItem#defaultDurability} never replaces an existing value - the
     * effective 1.20.1 durability was therefore 350. Keep that value explicit so it
     * does not silently depend on the order of the property calls.
     */
    private static final int DURABILITY = 350;

    public ItemBootsTraveller() {
        super(ArcaneArmorMaterials.TRAVELLER, ArmorType.BOOTS,
                RegistrationId.item(new Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.RARE), DURABILITY, net.minecraft.world.item.Items.LEATHER,
                arcaneresearch.init.ModItems.ENCHANTED_FABRIC.get());
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(net.minecraft.world.item.Items.LEATHER) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull ServerLevel level, @NotNull Entity entity,
                              @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof Player player)) {
            return;
        }
        boolean worn = player.getItemBySlot(EquipmentSlot.FEET) == stack;
        boolean hasCharge = RechargeHelper.getCharge(stack) > 0;
        if (worn && entity.tickCount % 20 == 0) {
            int e = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                    .copyTag().getIntOr("energy", 0);
            if (e > 0) {
                e--;
            } else if (RechargeHelper.consumeCharge(stack, player, 1)) {
                e = 60;
            }
            int energy = e;
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("energy", energy));
        }
        AttributeInstance step = player.getAttribute(Attributes.STEP_HEIGHT);
        boolean stepApplies = worn && hasCharge && !player.isShiftKeyDown();
        if (step != null) {
            boolean present = step.getModifier(STEP_ID) != null;
            if (stepApplies && !present) {
                step.addTransientModifier(new AttributeModifier(
                        STEP_ID, STEP_BONUS, AttributeModifier.Operation.ADD_VALUE));
            } else if (!stepApplies && present) {
                step.removeModifier(STEP_ID);
            }
        }
        if (worn && hasCharge && !player.getAbilities().flying && player.zza > 0.0F) {
            if (player.onGround()) {
                float bonus = 0.05F;
                if (player.isInWater()) {
                    bonus /= 4.0F;
                }
                player.moveRelative(1.0F, new Vec3(0.0D, 0.0D, bonus));
            } else {
                if (player.isInWater()) {
                    player.moveRelative(1.0F, new Vec3(0.0D, 0.0D, 0.025F));
                }
                Vec3 look = player.getLookAngle();
                Vec3 flat = new Vec3(look.x, 0.0D, look.z);
                if (flat.lengthSqr() > 1.0E-6) {
                    Vec3 motion = player.getDeltaMovement();
                    player.setDeltaMovement(motion.add(
                            flat.normalize().scale(player.zza * 0.03D)));
                }
            }
        }
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "arcaneresearch:textures/entity/armor/bootstraveler.png";
    }

    @Override
    public int getMaxCharge(ItemStack stack, LivingEntity entity) {
        return 240;
    }

    @Override
    public EnumChargeDisplay showInHud(ItemStack stack, LivingEntity entity) {
        return EnumChargeDisplay.PERIODIC;
    }

    /**
     * The movement assist is input-driven and therefore has to run on the client.
     * {@code Item#inventoryTick} only fires server-side in 26.4, so it is applied
     * from the client player tick exactly like the 1.20.1 inventory tick did.
     */
    @net.neoforged.fml.common.EventBusSubscriber(modid = arcaneresearch.Arcaneresearch.MODID,
            value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientMotion {
        private ClientMotion() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event) {
            Player player = event.getEntity();
            if (!player.level().isClientSide() || !player.isLocalPlayer()) {
                return;
            }
            ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
            if (boots.getItem() instanceof ItemBootsTraveller
                    && RechargeHelper.getCharge(boots) > 0) {
                applyMovementAssist(player);
            }
        }

        private static void applyMovementAssist(Player player) {
            if (player.getAbilities().flying || player.zza <= 0.0F) {
                return;
            }
            if (player.onGround()) {
                float bonus = 0.05F;
                if (player.isInWater()) {
                    bonus /= 4.0F;
                }
                player.moveRelative(1.0F, new Vec3(0.0D, 0.0D, bonus));
            } else {
                if (player.isInWater()) {
                    player.moveRelative(1.0F, new Vec3(0.0D, 0.0D, 0.025F));
                }
                Vec3 look = player.getLookAngle();
                Vec3 flat = new Vec3(look.x, 0.0D, look.z);
                if (flat.lengthSqr() > 1.0E-6) {
                    Vec3 motion = player.getDeltaMovement();
                    player.setDeltaMovement(motion.add(
                            flat.normalize().scale(player.zza * 0.03D)));
                }
            }
        }
    }
}
