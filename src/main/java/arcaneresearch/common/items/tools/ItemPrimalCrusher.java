package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IWarpingGear;
import arcaneresearch.init.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemPrimalCrusher extends Item implements IWarpingGear {

    public static final ToolMaterial PRIMAL_VOID_TIER = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 500, 8.0F, 4.0F, 20, ItemTags.NETHERITE_TOOL_MATERIALS);

    public ItemPrimalCrusher() {

        super(RegistrationId.item(new Item.Properties()).stacksTo(1)
                .tool(PRIMAL_VOID_TIER, BlockTags.MINEABLE_WITH_PICKAXE, 3.5F, -2.8F, 0.0F)
                .repairable(ModItems.VOID_METAL_INGOT.get()));
    }

    @Override
    public boolean isCorrectToolForDrops(@NotNull ItemStack stack, BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.FLOWERS) || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.CROPS)
                || state.is(BlockTags.REPLACEABLE_BY_TREES)) {
            return false;
        }
        // 1.20.1 used TierSortingRegistry with level 5, so every block the tier
        // could harvest dropped, not only pickaxe-tagged ones (e.g. shovel blocks).
        return !state.is(PRIMAL_VOID_TIER.incorrectBlocksForDrops());
    }

    @Override
    public float getDestroySpeed(@NotNull ItemStack stack, BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return PRIMAL_VOID_TIER.speed();
        }
        return super.getDestroySpeed(stack, state);
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.VOID_METAL_INGOT.get());
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull ServerLevel level, @NotNull Entity entity,
                              @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (stack.isDamaged() && entity.tickCount % 20 == 0 && entity instanceof LivingEntity) {
            stack.setDamageValue(stack.getDamageValue() - 1);
        }
    }

    @Override
    public int getWarp(ItemStack stack, Player player) {
        return 2;
    }
}
