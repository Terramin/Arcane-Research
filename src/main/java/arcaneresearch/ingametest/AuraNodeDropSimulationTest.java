package arcaneresearch.ingametest;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.tiles.aura.AuraNodeTile;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public final class AuraNodeDropSimulationTest {

    private AuraNodeDropSimulationTest() {
    }

    public static void knotDropsEachAspectOnce(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(pos, ModBlocks.WARPWOOD_LOG_KNOT.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(pos) instanceof AuraNodeTile node)) {
            helper.fail("No aura node block entity at " + pos);
            return;
        }
        AspectList aspects = new AspectList();
        aspects.add(Aspect.AIR, 25);
        aspects.add(Aspect.FIRE, 3);
        node.setAspects(aspects);
        level.removeBlock(pos, false);
        int dropped = 0;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0D))) {
            ItemStack stack = entity.getItem();
            if (stack.is(ModItems.WISP_ESSENCE.get())) {
                dropped += stack.getCount();
            }
        }
        if (dropped != 3) {
            helper.fail("Expected 3 wisp essence from 25 vis and none from 3 vis, got " + dropped);
            return;
        }
        helper.succeed();
    }
}
