package arcaneresearch.common.blocks.world.ore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import arcaneresearch.init.ModSounds;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Crystal block for dimensional shards. Uses the shared crystal shape/support rules,
 * but drops the configured shard item and can restrict placement to specific supports.
 */
public class BlockShardCrystal extends BlockCrystalBase {
    private final Supplier<? extends net.minecraft.world.item.Item> drop;
    private final int color;
    private final Predicate<BlockState> support;

    public BlockShardCrystal(Supplier<? extends net.minecraft.world.item.Item> drop, int color, MapColor mapColor, Predicate<BlockState> support) {
        super(Properties.of()
                .mapColor(mapColor)
                .strength(0.25f)
                .sound(ModSounds.CRYSTAL_TYPE)
                .lightLevel(state -> 1)
                .noOcclusion()
                .noCollission());
        this.drop = drop;
        this.color = color;
        this.support = support;
        this.registerDefaultState(this.stateDefinition.any().setValue(SIZE, 0));
    }

    @Override
    public boolean mayAttachTo(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        if (!state.isFaceSturdy(level, pos, face)) {
            return false;
        }
        if (state.is(NO_CRYSTAL_SUPPORT)) {
            return false;
        }
        return support.test(state);
    }

    @Override
    public int getColor() {
        return color;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        int count = getGrowth(state) + 1;
        for (int i = 0; i < count; i++) {
            drops.add(new ItemStack(drop.get()));
        }
        return drops;
    }
}
