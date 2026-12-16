package arcaneresearch.testutil;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;

 








public final class TestGame {

    private static boolean bootstrapped;

    private TestGame() {
    }

    public static synchronized void ensureBootstrapped() {
        if (bootstrapped) {
            return;
        }
        FmlTestRuntime.ensureLoader();
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        bootstrapped = true;
    }

     
    public static BlockEntityType<?> blockEntityType() {
        ensureBootstrapped();
        return BlockEntityTypes.SIGN;
    }

    public static BlockState blockState() {
        ensureBootstrapped();
        return Blocks.OAK_SIGN.defaultBlockState();
    }

     
    public static BlockPos pos() {
        return BlockPos.ZERO;
    }
}
