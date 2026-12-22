package arcaneresearch.common.items.wands.foci;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.api.wands.FocusUpgradeType;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.common.lib.client.ClientFx;

import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntSupplier;






public final class Foci {
    public static final Identifier FOCUS_FLIGHT = id("wand_focus_flight");
    public static final Identifier FOCUS_DISLOCATION = id("wand_focus_dislocation");
    public static final Identifier FOCUS_TELEKINESIS = id("wand_focus_telekinesis");
    public static final Identifier FOCUS_SMELT = id("wand_focus_smelt");
    public static final Identifier FOCUS_HEAL = id("wand_focus_heal");
    public static final Identifier FOCUS_ENDER_CHEST = id("wand_focus_ender_chest");
    public static final Identifier FOCUS_DEFLECT = id("wand_focus_deflect");
    public static final Identifier FOCUS_XP_DRAIN = id("wand_focus_xp_drain");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private Foci() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, FOCUS_FLIGHT.getPath(), FlightFocus::new);
        RegistrationId.register(items, FOCUS_DISLOCATION.getPath(), DislocationFocus::new);
        RegistrationId.register(items, FOCUS_TELEKINESIS.getPath(), TelekinesisFocus::new);
        RegistrationId.register(items, FOCUS_SMELT.getPath(), SmeltFocus::new);
        RegistrationId.register(items, FOCUS_HEAL.getPath(), HealFocus::new);
        RegistrationId.register(items, FOCUS_ENDER_CHEST.getPath(), EnderChestFocus::new);
        RegistrationId.register(items, FOCUS_DEFLECT.getPath(), DeflectFocus::new);
        RegistrationId.register(items, FOCUS_XP_DRAIN.getPath(), XpDrainFocus::new);
    }

    public abstract static class TtFocusBase extends FocusItem {
        protected TtFocusBase(String texture, int renderColor) {
            this(texture, renderColor, Rarity.RARE);
        }

        protected TtFocusBase(String texture, int renderColor, Rarity rarity) {
            super(texture, Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
                    "item/wand/" + texture), renderColor, RegistrationId.item(new Properties().rarity(rarity)));
        }
    }

    public static final class FlightFocus extends TtFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.AIR, 15);

        public FlightFocus() {
            super("focus_flight", 0x9EF2FF);
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0x9EF2FF;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "FLIGHT";
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.treasure, FocusUpgradeType.potency};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || !(wand.getItem() instanceof IFocusHost host)) {
                return false;
            }
            if (!host.consumeAllVis(wand, player, COST.copy(), true, false)) {
                return false;
            }
            ItemStack focusStack = host.getFocusStack(wand);
            var focusItem = host.getFocus(wand);
            int potency = focusItem == null ? 0
                    : focusItem.getUpgradeLevel(focusStack, FocusUpgradeType.potency);

            double force = 2.0 / 3.0 * (1.0 + potency * 0.2);
            Vec3 look = player.getLookAngle();
            Vec3 motion = look.scale(force);
            player.setDeltaMovement(motion);
            player.resetFallDistance();
            if (level instanceof ServerLevel serverLevel) {
                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    arcaneresearch.common.lib.utils.EntityUtils.resetFloatCounter(serverPlayer);
                }
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.WIND.get(), SoundSource.PLAYERS, 0.4F, 1.0F);
            } else {
                for (int index = 0; index < 5; index++) {
                    ClientFx.get().smokeSpiral(player.getX(),
                            player.getY() - motion.y, player.getZ(),
                            2.0F, level.getRandom().nextInt(360), (int) player.getY(), 0x9E2FF);
                }
            }
            return true;
        }
    }

    public record DislocatedBlock(BlockState state, CompoundTag tile) {
        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.put("state", NbtUtils.writeBlockState(state));
            tag.put("tile", tile);
            return tag;
        }

        public static DislocatedBlock load(CompoundTag tag) {
            BlockState state = readState(tag.getCompoundOrEmpty("state"));
            if (state == null) {
                return null;
            }
            return new DislocatedBlock(state, tag.getCompoundOrEmpty("tile").copy());
        }

        private static BlockState readState(CompoundTag payload) {
            String name = payload.getStringOr("Name", "");
            if (name.isEmpty()) {
                return null;
            }
            Block block = BuiltInRegistries.BLOCK.getValue(Identifier.tryParse(name));
            if (block == null) {
                return null;
            }
            BlockState state = block.defaultBlockState();
            if (payload.contains("Properties")) {
                CompoundTag properties = payload.getCompoundOrEmpty("Properties");
                for (String key : properties.keySet()) {
                    state = applyValue(state, state.getBlock().getStateDefinition().getProperty(key),
                            properties.getStringOr(key, ""));
                }
            }
            return state;
        }

        private static <T extends Comparable<T>> BlockState applyValue(BlockState state,
                                                                       @Nullable Property<T> property, String value) {
            if (property == null) {
                return state;
            }
            return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
        }
    }

    public static final class DislocationFocus extends TtFocusBase {
        private static final AspectList COST = new AspectList()
                .add(Aspect.ENTROPY, 50).add(Aspect.ORDER, 50).add(Aspect.EARTH, 10);
        private static final AspectList EXTRA_TILE = new AspectList()
                .add(Aspect.ENTROPY, 200).add(Aspect.ORDER, 200).add(Aspect.EARTH, 40);
        private static final AspectList EXTRA_SPAWNER = new AspectList()
                .add(Aspect.ENTROPY, 950).add(Aspect.ORDER, 950).add(Aspect.EARTH, 490);
        private static final String HELD_TAG = "DislocatedBlock";

        public DislocationFocus() {
            super("focus_dislocation", 0xFFB200);
        }

        private static AspectList extra(BlockEntity blockEntity) {
            if (blockEntity instanceof SpawnerBlockEntity) {
                return EXTRA_SPAWNER.copy();
            }
            return blockEntity != null ? EXTRA_TILE.copy() : new AspectList();
        }

        public static boolean isBlacklisted(Level level, BlockPos pos, BlockState state) {
            return state.isAir() || state.is(Blocks.PISTON_HEAD) || state.is(Blocks.MOVING_PISTON)
                    || state.getDestroySpeed(level, pos) == -1.0F;
        }

        @Nullable
        public static DislocatedBlock held(ItemStack focus) {
            if (focus.isEmpty() || !focus.has(DataComponents.CUSTOM_DATA)) {
                return null;
            }
            CompoundTag custom = focus.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (!custom.contains(HELD_TAG)) {
                return null;
            }
            return DislocatedBlock.load(custom.getCompoundOrEmpty(HELD_TAG));
        }

        private static void setHeld(ItemStack focus, @Nullable DislocatedBlock held) {
            if (held == null) {
                if (focus.has(DataComponents.CUSTOM_DATA)) {
                    CustomData.update(DataComponents.CUSTOM_DATA, focus, tag -> tag.remove(HELD_TAG));
                }
            } else {
                CustomData.update(DataComponents.CUSTOM_DATA, focus, tag -> tag.put(HELD_TAG, held.save()));
            }
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0xFFB200;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return held(focus) == null ? "DISLOCATION" : "DISLOCATION0";
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Override
        public boolean handlesOwnVisCost(ItemStack focus) {
            return true;
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.treasure, FocusUpgradeType.potency};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || !(hit instanceof BlockHitResult blockHit)
                    || !(level instanceof ServerLevel serverLevel)
                    || !(wand.getItem() instanceof IFocusHost host)) {
                return false;
            }
            BlockPos clicked = blockHit.getBlockPos();
            Direction face = blockHit.getDirection();
            if (!player.mayUseItemAt(clicked, face, wand) || !serverLevel.mayInteract(player, clicked)) {
                return false;
            }
            ItemStack focus = host.getFocusStack(wand);
            DislocatedBlock current = held(focus);
            boolean done = current != null
                    ? place(serverLevel, player, wand, focus, current, clicked, face)
                    : pickUp(serverLevel, player, wand, focus, clicked, host);
            if (done) {
                host.setFocus(wand, focus);
            }
            return done;
        }

        private static boolean place(ServerLevel level, Player player, ItemStack wand, ItemStack focus,
                                     DislocatedBlock held, BlockPos clicked, Direction face) {
            BlockPos target = clicked.relative(face);
            BlockState state = held.state();
            if (!level.isInWorldBounds(target) || !level.getBlockState(target).canBeReplaced()
                    || !player.mayUseItemAt(target, face, wand) || !level.mayInteract(player, target)
                    || !state.canSurvive(level, target) || !level.setBlock(target, state, Block.UPDATE_ALL)) {
                return false;
            }
            if (!held.tile().isEmpty()) {
                CompoundTag tag = held.tile().copy();
                tag.putInt("x", target.getX());
                tag.putInt("y", target.getY());
                tag.putInt("z", target.getZ());
                BlockEntity blockEntity = BlockEntity.loadStatic(target, state, tag, level.registryAccess());
                if (blockEntity != null) {
                    level.setBlockEntity(blockEntity);
                    level.sendBlockUpdated(target, state, state, Block.UPDATE_ALL);
                }
            }
            setHeld(focus, null);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.WAND.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
            return true;
        }

        private static boolean pickUp(ServerLevel level, Player player, ItemStack wand, ItemStack focus,
                                      BlockPos pos, IFocusHost host) {
            BlockState state = level.getBlockState(pos);
            if (isBlacklisted(level, pos, state)) {
                return false;
            }
            BlockEntity blockEntity = level.getBlockEntity(pos);
            AspectList total = COST.copy();
            AspectList extra = extra(blockEntity);
            for (Aspect aspect : extra.getAspects()) {
                total.add(aspect, extra.getAmount(aspect));
            }
            if (!host.consumeAllVis(wand, player, total, true, false)) {
                return false;
            }
            host.consumeAllVis(wand, player, total, false, false);
            CompoundTag tile = blockEntity == null ? new CompoundTag()
                    : blockEntity.saveWithFullMetadata(level.registryAccess());
            setHeld(focus, new DislocatedBlock(state, tile));
            if (blockEntity != null) {
                level.removeBlockEntity(pos);
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            state.getSounds(level, pos, player).breakSound().ifPresent(sound ->
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            sound.value(), SoundSource.PLAYERS, 1.0F, 1.0F));
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.WAND.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
            return true;
        }
    }

    public static final class TelekinesisFocus extends TtFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.AIR, 5).add(Aspect.ENTROPY, 5);
        private static final int RANGE = 6;
        private static final double DISTANCE = RANGE - 1;

        public TelekinesisFocus() {
            super("focus_telekinesis", 0x9C00BE);
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0x9C00BE;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "TELEKINESIS";
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Override
        public boolean isVisCostPerTick(ItemStack focus) {
            return true;
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[0];
        }

        private static Vec3 target(Player player) {
            Vec3 target = player.position().add(0.0, player.getBbHeight() / 2.0, 0.0);
            if (!player.isShiftKeyDown()) {
                target = target.add(player.getLookAngle().scale(DISTANCE));
            }
            return target.add(0.0, 0.5, 0.0);
        }

        private static void pull(ItemEntity entity, Vec3 target, float modifier) {
            Vec3 center = entity.position().add(0.0, entity.getBbHeight() / 2.0, 0.0);
            Vec3 difference = target.subtract(center);
            if (difference.length() > 1.0) {
                difference = difference.normalize();
            }
            entity.setDeltaMovement(difference.scale(modifier));
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player)) {
                return false;
            }
            Vec3 target = target(player);
            AABB area = new AABB(target.x - RANGE, target.y - RANGE, target.z - RANGE,
                    target.x + RANGE, target.y + RANGE, target.z + RANGE);
            List<ItemEntity> entities = level.getEntitiesOfClass(ItemEntity.class, area);
            if (entities.isEmpty()) {
                return false;
            }
            for (ItemEntity itemEntity : entities) {
                pull(itemEntity, target, 0.3333F);
                ClientFx.get().sparkle(level, (float) itemEntity.getX(), (float) itemEntity.getY(),
                        (float) itemEntity.getZ(), 0.6F, 0x9C00BE, 0.0F);
            }
            return true;
        }
    }

    public static final class SmeltFocus extends TtFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.FIRE, 45).add(Aspect.ENTROPY, 12);
        private static final double RANGE = 10.0;
        private static final int SOUND_COOLDOWN = 3;
        private static final Map<UUID, State> STATES = new HashMap<>();

        public SmeltFocus() {
            super("focus_smelt", 0xFF0000);
        }

        public static final class State {
            public final BlockPos pos;
            public int progress;

            public State(BlockPos pos, int progress) {
                this.pos = pos;
                this.progress = progress;
            }
        }

        public static void clearState(UUID player) {
            STATES.remove(player);
        }

        @Nullable
        public static BlockState smeltResult(ServerLevel level, BlockState state) {
            Item item = state.getBlock().asItem();
            if (item == Items.AIR) {
                return null;
            }
            net.minecraft.world.item.crafting.SingleRecipeInput container =
                    new net.minecraft.world.item.crafting.SingleRecipeInput(new ItemStack(item));
            var recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, container, level);
            ItemStack result = recipe.map(r -> r.value().assemble(container))
                    .orElse(ItemStack.EMPTY);
            if (result.getItem() instanceof BlockItem blockItem) {
                return blockItem.getBlock().defaultBlockState();
            }
            return null;
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0xFF0000;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "SMELT";
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.treasure, FocusUpgradeType.potency};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int count) {
            if (!(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel)
                    || !(wand.getItem() instanceof IFocusHost host)) {
                return false;
            }
            if (!host.consumeAllVis(wand, player, COST.copy(), true, false)) {
                return false;
            }
            HitResult rawHit = player.pick(RANGE, 1.0F, false);
            if (!(rawHit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
                return false;
            }
            BlockPos pos = blockHit.getBlockPos();
            BlockState current = serverLevel.getBlockState(pos);
            BlockState result = smeltResult(serverLevel, current);
            if (result == null || result == current || serverLevel.getBlockEntity(pos) != null) {
                return false;
            }
            State data = STATES.get(player.getUUID());
            boolean decremented = false;
            if (data != null && data.pos.equals(pos)) {
                data.progress--;
                decremented = true;
                if (data.progress <= 0) {
                    if (serverLevel.mayInteract(player, pos)) {
                        serverLevel.setBlock(pos, result, Block.UPDATE_ALL);
                    }
                    STATES.remove(player.getUUID());
                    decremented = false;
                    serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.6F, 1.0F);
                    serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.0F);
                }
            }
            if (!decremented) {
                STATES.put(player.getUUID(), new State(pos.immutable(),
                        20 - Math.min(3, host.getFocusPotency(wand)) * 5));
            } else if (count % SOUND_COOLDOWN == 0) {
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.2F, 1.0F);
            }
            ClientFx.get().sparkle(level, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F,
                    1.0F, 0xFF4400, 0.0F);
            return true;
        }
    }

    public static final class HealFocus extends TtFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.EARTH, 45).add(Aspect.WATER, 45);
        private static final Map<String, Integer> PROGRESS = new HashMap<>();

        public HealFocus() {
            super("focus_heal", 0xFD00D6);
        }

        private static String key(Player player) {
            return (player.level().isClientSide() ? "R" : "S") + player.getUUID();
        }

        public static void reset(Player player) {
            PROGRESS.remove(key(player));
        }

        public static int threshold(int potency) {
            return 30 - potency * 10 / 3;
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0xFD00D6;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "HEAL";
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.treasure, FocusUpgradeType.potency};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || !player.wasHurtRecently()
                    || !(wand.getItem() instanceof IFocusHost host)) {
                return false;
            }
            int potency = host.getFocusPotency(wand);
            String progressKey = key(player);
            int progress = PROGRESS.getOrDefault(progressKey, 0) + 1;
            PROGRESS.put(progressKey, progress);
            ClientFx.get().sparkle(level,
                    (float) (player.getX() + level.getRandom().nextFloat() - 0.5F),
                    (float) (player.getY() + level.getRandom().nextFloat()),
                    (float) (player.getZ() + level.getRandom().nextFloat() - 0.5F),
                    1.0F, 0xFD00D6, 0.1F);
            if (progress < threshold(potency)) {
                return false;
            }
            PROGRESS.put(progressKey, 0);
            if (level instanceof ServerLevel serverLevel
                    && host.consumeAllVis(wand, player, COST.copy(), true, false)) {
                player.heal(1.0F);
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.WAND.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
            }
            return false;
        }
    }

    public static final class EnderChestFocus extends TtFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.ENTROPY, 100).add(Aspect.ORDER, 100);

        public EnderChestFocus() {
            super("focus_ender_chest", 0x132223);
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0x132223;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "ENDERCHEST";
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof ServerPlayer serverPlayer) || level.isClientSide()) {
                return false;
            }
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, menuPlayer) -> ChestMenu.threeRows(containerId, inventory,
                            menuPlayer.getEnderChestInventory()),
                    Component.translatable("container.enderchest")));
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
            return true;
        }
    }

    public static final class DeflectFocus extends TtFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.ORDER, 8).add(Aspect.AIR, 4);

        public DeflectFocus() {
            super("focus_deflect", 0xFFFFFF);
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0xFFFFFF;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "DEFLECT";
        }

        @Override
        public boolean isVisCostPerTick(ItemStack focus) {
            return true;
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            float modifier = getUpgradeLevel(focus, FocusUpgradeType.frugal) * 0.10F;
            AspectList cost = COST.copy();
            for (Aspect aspect : COST.getAspects()) {
                cost.remove(aspect, Math.round(cost.getAmount(aspect) * modifier));
            }
            return cost;
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.frugal};
        }

        public static boolean isDeflectable(Projectile projectile) {
            return !(projectile instanceof ThrownExperienceBottle)
                    && (projectile instanceof AbstractArrow || projectile instanceof ThrowableProjectile);
        }

        public static List<Projectile> findProjectiles(Player player) {
            double x = player.getX();
            double y = player.getEyeY();
            double z = player.getZ();
            AABB area = new AABB(x - 4, y - 4, z - 4, x + 3, y + 3, z + 3);
            return player.level().getEntitiesOfClass(Projectile.class, area,
                    projectile -> isDeflectable(projectile) && projectile.getOwner() != player);
        }

        public static void protect(Player player) {
            Level level = player.level();
            Vec3 origin = new Vec3(player.getX(), player.getEyeY(), player.getZ());
            for (Projectile projectile : findProjectiles(player)) {
                if (level.isClientSide()) {
                    ClientFx.get().sparkle(level, (float) projectile.getX(), (float) projectile.getY(),
                            (float) projectile.getZ(), 1.0F, 0xFFFFFF, 0.0F);
                    continue;
                }
                Vec3 motion = projectile.getDeltaMovement();
                if (motion.lengthSqr() < 1.0E-7) {
                    continue;
                }
                Vec3 shift = motion.normalize().scale(projectile.position().distanceTo(origin) * 2);
                projectile.setPos(projectile.position().add(shift));
            }
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || findProjectiles(player).isEmpty()) {
                return false;
            }
            protect(player);
            return true;
        }
    }

    public static final class XpDrainFocus extends TtFocusBase {
        public static final int XP_USE = 15;
        public static final int VIS_PER_TICK = 500;

        private static IntSupplier ticks = () -> 0;
        private static boolean clientTicks;

        private int lastGiven;

        public XpDrainFocus() {
            super("focus_xp_drain", 0xFFFFFF, Rarity.EPIC);
        }

        public static void useClientTicks(IntSupplier source) {
            ticks = source;
            clientTicks = true;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "XPDRAIN";
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return clientTicks ? Mth.hsvToRgb((ticks.getAsInt() * 2 % 360) / 360.0F, 1.0F, 1.0F) : 0xFFFFFF;
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return new AspectList();
        }

        
        @Override
        public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                    java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            tooltip.accept(Component.translatable("item.Focus.cost2"));
            tooltip.accept(Component.literal(" §a")
                    .append(Component.translatable("arcaneresearch.misc.experience"))
                    .append("§r x " + XP_USE));
        }

        @Override
        public boolean isVisCostPerTick(ItemStack focus) {
            return true;
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.frugal};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || player.level().isClientSide()
                    || !(level instanceof ServerLevel) || !(wand.getItem() instanceof IFocusHost host)) {
                return true;
            }
            List<Aspect> primals = new ArrayList<>(Aspect.getPrimalAspects());
            int max = host.getMaxVis(wand);
            Aspect aspectToAdd = null;
            int takes = 0;
            while (aspectToAdd == null && takes < 7) {
                lastGiven = lastGiven >= primals.size() - 1 ? 0 : lastGiven + 1;
                Aspect aspect = primals.get(lastGiven);
                if (host.getVis(wand, aspect) < max) {
                    aspectToAdd = aspect;
                }
                takes++;
            }
            if (aspectToAdd != null && player.totalExperience >= XP_USE) {
                player.giveExperiencePoints(-XP_USE);
                host.addVis(wand, aspectToAdd,
                        Math.min(max, host.getVis(wand, aspectToAdd) + VIS_PER_TICK), false);
            }
            return true;
        }
    }
}
