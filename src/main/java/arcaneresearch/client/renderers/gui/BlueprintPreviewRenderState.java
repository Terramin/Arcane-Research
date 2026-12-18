package arcaneresearch.client.renderers.gui;

import java.util.ArrayList;
import java.util.List;
import arcaneresearch.api.crafting.Part;
import arcaneresearch.client.gui.BlueprintBlockAccess;
import arcaneresearch.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.level.block.state.BlockState;

public class BlueprintPreviewRenderState extends EntityRenderState {
    public final List<Entry> entries = new ArrayList<>();
    public BlueprintBlockAccess access;
    public int xSize;
    public int ySize;
    public int zSize;
    public boolean bookmark;

    public record Entry(BlockState state, int x, int y, int z, Part part) {
    }

    public static BlueprintPreviewRenderState create(BlueprintBlockAccess access,
                                                     Part[][][] parts, boolean bookmark) {
        BlueprintPreviewRenderState state = new BlueprintPreviewRenderState();
        state.entityType = ModEntities.BLUEPRINT_PREVIEW.get();
        state.access = access;
        state.xSize = access.getXSize();
        state.ySize = access.getHeight();
        state.zSize = access.getZSize();
        state.bookmark = bookmark;
        for (int h = 0; h < state.ySize; ++h) {
            for (int l = 0; l < state.xSize; ++l) {
                for (int w = 0; w < state.zSize; ++w) {
                    BlockPos pos = new BlockPos(l, h, w);
                    BlockState blockState = access.getBlockState(pos);
                    Part part = bookmark || parts == null || access.isHiddenBySlice(h)
                            ? null
                            : parts[state.ySize - 1 - h][l][w];
                    if (blockState.isAir() && part == null) {
                        continue;
                    }
                    state.entries.add(new Entry(blockState, l, h, w, part));
                }
            }
        }
        return state;
    }
}
