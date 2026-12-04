package arcaneresearch.common.tiles.aura;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Faithful port of TC 1.7.10 TileEldritchNothing.
 * Used only for the end-portal-like void renderer on exposed Eldritch Nothing blocks.
 */
public class EldritchNothingTile extends BlockEntity {
    public EldritchNothingTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition);
    }
}
