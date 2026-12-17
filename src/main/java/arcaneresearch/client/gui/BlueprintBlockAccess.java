package arcaneresearch.client.gui;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import arcaneresearch.api.crafting.Part;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.lib.aura.NodeType;
import arcaneresearch.common.lib.crafting.Matrix;
import net.minecraft.world.item.DyeColor;
import javax.annotation.Nullable;
public class BlueprintBlockAccess implements BlockAndTintGetter {
    private final BlockState[][][] structure;
     




    private final boolean glassForNodes;
    public int sliceLine = 0;
    public BlueprintBlockAccess(Part[][][] data) {
        this(data, false, false);
    }
     


    public BlueprintBlockAccess(Part[][][] data, boolean target) {
        this(data, target, target);
    }
    public BlueprintBlockAccess(Part[][][] data, boolean target, boolean glassNodes) {
        this.glassForNodes = glassNodes;
        int ySize = data.length;
        int xSize = data[0].length;
        int zSize = data[0][0].length;
        
        
        
        structure = target
                ? new BlockState[ySize][zSize][xSize]
                : new BlockState[ySize][xSize][zSize];
        for (int y = 0; y < ySize; ++y) {
            Part[][] layer = data[y];
            if (target) {
                Matrix matrix = new Matrix(data[y]);
                matrix.Rotate90DegRight(3);
                layer = matrix.getMatrix();
            }
            for (int x = 0; x < layer.length; ++x) {
                for (int z = 0; z < layer[x].length; ++z) {
                    structure[ySize - y - 1][x][z] =
                            target ? convertTarget(layer[x][z]) : convert(layer[x][z]);
                }
            }
        }
    }
    private BlockState convert(@Nullable Part part) {
        if (part == null || part.getSource() == null) {
            return Blocks.AIR.defaultBlockState();
        }
        Object source = part.getSource();
        if (source instanceof Block block) {
            if (isAuraNode(block)) {
                return nodeSurrogate(part);
            }
            return block.defaultBlockState();
        }
        if (source instanceof ItemStack stack) {
            BlockState state = stackBlockState(stack);
            if (isAuraNode(state.getBlock())) {
                return nodeSurrogate(part);
            }
            return state;
        }
        if (source instanceof BlockState state) {
            if (isAuraNode(state.getBlock())) {
                return nodeSurrogate(part);
            }
            return state;
        }
        return Blocks.AIR.defaultBlockState();
    }
    private static boolean isAuraNode(Block block) {
        try {
            return block == AuraBlocks.AURA_NODE.get();
        } catch (Exception e) {
            return false;
        }
    }
     





    private BlockState nodeSurrogate(@Nullable Part part) {
        if (!glassForNodes) {
            return Blocks.AIR.defaultBlockState();
        }
        NodeType type = part == null ? null : part.getNodeType();
        if (type == null) {
            return Blocks.GLASS.defaultBlockState();
        }
        return switch (type) {
            case DARK -> Blocks.STAINED_GLASS.pick(DyeColor.BLACK).defaultBlockState();
            case TAINTED -> Blocks.STAINED_GLASS.pick(DyeColor.PURPLE).defaultBlockState();
            case HUNGRY -> Blocks.STAINED_GLASS.pick(DyeColor.RED).defaultBlockState();
            case PURE -> Blocks.STAINED_GLASS.pick(DyeColor.WHITE).defaultBlockState();
            case UNSTABLE -> Blocks.STAINED_GLASS.pick(DyeColor.GRAY).defaultBlockState();
            default -> Blocks.GLASS.defaultBlockState();
        };
    }
    private BlockState convertTarget(@Nullable Part part) {
        if (part == null) {
            return Blocks.AIR.defaultBlockState();
        }
        if (part.getTarget() == null) {
            return convert(part);
        }
        Object target = part.getTarget();
        if (target instanceof ItemStack stack) {
            return stackBlockState(stack);
        }
        if (target instanceof Block block) {
            return block.defaultBlockState();
        }
        if (target instanceof BlockState state) {
            return state;
        }
        return Blocks.AIR.defaultBlockState();
    }
     



    private static BlockState stackBlockState(ItemStack stack) {
        Block block = Block.byItem(stack.getItem());
        if (block == Blocks.AIR) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockState state = block.defaultBlockState();
        net.minecraft.world.item.component.BlockItemStateProperties props =
                stack.get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
        if (props != null) {
            state = props.apply(state);
        }
        return state;
    }
         public int getXSize() {
        return structure.length == 0 ? 0 : structure[0].length;
    }
     
    public int getZSize() {
        return structure.length == 0 || structure[0].length == 0 ? 0 : structure[0][0].length;
    }
     





    public boolean isHiddenBySlice(int y) {
        int hidden = sliceLine;
        if (hidden > structure.length) {
            hidden = 0;
        }
        return y >= structure.length - hidden;
    }
    private static arcaneresearch.api.aspects.AspectList blueprintNodeAspects = null;

    public static void renderNodeOverlay(com.mojang.blaze3d.vertex.PoseStack pose,
                                         arcaneresearch.client.renderers.compat.MultiBufferSource buffer,
                                         @Nullable Part part) {
        if (part == null) {
            return;
        }
        Object source = part.getSource();
        Block block = null;
        if (source instanceof Block b) {
            block = b;
        } else if (source instanceof ItemStack stack) {
            Block byItem = Block.byItem(stack.getItem());
            if (byItem != Blocks.AIR) {
                block = byItem;
            }
        }
        if (block == null || !isAuraNode(block)) {
            return;
        }
        try {
            if (blueprintNodeAspects == null) {
                blueprintNodeAspects = new arcaneresearch.api.aspects.AspectList();
                for (arcaneresearch.api.aspects.Aspect aspect
                        : arcaneresearch.api.aspects.Aspect.getPrimalAspects()) {
                    if (aspect != null) {
                        blueprintNodeAspects.add(aspect, 25);
                    }
                }
            }
            NodeType type = part.getNodeType();
            if (type == null) {
                type = NodeType.NORMAL;
            }
            arcaneresearch.client.renderers.tile.AuraNodeRenderHelper.renderNode(pose, buffer,
                    blueprintNodeAspects, type, null, BlockPos.ZERO, null,
                    new org.joml.Vector3f(0.5F, 0.5F, 0.5F), 0.9F,
                    new arcaneresearch.client.renderers.tile.AuraNodeRenderHelper.Visibility(true, true, 64.0D),
                    0.0F);
        } catch (Exception ignored) {
        }
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }
    @Override
    public BlockState getBlockState(BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int hidden = sliceLine;
        if (hidden > structure.length) {
            hidden = 0;
        }
        if (y >= 0 && y < structure.length - hidden
                && x >= 0 && x < structure[y].length
                && z >= 0 && z < structure[y][x].length) {
            return structure[y][x][z];
        }
        return Blocks.AIR.defaultBlockState();
    }
    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }
    @Override
    public int getBlockTint(BlockPos pos, ColorResolver resolver) {
        return 0xFFFFFF;
    }
    @Override
    public LevelLightEngine getLightEngine() {
        return LevelLightEngine.EMPTY;
    }
    @Override
    public int getHeight() {
        return structure.length;
    }
    @Override
    public int getMinY() {
        return 0;
    }
    @Override
    public CardinalLighting cardinalLighting() {
        return CardinalLighting.DEFAULT;
    }
}
