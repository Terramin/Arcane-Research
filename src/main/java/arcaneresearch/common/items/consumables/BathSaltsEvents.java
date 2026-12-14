package arcaneresearch.common.items.consumables;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.item.ItemExpireEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * События соли для ванны: когда выпавший предмет исчезает в воде, вода
 * превращается в очищающую жидкость.
 */
@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BathSaltsEvents {

    private BathSaltsEvents() {
    }

    /**
     * Обрабатывает исчезновение предмета-соли в воде.
     *
     * @param event событие истечения времени жизни предмета
     */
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
