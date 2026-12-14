package arcaneresearch.common.items.consumables;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.blocks.misc.BlockLiquidAspect;
import arcaneresearch.common.items.ItemEssentiaContainer;
import arcaneresearch.common.lib.liquid.LiquidAspectHelper;
import arcaneresearch.common.lib.liquid.LiquidAspectRules;
import arcaneresearch.common.lib.liquid.LiquidAspectState;
import arcaneresearch.common.lib.utils.CreativeHelper;
import arcaneresearch.common.tiles.essentia.TileAlembic;
import arcaneresearch.common.tiles.essentia.TileJarFillable;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

/**
 * Essentia phial.
 *
 * <p>A phial stores up to {@link #PHIAL_CAPACITY} aspects of one type. Empty
 * and filled phials use the same class: the content lives in the stack's
 * {@link AspectList}, so there is no separate "filled" flag that could get out
 * of sync with the NBT.</p>
 *
 * <p>Interactions:</p>
 * <ul>
 *     <li>an empty phial fills from an alembic, an essentia jar or a liquid
 *     aspect block;</li>
 *     <li>a filled phial pours back into a jar or a liquid aspect block of the
 *     same aspect;</li>
 *     <li>only one phial of a stack is consumed, the result is returned to the
 *     inventory (or dropped when the inventory is full).</li>
 * </ul>
 */
public class ItemPhial extends ItemEssentiaContainer {

    /** Maximum aspects one phial can hold. */
    public static final int PHIAL_CAPACITY = 10;

    public ItemPhial() {
        super(new Properties().stacksTo(64), PHIAL_CAPACITY);
    }

    /**
     * Creates a filled phial stack.
     *
     * @param aspect aspect to store
     * @param amount amount to store, clamped to 1..{@link #PHIAL_CAPACITY}
     * @return the filled stack, or an empty stack for invalid input
     */
    public static ItemStack makePhial(Aspect aspect, int amount) {
        int clamped = Math.max(0, Math.min(PHIAL_CAPACITY, amount));
        if (aspect == null || clamped <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(ModItems.PHIAL_FILLED.get());
        if (!(stack.getItem() instanceof ItemPhial phial)) {
            return ItemStack.EMPTY;
        }
        phial.setAspects(stack, new AspectList().add(aspect, clamped));
        return stack;
    }

    /** @return a phial filled to capacity with the given aspect */
    public static ItemStack makeFilledPhial(Aspect aspect) {
        return makePhial(aspect, PHIAL_CAPACITY);
    }

    private static InteractionResult result(Level level) {
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        Aspect aspect = getAspect(stack);
        if (aspect != null) {
            return Component.translatable("item.arcaneresearch.phial_filled", aspect.getName());
        }
        // A filled item id without NBT (or any phial without content) is
        // displayed as an empty phial instead of the "%s Essentia" template.
        return Component.translatable("item.arcaneresearch.phial_empty");
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(context.getHand());
        if (isEmpty(held)) {
            if (fillFromBlock(level, pos, player, held)) {
                return result(level);
            }
        } else if (pourIntoJar(level, pos, player, held)) {
            return result(level);
        }
        return InteractionResult.PASS;
    }

    /**
     * Fills an empty phial from an alembic or a jar under the clicked
     * position.
     *
     * @return true when the interaction is valid (also on the client)
     */
    private static boolean fillFromBlock(Level level, BlockPos pos, Player player, ItemStack held) {
        if (level.getBlockEntity(pos) instanceof TileAlembic alembic) {
            Aspect aspect = alembic.aspect;
            int amount = Math.min(PHIAL_CAPACITY, alembic.amount);
            if (aspect == null || amount <= 0) {
                return false;
            }
            if (level.isClientSide) {
                return true;
            }
            if (alembic.takeFromContainer(aspect, amount)) {
                CreativeHelper.replaceOne(player, held, makePhial(aspect, amount));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.25f, 1.0f);
                return true;
            }
            return false;
        }
        if (level.getBlockEntity(pos) instanceof TileJarFillable jar) {
            Aspect aspect = jar.getAspect();
            int amount = Math.min(PHIAL_CAPACITY, jar.getAmount());
            if (aspect == null || amount <= 0) {
                return false;
            }
            if (level.isClientSide) {
                return true;
            }
            if (jar.takeFromContainer(aspect, amount)) {
                CreativeHelper.replaceOne(player, held, makePhial(aspect, amount));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.25f, 1.0f);
                return true;
            }
            return false;
        }
        return false;
    }

    /**
     * Pours a filled phial into a jar, handling partial transfers.
     *
     * <p>Exactly one result stack is produced: a phial containing the
     * remainder when the jar accepted only part of the content, or an empty
     * phial when everything was accepted. A partial transfer never creates a
     * separate empty phial.</p>
     *
     * @return true when the interaction is valid (also on the client)
     */
    private static boolean pourIntoJar(Level level, BlockPos pos, Player player, ItemStack held) {
        if (!(held.getItem() instanceof ItemPhial phial)
                || !(level.getBlockEntity(pos) instanceof TileJarFillable jar)) {
            return false;
        }
        Aspect aspect = phial.getAspect(held);
        int phialAmount = Math.min(PHIAL_CAPACITY, phial.getAmount(held));
        if (aspect == null || phialAmount <= 0 || !jar.doesContainerAccept(aspect)) {
            return false;
        }
        int room = jar.getCapacity() - jar.getAmount();
        int toMove = Math.min(phialAmount, room);
        if (toMove <= 0) {
            return false;
        }
        if (!level.isClientSide) {
            int leftover = jar.addToContainer(aspect, toMove);
            int moved = toMove - leftover;
            if (moved > 0) {
                int remaining = phialAmount - moved;
                ItemStack result = remaining > 0
                        ? makePhial(aspect, remaining)
                        : new ItemStack(ModItems.PHIAL_EMPTY.get());
                CreativeHelper.replaceOne(player, held, result);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.25f, 1.0f);
            }
        }
        return true;
    }

    /**
     * Fills or empties a phial on a liquid aspect block. The liquid has no
     * selection outline, so the fluid itself is ray traced.
     */
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player,
                                                          @NotNull InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(held);
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockLiquidAspect)) {
            return InteractionResultHolder.pass(held);
        }
        boolean handled = isEmpty(held)
                ? fillFromLiquid(level, pos, state, player, held)
                : pourIntoLiquid(level, pos, state, player, held);
        return handled
                ? InteractionResultHolder.success(held)
                : InteractionResultHolder.pass(held);
    }

    private static boolean fillFromLiquid(Level level, BlockPos pos, BlockState state,
                                          Player player, ItemStack held) {
        Aspect aspect = LiquidAspectState.getAspect(state);
        int available = LiquidAspectState.getAmount(state);
        int toTake = Math.min(PHIAL_CAPACITY, available);
        if (aspect == null || toTake <= 0) {
            return false;
        }
        if (!level.isClientSide) {
            int taken = LiquidAspectHelper.drain(level, pos, state, toTake);
            ItemStack filled = makePhial(aspect, taken);
            if (filled.isEmpty()) {
                return false;
            }
            CreativeHelper.replaceOne(player, held, filled);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.25f, 1.0f);
        }
        return true;
    }

    private static boolean pourIntoLiquid(Level level, BlockPos pos, BlockState state,
                                          Player player, ItemStack held) {
        if (!(held.getItem() instanceof ItemPhial phial)) {
            return false;
        }
        Aspect aspect = phial.getAspect(held);
        int phialAmount = Math.min(PHIAL_CAPACITY, phial.getAmount(held));
        Aspect blockAspect = LiquidAspectState.getAspect(state);
        if (aspect == null || phialAmount <= 0 || blockAspect == null || !blockAspect.equals(aspect)) {
            return false;
        }
        int blockAmount = LiquidAspectState.getAmount(state);
        int toPour = Math.min(phialAmount, LiquidAspectRules.BLOCK_CAPACITY - blockAmount);
        if (toPour <= 0) {
            return false;
        }
        if (!level.isClientSide) {
            int filled = LiquidAspectHelper.fill(level, pos, state, aspect, toPour);
            if (filled <= 0) {
                return false;
            }
            int remaining = phialAmount - filled;
            ItemStack result = remaining > 0
                    ? makePhial(aspect, remaining)
                    : new ItemStack(ModItems.PHIAL_EMPTY.get());
            CreativeHelper.replaceOne(player, held, result);
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.25f, 1.0f);
        }
        return true;
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, net.minecraft.world.level.LevelReader level,
                                      BlockPos pos, Player player) {
        return true;
    }
}
