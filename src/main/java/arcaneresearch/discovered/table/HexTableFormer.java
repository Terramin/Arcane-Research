package arcaneresearch.discovered.table;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

public final class HexTableFormer {
    private HexTableFormer() {
    }

    public static Direction findPairSide(Level level, BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof DiscoveredTableBlock)) {
            return null;
        }
        return findNeighbourSingle(level, pos);
    }

    public static boolean form(Level level, BlockPos pos, Direction side) {
        if (level.isClientSide() || HexTableRegistry.NOTE_BLOCK == null || side == null) {
            return false;
        }
        BlockPos sidePos = pos.relative(side);
        if (!(level.getBlockState(pos).getBlock() instanceof DiscoveredTableBlock)
                || !(level.getBlockState(sidePos).getBlock() instanceof DiscoveredTableBlock)) {
            return false;
        }
        BlockState main = HexTableRegistry.NOTE_BLOCK.defaultBlockState()
                .setValue(HexNoteTableBlock.FACING, side)
                .setValue(HexNoteTableBlock.PART, HexNoteTableBlock.Part.MAIN);
        BlockState sideState = HexTableRegistry.NOTE_BLOCK.defaultBlockState()
                .setValue(HexNoteTableBlock.FACING, side.getOpposite())
                .setValue(HexNoteTableBlock.PART, HexNoteTableBlock.Part.SIDE);
        level.setBlock(pos, main, 3);
        level.setBlock(sidePos, sideState, 3);
        playWoodPlaceSound(level, pos);
        return true;
    }

    private static void playWoodPlaceSound(Level level, BlockPos pos) {
        try {
            var set = level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK_SOUND_SET)
                    .getOrThrow(BlockSoundSets.WOOD).value();
            set.placeSound().ifPresent(holder ->
                    level.playSound(null, pos, holder.value(), SoundSource.BLOCKS, set.volume(), set.pitch()));
        } catch (Exception ignored) {
        }
    }

    private static Direction findNeighbourSingle(Level level, BlockPos pos) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(dir)).getBlock() instanceof DiscoveredTableBlock) {
                return dir;
            }
        }
        return null;
    }
}
