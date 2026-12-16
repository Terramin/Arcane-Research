package arcaneresearch.common.items.consumables;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;





@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class BathSaltsEvents {

    private BathSaltsEvents() {
    }






    @SubscribeEvent
    public static void onItemExpire(ItemExpireEvent event) {
        ItemEntity itemEntity = event.getEntity();
        ItemStack stack = itemEntity.getItem();
        if (!stack.is(ModItems.BATH_SALTS.get())) {
            return;
        }
        BlockPos pos = itemEntity.blockPosition();
        BlockState state = itemEntity.level().getBlockState(pos);
        if (state.is(Blocks.WATER) && state.getFluidState().isSource()) {
            itemEntity.level().setBlock(pos, ModBlocks.PURIFYING_FLUID.get().defaultBlockState(), 3);
        }
    }
}
