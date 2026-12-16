package arcaneresearch.ingametest;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.blocks.aura.BlockVisRelay;
import arcaneresearch.common.lib.aura.VisNetHandler;
import arcaneresearch.common.tiles.aura.TileNodeEnergized;
import arcaneresearch.common.tiles.aura.VisRelayTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

 





public final class VisRelaySimulationTest {

    private VisRelaySimulationTest() {
    }

    public static void relaySeesNodeThroughTransducer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos nodePos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos transducerPos = nodePos.above();
        BlockPos relayPos = transducerPos.east();

        
        
        
        
        level.setBlock(relayPos.below(), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(nodePos, AuraBlocks.ENERGIZED_NODE.get().defaultBlockState(), 2);
        level.setBlock(transducerPos, AuraBlocks.TRANSDUCER.get().defaultBlockState(), 2);
        BlockState relayState = AuraBlocks.VIS_RELAY.get().defaultBlockState()
                .setValue(BlockVisRelay.FACING, Direction.EAST);
        level.setBlock(relayPos, relayState, 2);

        if (!(level.getBlockEntity(nodePos) instanceof TileNodeEnergized node)) {
            helper.fail("No energized node block entity at " + nodePos);
            return;
        }
        if (!(level.getBlockEntity(relayPos) instanceof VisRelayTile relay)) {
            helper.fail("No vis relay block entity at " + relayPos);
            return;
        }

        VisNetHandler.addSource(level, node);
        if (!VisNetHandler.canNodeBeSeen(level, relay, node)) {
            helper.fail("Relay cannot see the energized node through the transducer");
            return;
        }

        VisRelayTile.serverTick(level, relayPos, relayState, relay);
        if (!VisNetHandler.isNodeValid(relay.getParent())) {
            helper.fail("Relay did not connect to the energized node");
            return;
        }
        helper.succeed();
    }
}
