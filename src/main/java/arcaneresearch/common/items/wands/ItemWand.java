package arcaneresearch.common.items.wands;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.enchantment.EnumInfusionEnchantment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.items.IArchitect;
import arcaneresearch.api.wands.*;
import arcaneresearch.common.lib.wands.StackSerialization;
import arcaneresearch.common.lib.wands.WandAuraHelper;
import arcaneresearch.common.lib.wands.WandRegistry;
import arcaneresearch.proxies.Proxies;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;

import javax.annotation.Nullable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ItemWand extends Item implements IFocusHostWand, IArchitect, IArchitectExtended {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.ITEMS);
    private static final ArcaneLogger AURA_LOGGER = ArcaneLogger.forCategory(ProfileCategory.AURA);
    private final DecimalFormat formatter = new DecimalFormat("#######.#");

    public ItemWand() {
        super(RegistrationId.item(RegistrationId.item(new Properties().rarity(Rarity.UNCOMMON))).stacksTo(1));
    }

    private static CompoundTag getCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void updateCustomTag(ItemStack stack, Consumer<CompoundTag> consumer) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, consumer);
    }

    private static ItemStack loadStack(CompoundTag tag, HolderLookup.Provider registries) {
        return StackSerialization.load(tag, registries);
    }

    private static CompoundTag saveStack(ItemStack stack, HolderLookup.Provider registries) {
        return StackSerialization.save(stack, registries);
    }

    @SuppressWarnings("resource")
    private static boolean isClientSide(Player player) {
        return player != null && player.level().isClientSide();
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public int getMaxVis(ItemStack stack) {
        return getMaxVisInternal(stack) / 100;
    }

    @Override
    public int getMaxVisHundredths(ItemStack stack) {
        return getMaxVisInternal(stack);
    }

    private int getMaxVisInternal(ItemStack stack) {
        WandRod rod = getRod(stack);
        if (rod == null) {
            return 0;
        }


        return (int) (rod.getCapacity() * (isSceptre(stack) ? 1.5F : 1.0F) * 100.0F);
    }

    @Override
    public int getVis(ItemStack stack, Aspect aspect) {
        return getVisInternal(stack, aspect) / 100;
    }

    private int getVisInternal(ItemStack stack, Aspect aspect) {
        if (stack.isEmpty() || aspect == null) {
            return 0;
        }

        CompoundTag tag = getCustomTag(stack);
        if (!tag.contains(aspect.getTag())) {
            return 0;
        }

        return tag.getIntOr(aspect.getTag(), 0);
    }

    @Override
    public AspectList getAllVis(ItemStack stack) {
        AspectList out = new AspectList();

        if (stack == null || stack.isEmpty()) {
            for (Aspect aspect : Aspect.getPrimalAspects()) {
                out.merge(aspect, 0);
            }
            return out;
        }

        CompoundTag tag = getCustomTag(stack);

        for (Aspect aspect : Aspect.getPrimalAspects()) {
            if (tag.contains(aspect.getTag())) {
                out.merge(aspect, tag.getIntOr(aspect.getTag(), 0) / 100);
            } else {
                out.merge(aspect, 0);
            }
        }
        return out;
    }

    private AspectList getAllVisInternal(ItemStack stack) {
        AspectList out = new AspectList();
        CompoundTag tag = getCustomTag(stack);
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            String key = aspect.getTag();
            if (tag.contains(key)) {
                out.merge(aspect, tag.getIntOr(key, 0));
            } else {
                out.merge(aspect, 0);
            }
        }
        return out;
    }

    @Override
    public AspectList getAspectsWithRoom(ItemStack stack) {
        AspectList out = new AspectList();
        AspectList cur = getAllVisInternal(stack);
        int maxVis = getMaxVisInternal(stack);
        for (Aspect aspect : cur.getAspects()) {
            int current = cur.getAmount(aspect);
            if (current < maxVis) {
                int room = Math.max(1, (maxVis - current) / 100);
                out.add(aspect, room);
            }
        }
        return out;
    }

     
    private boolean isFull(ItemStack stack) {
        AspectList room = getAspectsWithRoom(stack);
        return room == null || room.size() == 0;
    }

    private void storeVisInternal(ItemStack stack, Aspect aspect, int amount) {
        updateCustomTag(stack, tag -> tag.putInt(aspect.getTag(), amount));
    }

    @Override
    public boolean consumeVis(ItemStack stack, Player player, Aspect aspect, int amount, boolean simulate) {
        amount *= 100;
        amount = (int) (amount * getConsumptionModifier(stack, player, aspect, false));

        int current = getVisInternal(stack, aspect);
        if (current >= amount) {
            if (!simulate && !isClientSide(player)) {
                storeVisInternal(stack, aspect, current - amount);
            }
            AURA_LOGGER.debug("Wand consumed {} {} vis ({} left)", amount, aspect.getTag(), current - amount);
            return true;
        }
        AURA_LOGGER.once("wand.vis.shortage", LogLevel.DEBUG,
                "Wand lacks {}: have {}, need {}", aspect.getTag(), current, amount);
        return false;
    }

    @Override
    public boolean consumeAllVis(ItemStack stack, Player player, AspectList cost, boolean simulate, boolean crafting) {
        if (cost == null || cost.size() == 0) {
            return false;
        }
        AspectList needed = new AspectList();
        for (Aspect aspect : cost.getAspects()) {
            int amount = cost.getAmount(aspect) * 100;
            amount = (int) (amount * getConsumptionModifier(stack, player, aspect, crafting));

            if (amount <= 0) {
                continue;
            }

            if (getVisInternal(stack, aspect) < amount) {
                AURA_LOGGER.once("wand.cost shortage", LogLevel.DEBUG,
                        "Wand cannot pay {}: have {}, need {}", aspect.getTag(), getVisInternal(stack, aspect), amount);
                return false;
            }
            needed.add(aspect, amount);
        }
        if (!simulate && !isClientSide(player)) {
            for (Aspect aspect : needed.getAspects()) {
                int current = getVisInternal(stack, aspect);
                storeVisInternal(stack, aspect, current - needed.getAmount(aspect));
            }
        }
        return true;
    }

    @Override
    public int addVis(ItemStack stack, Aspect aspect, int amount, boolean simulate) {
        if (aspect == null || !aspect.isPrimal()) {
            return 0;
        }
        int stored = getVisInternal(stack, aspect) + amount * 100;
        int leftover = Math.max(stored - getMaxVisInternal(stack), 0);
        if (!simulate) {
            storeVisInternal(stack, aspect, Math.min(stored, getMaxVisInternal(stack)));
        }
        if (leftover > 0) {
            AURA_LOGGER.once("wand.vis overflow", LogLevel.DEBUG,
                    "Wand is full of {}: {} vis discarded", aspect.getTag(), leftover);
        }
        return (int) Math.floor(leftover / 100.0D);
    }

    @Override
    public float getConsumptionModifier(ItemStack stack, Player player, Aspect aspect, boolean crafting) {
        float modifier = 1.0F;

        WandCap cap = getCap(stack);
        if (cap != null) {
            List<Aspect> specialAspects = cap.getSpecialCostModifierAspects();
            if (specialAspects != null && specialAspects.contains(aspect)) {
                modifier = cap.getSpecialCostModifier();
            } else {
                modifier = cap.getBaseCostModifier();
            }
        }

        if (player != null) {
            modifier -= FocusManager.getTotalVisDiscount(player, aspect);
        }

        if (getFocus(stack) != null && !crafting) {
            modifier -= getFocusFrugal(stack) / 10.0F;
            if (isStaff(stack)) {
                modifier -= 0.1F;
            }
        }

        if (isSceptre(stack)) {
            modifier -= 0.1F;
        }

        int efficiency = EnumInfusionEnchantment.getInfusionEnchantmentLevel(
                stack, EnumInfusionEnchantment.MAGIC_EFFICIENCY);
        if (efficiency > 0) {
            modifier -= efficiency / 10.0F;
        }

        return Math.max(modifier, 0.1F);
    }

    @SuppressWarnings("unused")
    public AspectList getAspectsInChargeable(ItemStack stack) {
        return getAllVis(stack);
    }

    public Aspect handleRecharge(Level level, ItemStack stack, BlockPos pos, Player player, int amount) {
        WandCap cap = getCap(stack);
        if (cap != null) {
            amount += cap.getChargeBonus();
            if (cap.getRechargeMultiplier() != 1.0F) {
                amount = Math.max(1, Math.round(amount * cap.getRechargeMultiplier()));
            }
        }

        AspectList room = getAspectsWithRoom(stack);
        if (room == null) {
            return null;
        }

        for (Aspect aspect : room.getAspectsSortedByAmount()) {
            if (aspect == null) {
                continue;
            }
            if (player != null && WandAuraHelper.shouldPreserveAura(level, player, pos, aspect)) {
                continue;
            }

            int take = Math.min(amount, room.getAmount(aspect));
            int drained = WandAuraHelper.drainAuraAvailable(level, pos, aspect, take);
            if (drained > 0) {
                addVis(stack, aspect, drained, false);
                amount -= drained;
                if (amount <= 0) {
                    return aspect;
                }
            }
        }
        return null;
    }

    @Override
    public FocusItem getFocus(ItemStack stack) {
        return getFocus(stack, StackSerialization.registryAccess());
    }

    public FocusItem getFocus(ItemStack stack, HolderLookup.Provider registries) {
        ItemStack focusStack = getFocusStack(stack, registries);
        if (!focusStack.isEmpty() && focusStack.getItem() instanceof FocusItem basic) {
            return basic;
        }
        return null;
    }

    @Override
    public ItemStack getFocusStack(ItemStack stack) {
        return getFocusStack(stack, StackSerialization.registryAccess());
    }

    public ItemStack getFocusStack(ItemStack stack, HolderLookup.Provider registries) {
        CompoundTag tag = getCustomTag(stack);
        if (!tag.contains("focus")) {
            return ItemStack.EMPTY;
        }
        return loadStack(tag.getCompoundOrEmpty("focus"), registries);
    }

    @Override
    public void setFocus(ItemStack stack, ItemStack focus) {
        setFocus(stack, focus, StackSerialization.registryAccess());
    }

    public void setFocus(ItemStack stack, ItemStack focus, HolderLookup.Provider registries) {
        if (stack.isEmpty()) {
            return;
        }
        if (focus == null || focus.isEmpty()) {
            updateCustomTag(stack, tag -> tag.remove("focus"));
            LOGGER.debug("Wand focus removed");
        } else {
            CompoundTag saved = saveStack(focus, registries);
            updateCustomTag(stack, tag -> tag.put("focus", saved));
            LOGGER.debug("Wand focus set to {}", focus.getHoverName().getString());
        }
    }

    @Override
    public WandRod getRod(ItemStack stack) {
        CompoundTag tag = getCustomTag(stack);
        if (tag.contains("rod")) {
            WandRod rod = WandRod.getRod(tag.getStringOr("rod", ""));
            if (rod != null) {
                return rod;
            }
        }
        return WandRegistry.WAND_ROD_WOOD;
    }

    @Override
    public boolean isStaff(ItemStack stack) {
        WandRod rod = getRod(stack);
        return rod != null && rod.isStaff();
    }

     
    public static void setSceptre(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof IFocusHostWand wand) {
            wand.setSceptre(stack, true);
        }
    }

    @Override
    public void setRod(ItemStack stack, WandRod rod) {
        if (!stack.isEmpty() && rod != null) {
            updateCustomTag(stack, tag -> tag.putString("rod", rod.getTag()));
        }
    }

    @Override
    public WandCap getCap(ItemStack stack) {
        CompoundTag tag = getCustomTag(stack);
        if (tag.contains("cap")) {
            WandCap cap = WandCap.caps.get(tag.getStringOr("cap", ""));
            if (cap != null) {
                return cap;
            }
        }
        return WandRegistry.WAND_CAP_IRON;
    }

    @Override
    public void setCap(ItemStack stack, WandCap cap) {
        if (!stack.isEmpty() && cap != null) {
            updateCustomTag(stack, tag -> tag.putString("cap", cap.getTag()));
        }
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull ServerLevel level, @NotNull Entity entity,
                              @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (entity instanceof Player player) {
            WandRod rod = getRod(stack);
            if (rod != null && rod.getOnUpdate() != null) {
                rod.getOnUpdate().onUpdate(stack, player);
            }
            boolean selected = slot == EquipmentSlot.MAINHAND;
            boolean held = selected || player.getOffhandItem() == stack;
            if (held && player.tickCount % 5 == 0) {


                int rate = FocusManager.getBaseChargeRate(player, held, selected
                        ? player.getInventory().getSelectedSlot() : 9);
                if (rate > 0) {
                    handleRecharge(level, stack, player.blockPosition(), player, rate);
                }
            }
        }
    }

    @Override
    public int getFocusPotency(ItemStack stack) {
        if (getFocus(stack) == null) {
            return 0;
        }
        return getFocus(stack).getUpgradeLevel(getFocusStack(stack), FocusUpgradeType.potency)
                + (getRod(stack) != null && getRod(stack).hasPotencyBonus() ? 1 : 0);
    }

    @Override
    public int getFocusTreasure(ItemStack stack) {
        if (getFocus(stack) == null) {
            return 0;
        }
        return getFocus(stack).getUpgradeLevel(getFocusStack(stack), FocusUpgradeType.treasure);
    }

    @Override
    public int getFocusFrugal(ItemStack stack) {
        if (getFocus(stack) == null) {
            return 0;
        }
        return getFocus(stack).getUpgradeLevel(getFocusStack(stack), FocusUpgradeType.frugal);
    }

    @Override
    public int getFocusEnlarge(ItemStack stack) {
        if (getFocus(stack) == null) {
            return 0;
        }
        return getFocus(stack).getUpgradeLevel(getFocusStack(stack), FocusUpgradeType.enlarge);
    }

    @Override
    public int getFocusExtend(ItemStack stack) {
        if (getFocus(stack) == null) {
            return 0;
        }
        return getFocus(stack).getUpgradeLevel(getFocusStack(stack), FocusUpgradeType.extend);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        try {
            WandCap cap = getCap(stack);
            WandRod rod = getRod(stack);
            if (cap == null || rod == null) {
                return super.getName(stack);
            }
            return buildName(cap, rod, isStaff(stack), isSceptre(stack));
        } catch (Exception e) {
            return super.getName(stack);
        }
    }

    /**
     * Composes the 1.20.1-style display name ("Iron Capped Wooden Wand") from the
     * wand's cap, rod and form. Package-private so it is unit-testable without a
     * registered item.
     */
    static Component buildName(WandCap cap, WandRod rod, boolean staff, boolean sceptre) {
        String name = Component.translatable("item.Wand.name").getString();
        name = name.replace("%CAP", Component.translatable("item.Wand." + cap.getTag() + ".cap").getString());
        String rodTag = rod.getTag();
        if (rodTag.contains("_staff")) {
            rodTag = rodTag.substring(0, rodTag.indexOf("_staff"));
        }
        name = name.replace("%ROD", Component.translatable("item.Wand." + rodTag + ".rod").getString());
        String obj = staff ? Component.translatable("item.Wand.staff.obj").getString()
                : (sceptre ? Component.translatable("item.Wand.sceptre.obj").getString()
                : Component.translatable("item.Wand.wand.obj").getString());
        return Component.literal(name.replace("%OBJ", obj));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof IWandable wandable
                && wandable.onWandRightClick(level, stack, player, pos, ctx.getClickedFace())) {
            LOGGER.once("wand.interact.block", LogLevel.DEBUG,
                    "Wand used on wandable block {} at {}", state.getBlock(), pos);
            return InteractionResult.SUCCESS;
        }
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile instanceof IWandable wandable
                && wandable.onWandRightClick(level, stack, player, pos, ctx.getClickedFace())) {
            return InteractionResult.SUCCESS;
        }
        if (WandTriggerRegistry.hasTrigger(state)
                && WandTriggerRegistry.performTrigger(level, stack, player, pos, ctx.getClickedFace(), state)) {
            LOGGER.once("wand.trigger", LogLevel.DEBUG, "Wand trigger fired on block {} at {}", state.getBlock(), pos);
            return InteractionResult.SUCCESS;
        }
        if (state.getBlock() instanceof arcaneresearch.api.casters.IInteractWithCaster casterBlock
                && casterBlock.onCasterRightClick(level, stack, player, pos, ctx.getClickedFace(), ctx.getHand())) {
            return InteractionResult.SUCCESS;
        }
        if (tile instanceof arcaneresearch.api.casters.IInteractWithCaster casterTile
                && casterTile.onCasterRightClick(level, stack, player, pos, ctx.getClickedFace(), ctx.getHand())) {
            return InteractionResult.SUCCESS;
        }
        if (arcaneresearch.api.casters.CasterTriggerRegistry.hasTrigger(state)
                && arcaneresearch.api.casters.CasterTriggerRegistry.performTrigger(level, stack, player, pos,
                ctx.getClickedFace(), state)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof arcaneresearch.common.tiles.aura.AuraNodeTile
                    || be instanceof arcaneresearch.common.tiles.aura.TileJarNode) {
                if (isFull(stack)) {
                    return InteractionResult.CONSUME;
                }
                setObjectInUse(stack, pos.getX(), pos.getY(), pos.getZ());
                player.startUsingItem(hand);
                return InteractionResult.CONSUME;
            }
        }

        FocusItem focus = getFocus(stack);
        if (focus == null) {
            LOGGER.once("wand.no.focus", LogLevel.DEBUG, "Wand used without a focus");
            return super.use(level, player, hand);
        }

        ItemStack focusStack = getFocusStack(stack);

        if (!focus.isVisCostPerTick(focusStack) && !FocusManager.isOnCooldown(player)) {
            AspectList cost = focus.getVisCost(focusStack);
            if (focus.handlesOwnVisCost(focusStack) || consumeAllVis(stack, player, cost, true, false)) {
                LOGGER.debug("Wand activating focus {} (cost={})", focus.getClass().getSimpleName(), cost.visSize());
                FocusManager.setCooldown(player, focus.getActivationCooldown(focusStack));
                boolean activated = focus.onFocusActivation(stack, level, player, hit, 0);
                if (!focus.handlesOwnVisCost(focusStack) && activated) {
                    consumeAllVis(stack, player, cost, level.isClientSide(), false);
                }
                return InteractionResult.SUCCESS;
            }
        }

        if (focus.isVisCostPerTick(focusStack) && !FocusManager.isOnCooldown(player)) {
            LOGGER.once("wand.channel", LogLevel.DEBUG, "Wand channeling per-tick focus {}", focus.getClass().getSimpleName());
            player.startUsingItem(hand);
            FocusManager.setCooldown(player, -1);
            return InteractionResult.CONSUME;
        }

        return super.use(level, player, hand);
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity, @NotNull ItemStack stack, int remainingTicks) {
        if (!(entity instanceof Player player)) {
            return;
        }

        IWandable target = getObjectInUse(stack, level);
        if (target != null) {
            target.onUsingWandTick(stack, player, remainingTicks);
            if (isFull(stack)) {
                player.stopUsingItem();
            }
            return;
        }

        FocusItem focus = getFocus(stack);
        if (focus == null || FocusManager.isOnCooldown(player)) {
            return;
        }

        AspectList cost = focus.getVisCost(getFocusStack(stack));
        if (!consumeAllVis(stack, player, cost, true, false)) {
            LOGGER.once("wand.tick.shortage", LogLevel.DEBUG,
                    "Wand stopped channeling {}: not enough vis", focus.getClass().getSimpleName());
            player.stopUsingItem();
            return;
        }

        BlockHitResult hit = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        FocusManager.setCooldown(player, focus.getActivationCooldown(getFocusStack(stack)));
        if (focus.onFocusActivation(stack, level, player, hit, remainingTicks)) {
            consumeAllVis(stack, player, cost, level.isClientSide(), false);
        }
    }

    public void setObjectInUse(ItemStack stack, int x, int y, int z) {
        updateCustomTag(stack, tag -> {
            tag.putInt("IIUX", x);
            tag.putInt("IIUY", y);
            tag.putInt("IIUZ", z);
        });
    }

    public void clearObjectInUse(ItemStack stack) {
        updateCustomTag(stack, tag -> {
            tag.remove("IIUX");
            tag.remove("IIUY");
            tag.remove("IIUZ");
        });
    }

    public IWandable getObjectInUse(ItemStack stack, Level level) {
        CompoundTag tag = getCustomTag(stack);
        if (tag.contains("IIUX")) {
            BlockPos pos = new BlockPos(tag.getIntOr("IIUX", 0), tag.getIntOr("IIUY", 0), tag.getIntOr("IIUZ", 0));
            BlockEntity tile = level.getBlockEntity(pos);
            if (tile instanceof IWandable wandable) {
                return wandable;
            }
        }
        return null;
    }

    @Override
    public boolean releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return false;
        }

        IWandable target = getObjectInUse(stack, level);
        if (target != null) {
            target.onWandStoppedUsing(stack, level, player, timeLeft);
        }
        clearObjectInUse(stack);
        return true;
    }

    @Override
    public @NotNull ItemUseAnimation getUseAnimation(@NotNull ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity user) {
        return 72000;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return false;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        ItemStack focusStack = getFocusStack(stack);
        FocusItem focus = getFocus(stack);
        if (focus != null && !focusStack.isEmpty() && !FocusManager.isOnCooldown(entity)) {
            FocusManager.setCooldown(entity, focus.getActivationCooldown(focusStack));
            return focusStack.getItem().onEntitySwing(focusStack, entity, hand);
        }
        return super.onEntitySwing(stack, entity, hand);
    }

    /**
     * 26.4 removed {@code Item.onBlockStartBreak}, so the focus no longer receives a
     * cancellable "break start" callback. {@link FocusItem#onFocusBlockStartBreak} is
     * now a notification fired after the block was broken and its boolean result is
     * ignored: no focus in the mod returns {@code true}, so no cancellation is needed.
     */
    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (entity instanceof Player player) {
            FocusItem focus = getFocus(stack);
            if (focus != null && !FocusManager.isOnCooldown(player)) {
                FocusManager.setCooldown(player, focus.getActivationCooldown(getFocusStack(stack)));
                focus.onFocusBlockStartBreak(stack, pos, player);
            }
        }
        return super.mineBlock(stack, level, state, pos, entity);
    }

    @Override
    public float getDestroySpeed(@NotNull ItemStack stack, @NotNull BlockState state) {
        FocusItem focus = getFocus(stack);
        if (focus != null) {
            ItemStack focusStack = getFocusStack(stack);
            if (!focusStack.isEmpty()) {
                return focusStack.getItem().getDestroySpeed(focusStack, state);
            }
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        FocusItem focus = getFocus(stack);
        if (focus != null) {
            return getFocusStack(stack).isCorrectToolForDrops(state);
        }
        return false;
    }

    @Override
    public ArrayList<BlockPos> getArchitectBlocks(ItemStack stack, Level level, BlockPos pos, Direction side,
                                                  Player player) {
        FocusItem focus = getFocus(stack);
        if (focus instanceof IArchitect architect) {
            return architect.getArchitectBlocks(stack, level, pos, side, player);
        }
        return new ArrayList<>();
    }

    @Override
    public BlockHitResult getArchitectMOP(ItemStack stack, Level level, LivingEntity entity) {
        FocusItem focus = getFocus(stack);
        if (focus instanceof IArchitectExtended extended) {
            HitResult result = extended.getArchitectMOP(stack, level, entity);
            return result instanceof BlockHitResult block ? block : null;
        }
        if (focus instanceof IArchitect architect) {
            return architect.getArchitectMOP(stack, level, entity);
        }
        return null;
    }

    @Override
    public boolean useBlockHighlight(ItemStack stack) {
        FocusItem focus = getFocus(stack);
        if (focus instanceof IArchitectExtended extended) {
            return extended.useBlockHighlight(stack);
        }
        if (focus instanceof IArchitect architect) {
            return architect.useBlockHighlight(stack);
        }
        return true;
    }

    @Override
    public boolean showAxis(ItemStack stack, Level level, Player player, Direction side, IArchitect.EnumAxis axis) {
        FocusItem focus = getFocus(stack);
        if (focus instanceof IArchitect architect) {
            return architect.showAxis(stack, level, player, side, axis);
        }
        return false;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        boolean shift = false;
        try {
            shift = Proxies.get().isShiftKeyDown();
        } catch (Exception ignored) {
        }

        ItemStack focusStack = getFocusStack(stack);
        FocusItem focus = focusStack.getItem() instanceof FocusItem b ? b : null;

        List<Component> lines = new ArrayList<>();
        CompoundTag tag = getCustomTag(stack);
        if (!tag.isEmpty()) {
            String line = "";
            int total = 0;
            int count = 0;

            for (Aspect aspect : Aspect.getPrimalAspects()) {
                String aspectTag = aspect.getTag();
                if (!tag.contains(aspectTag)) {
                    continue;
                }

                String amount = String.valueOf(getVis(stack, aspect));
                float mod = getConsumptionModifier(stack, null, aspect, false);
                String consumption = formatter.format(mod * 100.0F);
                count++;
                total += (int) (mod * 100.0F);

                String extra = "";
                if (focus != null) {
                    float cost = focus.getVisCost(focusStack).getAmount(aspect) * mod;
                    if (cost > 0.0F) {
                        extra = ", " + formatter.format(cost) + " "
                                + Component.translatable(focus.isVisCostPerTick(focusStack)
                                ? "item.Focus.cost2" : "item.Focus.cost1").getString();
                    }
                }

                if (shift) {
                    lines.add(Component.literal(" §" + aspect.getChatcolor() + aspect.getName() + " x " + amount
                            + ", (" + consumption + "% "
                            + Component.translatable("arcaneresearch.vis.cost").getString() + ")" + extra));
                } else {
                    line = line.isEmpty() ? "" : line + " | ";
                    line += "§" + aspect.getChatcolor() + amount + "§r";
                }
            }

            if (!shift && count > 0) {
                lines.add(Component.literal(line));
                total /= count;
                lines.add(Component.literal(" (" + total + "% "
                        + Component.translatable("arcaneresearch.vis.costavg").getString() + ")"));
            }
        }

        int insert = lines.size();
        WandCap cap = getCap(stack);
        if (cap != null) {
            lines.add(insert, Component.literal(ChatFormatting.GOLD + Component.translatable("item.capacity.text").getString()
                    + " " + getMaxVis(stack) + "§r"));
            if (cap.getChargeBonus() > 0) {
                lines.add(insert + 1, Component.literal(ChatFormatting.AQUA
                        + Component.translatable("item.chargebonus.text").getString() + " +"
                        + cap.getChargeBonus() + "§r"));
            }
            if (cap.getRechargeMultiplier() != 1.0F) {
                lines.add(insert + 1, Component.literal(ChatFormatting.AQUA
                        + Component.translatable("item.rechargemult.text").getString() + " x"
                        + cap.getRechargeMultiplier() + "§r"));
            }
        }

        if (focus != null) {
            lines.add(Component.literal(ChatFormatting.BOLD.toString() + ChatFormatting.ITALIC
                    + ChatFormatting.GREEN + focusStack.getHoverName().getString()));
            if (shift) {
                focus.addFocusInformation(focusStack, context.level(), lines, flag);
            }
        }
        lines.forEach(tooltip);
    }
}
