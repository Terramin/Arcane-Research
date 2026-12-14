package arcaneresearch.common.items;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import arcaneresearch.common.blocks.misc.BlockLiquidAspect;
import arcaneresearch.common.lib.liquid.LiquidAspectHelper;
import arcaneresearch.common.lib.liquid.LiquidAspectRules;
import arcaneresearch.common.lib.utils.CreativeHelper;
import arcaneresearch.common.lib.liquid.LiquidAspectState;
import arcaneresearch.common.tiles.essentia.TileJarFillable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import javax.annotation.Nullable;
import java.util.List;

/**
 * Bucket carrying up to {@link LiquidAspectRules#BUCKET_CAPACITY} aspects of a
 * single type.
 *
 * <p>The aspect tag and the amount are stored in NBT. Interactions follow one
 * rule set:</p>
 * <ul>
 *     <li>Clicking a liquid aspect block with a plain click tries to fill the
 *     bucket first; Shift reverses the priority and tries to empty it first.
 *     If the preferred direction has no room, the other one is used.</li>
 *     <li>Clicking a non-liquid block empties the bucket into the world.</li>
 *     <li>A bucket that becomes empty turns back into the vanilla bucket.</li>
 * </ul>
 *
 * <p>The matching vanilla empty bucket is handled by
 * {@link BlockLiquidAspect#pickupBlock}; this item only needs to exist while it
 * contains at least one aspect.</p>
 */
public class ItemLiquidAspectBucket extends Item implements IEssentiaContainerItem {

    public static final String TAG_ASPECT = "Aspect";
    public static final String TAG_AMOUNT = "Amount";

    public ItemLiquidAspectBucket() {
        super(new Properties().stacksTo(1));
    }

    /** @return the stored aspect, or null when the bucket is empty */
    @Nullable
    public static Aspect getAspect(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? null : Aspect.getAspect(tag.getString(TAG_ASPECT));
    }

    /** @return the stored amount, clamped to the bucket capacity */
    public static int getAmount(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return 0;
        }
        return Math.max(0, Math.min(LiquidAspectRules.BUCKET_CAPACITY, tag.getInt(TAG_AMOUNT)));
    }

    /**
     * Exposes the bucket content as a standard essentia list so shared
     * jar/phial tooltip code can render the coloured aspect name.
     */
    @Nullable
    @Override
    public AspectList getAspects(ItemStack stack) {
        Aspect aspect = getAspect(stack);
        int amount = getAmount(stack);
        return aspect == null || amount <= 0 ? null : new AspectList().add(aspect, amount);
    }

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        if (aspects == null || aspects.size() == 0) {
            setContent(stack, null, 0);
            return;
        }
        Aspect aspect = aspects.getAspects()[0];
        setContent(stack, aspect, aspects.getAmount(aspect));
    }

    @Override
    public boolean ignoreContainedAspects() {
        return false;
    }

    /**
     * Stores aspect and amount in the stack NBT. A null aspect or a
     * non-positive amount clears the content.
     */
    public static void setContent(ItemStack stack, @Nullable Aspect aspect, int amount) {
        int clamped = Math.max(0, Math.min(LiquidAspectRules.BUCKET_CAPACITY, amount));
        if (aspect == null || clamped <= 0) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(TAG_ASPECT);
                tag.remove(TAG_AMOUNT);
                if (tag.isEmpty()) {
                    stack.setTag(null);
                }
            }
            return;
        }
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(TAG_ASPECT, aspect.getTag());
        tag.putInt(TAG_AMOUNT, clamped);
    }

    /**
     * Applies the remaining content after pouring. In creative the bucket
     * keeps its content, like a vanilla bucket in creative mode.
     */
    private static void consumeContent(UseOnContext context, ItemStack stack, Aspect aspect, int amount) {
        if (!CreativeHelper.consumesItems(context.getPlayer())) {
            return;
        }
        finishUse(context, stack, aspect, amount);
    }

    /**
     * Stores the remaining content after a use. An emptied bucket turns back
     * into the vanilla bucket instead of keeping an empty custom item.
     */
    private static void finishUse(UseOnContext context, ItemStack stack, Aspect aspect, int amount) {
        if (amount > 0) {
            setContent(stack, aspect, amount);
            return;
        }
        Player player = context.getPlayer();
        if (player != null) {
            player.setItemInHand(context.getHand(), new ItemStack(Items.BUCKET));
        } else {
            stack.setCount(0);
        }
    }


    /** Stack with the given aspect and amount, used by the creative tab. */
    public static ItemStack createStack(Aspect aspect, int amount) {
        ItemStack stack = new ItemStack(arcaneresearch.init.ModFluids.LIQUID_ASPECT_BUCKET.get());
        setContent(stack, aspect, amount);
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (getAmount(context.getItemInHand()) <= 0) {
            // An aspect-less custom bucket is not a valid container: turn it
            // back into the ordinary bucket instead of inventing an aspect.
            if (!context.getLevel().isClientSide && context.getPlayer() != null) {
                context.getPlayer().setItemInHand(context.getHand(), new ItemStack(Items.BUCKET));
            }
            return InteractionResult.SUCCESS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.getBlockEntity(pos) instanceof TileJarFillable jar) {
            return transferWithJar(context, pos, jar);
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BlockLiquidAspect) {
            return transferWithBlock(context, pos, state);
        }
        return pourIntoWorld(context, pos, state);
    }

    /**
     * Moves aspects between the bucket and an essentia jar. Plain click fills
     * the bucket from the jar, Shift pours the bucket into the jar.
     */
    private InteractionResult transferWithJar(UseOnContext context, BlockPos pos, TileJarFillable jar) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player != null && !level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }
        Aspect jarAspect = jar.getAspect();
        int jarAmount = jar.getAmount();
        int bucketAmount = getAmount(stack);
        Aspect bucketAspect = getAspect(stack);
        if (wantsPour(player, bucketAmount)) {
            if (bucketAmount <= 0 || bucketAspect == null || !jar.doesContainerAccept(bucketAspect)) {
                return InteractionResult.PASS;
            }
            int toPour = Math.min(bucketAmount, jar.getCapacity() - jarAmount);
            if (toPour <= 0) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                int leftover = jar.addToContainer(bucketAspect, toPour);
                int filled = toPour - leftover;
                if (filled <= 0) {
                    return InteractionResult.PASS;
                }
                consumeContent(context, stack, bucketAspect, bucketAmount - filled);
                jar.markDirtyAndSync();
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 0.5f);
            }
            return InteractionResult.SUCCESS;
        }
        if (jarAspect == null || jarAmount <= 0) {
            return InteractionResult.PASS;
        }
        if (bucketAmount > 0 && !jarAspect.equals(bucketAspect)) {
            return InteractionResult.PASS;
        }
        int toCollect = Math.min(jarAmount, LiquidAspectRules.BUCKET_CAPACITY - bucketAmount);
        if (toCollect <= 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && jar.takeFromContainer(jarAspect, toCollect)) {
            setContent(stack, jarAspect, bucketAmount + toCollect);
            jar.markDirtyAndSync();
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 0.5f);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * The liquid block has no selection outline, so clicking it never produces
     * a block hit. Ray trace the fluid itself instead, like a vanilla bucket.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (getAmount(stack) <= 0) {
            if (!level.isClientSide) {
                player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            }
            return InteractionResultHolder.success(stack);
        }
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        UseOnContext context = new UseOnContext(player, hand, hit);
        InteractionResult result = state.getBlock() instanceof BlockLiquidAspect
                ? transferWithBlock(context, pos, state)
                : pourIntoWorld(context, pos, state);
        return new InteractionResultHolder<>(result, player.getItemInHand(hand));
    }

    private InteractionResult transferWithBlock(UseOnContext context, BlockPos pos, BlockState state) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player != null && !level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }
        Aspect blockAspect = LiquidAspectHelper.getAspect(level, pos);
        if (blockAspect == null) {
            return InteractionResult.PASS;
        }
        int bucketAmount = getAmount(stack);
        Aspect bucketAspect = getAspect(stack);
        if (bucketAmount > 0 && !blockAspect.equals(bucketAspect)) {
            return InteractionResult.PASS;
        }
        int blockAmount = LiquidAspectState.getAmount(state);
        if (wantsPour(player, bucketAmount)) {
            int toPour = LiquidAspectRules.amountToPour(bucketAmount, blockAmount);
            if (toPour <= 0) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                int filled = LiquidAspectHelper.fill(level, pos, state, bucketAspect, toPour);
                consumeContent(context, stack, bucketAspect, bucketAmount - filled);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 0.5f);
            }
            return InteractionResult.SUCCESS;
        }
        int toCollect = LiquidAspectRules.amountToCollect(bucketAmount, blockAmount);
        if (toCollect <= 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int taken = LiquidAspectHelper.drain(level, pos, state, toCollect);
            setContent(stack, blockAspect, bucketAmount + taken);
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 0.5f);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Shift always empties the bucket. A plain click empties it only when it
     * is full; otherwise the click tries to fill it.
     */
    private static boolean wantsPour(@Nullable Player player, int bucketAmount) {
        return (player != null && player.isShiftKeyDown())
                || bucketAmount >= LiquidAspectRules.BUCKET_CAPACITY;
    }

    private InteractionResult pourIntoWorld(UseOnContext context, BlockPos pos, BlockState clicked) {
        ItemStack stack = context.getItemInHand();
        int bucketAmount = getAmount(stack);
        Aspect aspect = getAspect(stack);
        if (bucketAmount <= 0 || aspect == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!wantsPour(player, bucketAmount)) {
            return InteractionResult.PASS;
        }
        BlockPos placePos = clicked.canBeReplaced() ? pos : pos.relative(context.getClickedFace());
        BlockState target = level.getBlockState(placePos);
        if (target.getBlock() instanceof BlockLiquidAspect) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            int filled = LiquidAspectHelper.fill(level, placePos, target, aspect, bucketAmount);
            if (filled <= 0) {
                return InteractionResult.PASS;
            }
            consumeContent(context, stack, aspect, bucketAmount - filled);
            level.playSound(null, placePos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 0.5f);
            return InteractionResult.SUCCESS;
        }
        if (!target.canBeReplaced()) {
            return InteractionResult.PASS;
        }
        if (player != null && (!level.mayInteract(player, placePos)
                || !player.mayUseItemAt(placePos, context.getClickedFace(), stack))) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            int placed = Math.min(LiquidAspectRules.BLOCK_CAPACITY, bucketAmount);
            LiquidAspectHelper.place(level, placePos, aspect, placed);
            consumeContent(context, stack, aspect, bucketAmount - placed);
            level.playSound(null, placePos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 0.5f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getAmount(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getAmount(stack) / LiquidAspectRules.BUCKET_CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        Aspect aspect = getAspect(stack);
        return aspect == null ? 0xFFFFFF : aspect.getColor();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        Aspect aspect = getAspect(stack);
        if (aspect == null) {
            tooltip.add(Component.translatable("tooltip.arcaneresearch.liquid_aspect_bucket.empty"));
        } else {
            tooltip.add(Component.translatable("tooltip.arcaneresearch.liquid_aspect_bucket",
                    getAmount(stack), LiquidAspectRules.BUCKET_CAPACITY)
                    .withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        }
    }
}
