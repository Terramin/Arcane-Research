package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.function.Consumer;

 
public final class AwakenedTools {
    public static final Identifier PICKAXE = id("awakened_ichorium_pickaxe");
    public static final Identifier SHOVEL = id("awakened_ichorium_shovel");
    public static final Identifier AXE = id("awakened_ichorium_axe");
    public static final Identifier SWORD = id("awakened_ichorium_sword");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");
    private AwakenedTools() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static Item.Properties properties() {
        return RegistrationId.item(new Item.Properties()).rarity(Rarity.EPIC)
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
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

    private static InteractionResult useTool(InteractionResult fallback,
                                                              Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return fallback;
        }
        ItemStack stack = player.getItemInHand(hand);
        changeMode(stack);
        return InteractionResult.SUCCESS;
    }

    private static void addModeTooltip(Consumer<Component> tooltip, String kind, ItemStack stack) {
        tooltip.accept(Component.translatable("arcaneresearch.misc.mode." + kind + "." + getMode(stack)));
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, PICKAXE.getPath(), Pickaxe::new);
        RegistrationId.register(items, SHOVEL.getPath(), Shovel::new);
        RegistrationId.register(items, AXE.getPath(), Axe::new);
        RegistrationId.register(items, SWORD.getPath(), Sword::new);
    }

    public static final class Pickaxe extends Item {
        public Pickaxe() {
            super(properties().pickaxe(IchorGear.ICHOR_TOOL, 2.0F, -2.8F));
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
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
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                    Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            addModeTooltip(tooltip, "pick", stack);
        }
    }

    public static final class Shovel extends Item {
        public Shovel() {
            super(properties().shovel(IchorGear.ICHOR_TOOL, 1.0F, -3.0F));
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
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
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                    Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            addModeTooltip(tooltip, "shovel", stack);
        }
    }

    public static final class Axe extends Item {
        public Axe() {
            super(properties().axe(IchorGear.ICHOR_TOOL, 3.0F, -3.0F));
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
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
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                    Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            addModeTooltip(tooltip, "axe", stack);
        }
    }

    public static final class Sword extends Item {
        public Sword() {
            super(properties().sword(IchorGear.ICHOR_TOOL, 4.0F, -2.4F));
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            return useTool(super.use(level, player, hand), level, player, hand);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                    Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            addModeTooltip(tooltip, "sword", stack);
        }
    }
}
