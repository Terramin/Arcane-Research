package arcaneresearch.common.items.tools;

import arcaneresearch.common.items.tools.ToolHandler;

import arcaneresearch.Arcaneresearch;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

/** Ported from AwakenedToolsFeature/ToolHandler: awakened Ichorium tools with 3 modes. */
public final class AwakenedTools {
    public static final ResourceLocation PICKAXE = id("awakened_ichorium_pickaxe");
    public static final ResourceLocation SHOVEL = id("awakened_ichorium_shovel");
    public static final ResourceLocation AXE = id("awakened_ichorium_axe");
    public static final ResourceLocation SWORD = id("awakened_ichorium_sword");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");
    private AwakenedTools() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static Item.Properties properties() {
        return new Item.Properties().rarity(Rarity.EPIC);
    }

    public static int getMode(ItemStack stack) {
        return ToolHandler.getMode(stack);
    }

    private static void changeMode(ItemStack stack) {
        ToolHandler.changeMode(stack);
    }

    private static boolean mine(ItemStack stack, Level level, BlockState state, BlockPos pos,
                                LivingEntity owner, boolean superResult) {
        if (owner instanceof Player player) {
            ToolHandler.mineBlock(stack, level, state, pos, player);
        }
        return superResult;
    }

    private static InteractionResult useOnTool(UseOnContext context, InteractionResult fallback) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            changeMode(player.getItemInHand(context.getHand()));
            return InteractionResult.SUCCESS;
        }
        return fallback;
    }

    private static InteractionResultHolder<ItemStack> useTool(InteractionResultHolder<ItemStack> fallback,
                                                              Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return fallback;
        }
        ItemStack stack = player.getItemInHand(hand);
        changeMode(stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void addModeTooltip(List<Component> tooltip, String kind, ItemStack stack) {
        tooltip.add(Component.translatable("arcaneresearch.misc.mode." + kind + "." + getMode(stack)));
    }

    public static void register(net.minecraftforge.registries.DeferredRegister<Item> items) {
        items.register(PICKAXE.getPath(), Pickaxe::new);
        items.register(SHOVEL.getPath(), Shovel::new);
        items.register(AXE.getPath(), Axe::new);
        items.register(SWORD.getPath(), Sword::new);
    }

    public static final class Pickaxe extends PickaxeItem {
        public Pickaxe() {
            super(IchorGear.ICHOR_TOOL, 2, -2.8F, properties());
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return useTool(super.use(level, player, hand), level, player, hand);
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos,
                                 LivingEntity owner) {
            return mine(stack, level, state, pos, owner, super.mineBlock(stack, level, state, pos, owner));
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            return useOnTool(context, super.useOn(context));
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                    TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            addModeTooltip(tooltip, "pick", stack);
        }
    }

    public static final class Shovel extends ShovelItem {
        public Shovel() {
            super(IchorGear.ICHOR_TOOL, 1, -3.0F, properties());
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return useTool(super.use(level, player, hand), level, player, hand);
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos,
                                 LivingEntity owner) {
            return mine(stack, level, state, pos, owner, super.mineBlock(stack, level, state, pos, owner));
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            return useOnTool(context, super.useOn(context));
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                    TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            addModeTooltip(tooltip, "shovel", stack);
        }
    }

    public static final class Axe extends AxeItem {
        public Axe() {
            super(IchorGear.ICHOR_TOOL, 3.0F, -3.0F, properties());
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return useTool(super.use(level, player, hand), level, player, hand);
        }

        @Override
        public float getDestroySpeed(ItemStack stack, BlockState state) {
            float base = super.getDestroySpeed(stack, state);
            if (state.is(BlockTags.LEAVES) || state.is(Blocks.COBWEB)
                    || state.getBlock() instanceof VineBlock) {
                return Math.max(base, 15.0F);
            }
            if (state.is(BlockTags.WOOL)) {
                return Math.max(base, 5.0F);
            }
            return base;
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos,
                                 LivingEntity owner) {
            return mine(stack, level, state, pos, owner, super.mineBlock(stack, level, state, pos, owner));
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            return useOnTool(context, super.useOn(context));
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                    TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            addModeTooltip(tooltip, "axe", stack);
        }
    }

    public static final class Sword extends SwordItem {
        public Sword() {
            super(IchorGear.ICHOR_TOOL, 4, -2.4F, properties());
        }

        @Override
        public boolean canBeDepleted() {
            return false;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return useTool(super.use(level, player, hand), level, player, hand);
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                    TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            addModeTooltip(tooltip, "sword", stack);
        }
    }
}
