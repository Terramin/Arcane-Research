package arcaneresearch.common.items.curios;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModEffects;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

 
public final class IchorTrinkets {
    public static final Identifier BLOCK_TALISMAN = id("block_talisman");
    public static final Identifier CLEANSING_TALISMAN = id("cleansing_talisman");
    public static final Identifier XP_TALISMAN = id("xp_talisman");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private IchorTrinkets() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static CompoundTag customTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static net.minecraft.world.item.component.BlockItemStateProperties toBlockItemState(BlockState state) {
        var props = net.minecraft.world.item.component.BlockItemStateProperties.EMPTY;
        for (var property : state.getProperties()) {
            props = props.with((net.minecraft.world.level.block.state.properties.Property) property,
                    (Comparable) state.getValue((net.minecraft.world.level.block.state.properties.Property) property));
        }
        return props;
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, BLOCK_TALISMAN.getPath(), () -> new BlockTalisman(
                RegistrationId.item(new Item.Properties()).stacksTo(1).rarity(Rarity.EPIC)));
        RegistrationId.register(items, CLEANSING_TALISMAN.getPath(), () -> new CleansingTalisman(
                RegistrationId.item(new Item.Properties()).stacksTo(1).durability(CleansingTalisman.USES).rarity(Rarity.UNCOMMON)));
        RegistrationId.register(items, XP_TALISMAN.getPath(), () -> new XpTalisman(
                RegistrationId.item(new Item.Properties()).stacksTo(1).rarity(Rarity.UNCOMMON)));
    }

    public static final class BlockTalisman extends Item implements ICurioItem {
        private static final String BLOCK_TAG = "TalismanBlock";
        private static final String COUNT_TAG = "TalismanCount";
        private static final String ACTIVE_TAG = "RingActive";


        private static final String BLOCK_STATE_TAG = "blockState";

        public BlockTalisman(Properties properties) {
            super(properties);
        }

        public static Item stored(ItemStack stack) {
            CompoundTag tag = customTag(stack);
            if (tag.contains(BLOCK_TAG)) {
                Item item = itemById(tag.getStringOr(BLOCK_TAG, ""));
                if (item != Items.AIR) {
                    return item;
                }
            }

            Block block = storedBlock(stack);
            if (block != Blocks.AIR) {
                Item blockItem = block.asItem();
                if (blockItem != null && blockItem != Items.AIR) {
                    return blockItem;
                }
            }
            return Items.AIR;
        }




        public static Block storedBlock(ItemStack stack) {
            CompoundTag tag = customTag(stack);

            if (tag.contains(BLOCK_TAG)) {
                Item item = itemById(tag.getStringOr(BLOCK_TAG, ""));
                if (item instanceof BlockItem blockItem) {
                    return blockItem.getBlock();
                }
            }

            if (tag.contains(BLOCK_STATE_TAG)) {
                BlockState state = NbtUtils.readBlockState(
                        BuiltInRegistries.BLOCK, tag.getCompoundOrEmpty(BLOCK_STATE_TAG));
                if (!state.isAir()) {
                    return state.getBlock();
                }
            }

            return Blocks.AIR;
        }

        public static boolean isBound(ItemStack stack) {
            return storedBlock(stack) != Blocks.AIR;
        }

        public static BlockState storedBlockState(ItemStack stack) {
            CompoundTag tag = customTag(stack);
            if (tag.contains(BLOCK_STATE_TAG)) {
                BlockState state = NbtUtils.readBlockState(
                        BuiltInRegistries.BLOCK, tag.getCompoundOrEmpty(BLOCK_STATE_TAG));
                if (!state.isAir()) {
                    return state;
                }
            }

            Block block = storedBlock(stack);
            return block == Blocks.AIR ? Blocks.AIR.defaultBlockState() : block.defaultBlockState();
        }

        private static Item itemById(String id) {
            Identifier location = Identifier.tryParse(id);
            if (location == null) {
                return Items.AIR;
            }
            Item item = BuiltInRegistries.ITEM.getValue(location);
            return item == null ? Items.AIR : item;
        }

        private static void applyStoredBlockState(ItemStack ring, ItemStack target) {
            BlockState state = storedBlockState(ring);
            if (!state.isAir()) {
                target.set(DataComponents.BLOCK_STATE, toBlockItemState(state));
            }
        }

        private static ItemStack storedItemStack(ItemStack ring, int count) {
            ItemStack result = new ItemStack(stored(ring), count);
            applyStoredBlockState(ring, result);
            return result;
        }

        public static int count(ItemStack stack) {
            CompoundTag tag = customTag(stack);
            return tag.contains(COUNT_TAG)
                    ? Math.max(0, tag.getIntOr(COUNT_TAG, 0)) : 0;
        }

        private static void setCount(ItemStack stack, int count) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                if (count <= 0) {
                    tag.remove(COUNT_TAG);
                } else {
                    tag.putInt(COUNT_TAG, count);
                }
            });
        }

        private static int remove(ItemStack stack, int count) {
            int current = count(stack);
            int taken = Math.min(current, Math.max(0, count));
            setCount(stack, current - taken);
            return taken;
        }

        private static int add(ItemStack stack, int count) {
            int current = count(stack);
            int added = Math.min(Integer.MAX_VALUE - current, Math.max(0, count));
            setCount(stack, current + added);
            return added;
        }

        public static boolean isActive(ItemStack stack) {
            if (!stack.has(DataComponents.CUSTOM_DATA)) return false;
            return customTag(stack).getBooleanOr(ACTIVE_TAG, false);
        }

        private static void setActive(ItemStack stack, boolean active) {
            if (active) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(ACTIVE_TAG, true));
            } else if (stack.has(DataComponents.CUSTOM_DATA)) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(ACTIVE_TAG));
            }
        }

        @Override
        public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (isBound(stack) && player.isShiftKeyDown()) {
                if (!level.isClientSide()) {
                    setActive(stack, !isActive(stack));
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, 0.1F);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        @Override
        public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
            Player player = context.getPlayer();
            if (player == null) {
                return InteractionResult.PASS;
            }
            Level level = context.getLevel();
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            BlockPos pos = context.getClickedPos();
            Item item = stored(stack);
            if (!isBound(stack) || count(stack) == 0) {
                BlockState clickedState = level.getBlockState(pos);
                Block block = clickedState.getBlock();
                if (block == Blocks.AIR) {
                    return InteractionResult.PASS;
                }

                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.put(BLOCK_STATE_TAG, NbtUtils.writeBlockState(clickedState));

                    Item blockItem = block.asItem();
                    if (blockItem != null && blockItem != Items.AIR) {
                        tag.putString(BLOCK_TAG, BuiltInRegistries.ITEM.getKey(blockItem).toString());
                    } else {

                        tag.remove(BLOCK_TAG);
                    }
                });
                setCount(stack, 0);
                return InteractionResult.SUCCESS;
            }
            if (item != Items.AIR) {
                if (level.getBlockEntity(pos) instanceof Container container) {
                    return insert(stack, container, context.getClickedFace())
                            ? InteractionResult.SUCCESS : InteractionResult.PASS;
                }
                ItemStack single = storedItemStack(stack, 1);
                UseOnContext placement = new UseOnContext(level, player, context.getHand(), single,
                        new BlockHitResult(context.getClickLocation(), context.getClickedFace(),
                                pos, context.isInside()));
                if (single.useOn(placement).consumesAction()) {
                    remove(stack, 1);
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        }

        private static boolean canPlace(Container container, int slot, ItemStack candidate, Direction face) {
            return container.canPlaceItem(slot, candidate)
                    && (!(container instanceof WorldlyContainer worldly)
                    || worldly.canPlaceItemThroughFace(slot, candidate, face));
        }

        private static boolean insert(ItemStack ring, Container container, Direction face) {
            Item storedItem = stored(ring);
            if (storedItem == null || storedItem == Items.AIR) {
                return false;
            }

            int[] slots;
            if (container instanceof WorldlyContainer worldly) {
                slots = worldly.getSlotsForFace(face);
            } else {
                slots = new int[container.getContainerSize()];
                for (int i = 0; i < slots.length; i++) {
                    slots[i] = i;
                }
            }
            boolean changed = false;
            for (int slot : slots) {
                int available = count(ring);
                if (available <= 0) {
                    break;
                }
                ItemStack inSlot = container.getItem(slot);
                if (inSlot.isEmpty()) {
                    int limit = Math.min(storedItem.getDefaultMaxStackSize(), container.getMaxStackSize());
                    int move = Math.min(limit, available);
                    if (move > 0) {
                        ItemStack placed = new ItemStack(storedItem, move);
                        applyStoredBlockState(ring, placed);
                        if (canPlace(container, slot, placed, face)) {
                            remove(ring, move);
                            container.setItem(slot, placed);
                            container.setChanged();
                            changed = true;
                        }
                    }
                } else if (inSlot.getItem() == storedItem) {
                    int limit = Math.min(inSlot.getMaxStackSize(), container.getMaxStackSize());
                    int move = Math.min(limit - inSlot.getCount(), available);
                    if (move > 0 && canPlace(container, slot, inSlot, face)) {
                        inSlot.grow(remove(ring, move));
                        container.setChanged();
                        changed = true;
                    }
                }
            }
            return changed;
        }

        
        @Override
        public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                    @NotNull TooltipDisplay display, @NotNull java.util.function.Consumer<Component> tooltip,
                                    @NotNull TooltipFlag flag) {
            Item item = stored(stack);
            if (item != Items.AIR) {
                tooltip.accept(new ItemStack(item).getHoverName().copy()
                        .append(" (x" + count(stack) + ")"));
            }
            tooltip.accept(Component.translatable(isActive(stack)
                    ? "arcaneresearch.misc.active" : "arcaneresearch.misc.inactive"));
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return slotContext.identifier().equals("ring");
        }

        @Override
        public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
            return false;
        }

        @Override
        public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
            return true;
        }

        @Override
        public void curioTick(SlotContext slotContext, ItemStack stack) {
            LivingEntity wearer = slotContext.entity();
            if (!(wearer instanceof ServerPlayer player) || !isActive(stack)) {
                return;
            }
            Item item = stored(stack);
            if (item != Items.AIR) {
                absorb(stack, item, player);
            }
        }

        public static void absorb(ItemStack ring, Item item, ServerPlayer player) {
            Inventory inventory = player.getInventory();
            int size = Math.min(36, inventory.getContainerSize());
            int highest = -1;
            boolean hasFreeSlot = false;
            int[] counts = new int[size];
            for (int slot = 0; slot < size; slot++) {
                ItemStack inSlot = inventory.getItem(slot);
                if (inSlot.isEmpty()) {
                    hasFreeSlot = true;
                    continue;
                }
                if (inSlot.getItem() == item) {
                    counts[slot] = inSlot.getCount();
                    if (highest == -1) {
                        highest = slot;
                    } else if (counts[slot] > counts[highest] && highest > 8) {
                        highest = slot;
                    }
                }
            }
            if (highest == -1) {
                ItemStack carried = player.containerMenu.getCarried();
                if (hasFreeSlot && (carried.isEmpty() || carried.getItem() != item)) {
                    int amount = remove(ring, item.getDefaultMaxStackSize());
                    if (amount > 0) {
                        ItemStack given = storedItemStack(ring, amount);
                        int before = given.getCount();
                        inventory.add(given);
                        if (given.getCount() != before) {
                            inventory.setChanged();
                        }
                        if (!given.isEmpty()) {
                            add(ring, given.getCount());
                        }
                    }
                }
                return;
            }
            boolean changed = false;
            for (int slot = 0; slot < size; slot++) {
                int amount = counts[slot];
                if (slot == highest || amount == 0) {
                    continue;
                }
                if ((long) count(ring) + amount <= Integer.MAX_VALUE) {
                    add(ring, amount);
                    inventory.setItem(slot, ItemStack.EMPTY);
                    changed = true;
                }
            }
            ItemStack inHighest = inventory.getItem(highest);
            int missing = inHighest.getMaxStackSize() - inHighest.getCount();
            if (missing > 0) {
                int added = remove(ring, missing);
                if (added > 0) {
                    inHighest.grow(added);
                    changed = true;
                }
            }
            if (changed) {
                inventory.setChanged();
            }
        }
    }

    public static final class CleansingTalisman extends Item implements ICurioItem {
        public static final int USES = 100;
        private static final int DEFAULT_DAMAGE = 1;
        private static final int WARP_DAMAGE = 10;
        private static final String ACTIVE_TAG = "arcaneresearch:active";

        public CleansingTalisman(Properties properties) {
            super(properties);
        }

        public static boolean isEnabled(ItemStack stack) {
            return stack.has(DataComponents.CUSTOM_DATA) && customTag(stack).getBooleanOr(ACTIVE_TAG, false);
        }

        private static void flipEnabled(ItemStack stack) {
            if (isEnabled(stack)) {
                if (stack.has(DataComponents.CUSTOM_DATA)) {
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(ACTIVE_TAG));
                }
            } else {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(ACTIVE_TAG, true));
            }
        }

        private static boolean isWarpEffect(MobEffectInstance effect) {
            return effect.getEffect() == ModEffects.BLURRED_VISION.holder()
                    || effect.getEffect() == ModEffects.DEATH_GAZE.holder()
                    || effect.getEffect() == ModEffects.INFECTIOUS_VIS_EXHAUST.holder()
                    || effect.getEffect() == ModEffects.SUN_SCORNED.holder()
                    || effect.getEffect() == ModEffects.UNNATURAL_HUNGER.holder();
        }

        @Override
        public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!player.isShiftKeyDown()) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                flipEnabled(stack);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, 0.1F);
            }
            return InteractionResult.SUCCESS;
        }

        
        @Override
        public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                    @NotNull TooltipDisplay display, @NotNull java.util.function.Consumer<Component> tooltip,
                                    @NotNull TooltipFlag flag) {
            tooltip.accept(Component.translatable(isEnabled(stack)
                    ? "arcaneresearch.misc.active" : "arcaneresearch.misc.inactive"));
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return slotContext.identifier().equals("necklace");
        }

        @Override
        public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
            return true;
        }

        @Override
        public boolean canSync(SlotContext slotContext, ItemStack stack) {
            return true;
        }

        @Override
        public void curioTick(SlotContext slotContext, ItemStack stack) {
            LivingEntity entity = slotContext.entity();
            if (entity.level() instanceof ServerLevel level && entity instanceof Player
                    && isEnabled(stack) && entity.tickCount % 20 == 0) {
                cleanse(level, stack, entity);
            }
        }

        private static boolean cleanse(ServerLevel level, ItemStack stack, LivingEntity wearer) {
            boolean removed = false;
            int damage = DEFAULT_DAMAGE;
            if (wearer.isOnFire()) {
                wearer.extinguishFire();
                removed = true;
            } else {
                for (MobEffectInstance effect : new ArrayList<>(wearer.getActiveEffects())) {
                    if (effect.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
                        continue;
                    }
                    wearer.removeEffect(effect.getEffect());
                    removed = true;
                    if (isWarpEffect(effect)) {
                        damage = WARP_DAMAGE;
                    }
                    break;
                }
            }
            if (removed) {
                stack.hurtAndBreak(damage, level, wearer, broken -> {
                });
                level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                        ModSounds.WAND.get(), SoundSource.PLAYERS, 0.3F, 0.1F);
            }
            return removed;
        }
    }

    public static final class XpTalisman extends Item implements ICurioItem {
        public static final int MAX_XP = 1500;
        public static final int BOTTLE_COST = 10;
        private static final String XP_TAG = "arcaneresearch:xp";
        private static final String ACTIVE_TAG = "arcaneresearch:active";

        public XpTalisman(Properties properties) {
            super(properties);
        }

        public static int xp(ItemStack stack) {
            CompoundTag tag = customTag(stack);
            return tag.contains(XP_TAG) ? tag.getIntOr(XP_TAG, 0) : 0;
        }

        public static boolean absorbing(ItemStack stack) {
            CompoundTag tag = customTag(stack);
            return tag.getBooleanOr(ACTIVE_TAG, false);
        }

        @Override
        public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.isShiftKeyDown()) {
                if (xp(stack) >= MAX_XP) {
                    return InteractionResult.PASS;
                }
                if (level.isClientSide()) {
                    return InteractionResult.SUCCESS;
                }
                CustomData.update(DataComponents.CUSTOM_DATA, stack,
                        tag -> tag.putBoolean(ACTIVE_TAG, !absorbing(stack)));
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, 0.1F);
                return InteractionResult.SUCCESS;
            }
            int stored = xp(stack);
            if (stored <= 0) {
                return InteractionResult.PASS;
            }
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            int amount = Math.min(stored, BOTTLE_COST);
            player.giveExperiencePoints(amount);
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(XP_TAG, stored - amount));
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS,
                    0.1F, 0.1F + level.getRandom().nextFloat() / 2.0F);
            return InteractionResult.SUCCESS;
        }

        
        @Override
        public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                    @NotNull TooltipDisplay display, @NotNull java.util.function.Consumer<Component> tooltip,
                                    @NotNull TooltipFlag flag) {
            tooltip.accept(Component.literal("XP: " + xp(stack)));
            if (xp(stack) >= MAX_XP) {
                tooltip.accept(Component.translatable("arcaneresearch.misc.full"));
            } else {
                tooltip.accept(Component.translatable(absorbing(stack)
                        ? "arcaneresearch.misc.absorbing" : "arcaneresearch.misc.notAbsorbing"));
            }
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return slotContext.identifier().equals("necklace");
        }

        @Override
        public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
            return false;
        }

        @Override
        public boolean canSync(SlotContext slotContext, ItemStack stack) {
            return true;
        }

        @Override
        public void curioTick(SlotContext slotContext, ItemStack stack) {
            LivingEntity entity = slotContext.entity();
            if (!(entity.level() instanceof ServerLevel level) || !absorbing(stack)
                    || entity.tickCount % 5 != 0) {
                return;
            }
            int current = xp(stack);
            int remaining = MAX_XP - current;
            if (remaining <= 0) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(ACTIVE_TAG, false));
                return;
            }
            int added = 0;
            AABB box = new AABB(entity.getX() - 3, entity.getY() - 3, entity.getZ() - 3,
                    entity.getX() + 3, entity.getY() + 3, entity.getZ() + 3);
            for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, box)) {
                if (orb.isRemoved()) {
                    continue;
                }
                int value = orb.getValue();
                if (added + value <= remaining) {
                    added += value;
                    remaining -= value;
                    orb.discard();
                    level.playSound(null, orb.getX(), orb.getY(), orb.getZ(),
                            ModSounds.ZAP.get(), SoundSource.PLAYERS, value / 10.0F, 1.0F);
                    if (remaining <= 0) {
                        break;
                    }
                }
            }
            final int total = Math.min(MAX_XP, current + added);
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(XP_TAG, total));
        }
    }
}
