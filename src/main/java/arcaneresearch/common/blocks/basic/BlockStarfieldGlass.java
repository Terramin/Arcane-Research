package arcaneresearch.common.blocks.basic;

import arcaneresearch.common.tiles.misc.TileStarfieldGlass;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;







public class BlockStarfieldGlass extends BlockConnectedGlass implements EntityBlock {
    public enum Type {
        RIFT("rift", 0),
        FRACTURE("fracture", 1),
        MIRROR("mirror", 2);

        private final String name;
        private final int shaderMode;

        Type(String name, int shaderMode) {
            this.name = name;
            this.shaderMode = shaderMode;
        }

        public String getName() {
            return name;
        }

        public int getShaderMode() {
            return shaderMode;
        }
    }

    private final Type type;

    public BlockStarfieldGlass(Type type, BlockBehaviour.Properties properties) {
        super(properties);
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileStarfieldGlass(pos, state);
    }
}
