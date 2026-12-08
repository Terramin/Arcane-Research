package arcaneresearch.common.blocks.misc;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Ported from ThaumicTinkerBase DarkQuartzFeature: smokey quartz item and
 * its block/pillar/slab/stairs family. Self-contained registration in temp.
 */
/**
 * Registration helpers and constants for the dark (smokey) quartz block family.
 */
public final class DarkQuartz {
    public static final ResourceLocation DARK_QUARTZ = id("dark_quartz");
    public static final ResourceLocation DARK_QUARTZ_BLOCK = id("dark_quartz_block");
    public static final ResourceLocation CHISELED_DARK_QUARTZ_BLOCK = id("chiseled_dark_quartz_block");
    public static final ResourceLocation DARK_QUARTZ_PILLAR = id("dark_quartz_pillar");
    public static final ResourceLocation DARK_QUARTZ_SLAB = id("dark_quartz_slab");
    public static final ResourceLocation DARK_QUARTZ_STAIRS = id("dark_quartz_stairs");
    public static final ResourceLocation DARK_QUARTZ_FENCE = id("dark_quartz_fence");
    public static final ResourceLocation DARK_QUARTZ_PRESSURE_PLATE = id("dark_quartz_pressure_plate");
    public static final ResourceLocation DARK_QUARTZ_BUTTON = id("dark_quartz_button");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private static Block baseBlock;
    private static Block chiseledBlock;
    private static Block pillarBlock;
    private static Block slabBlock;
    private static Block stairsBlock;

    private DarkQuartz() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static BlockBehaviour.Properties quartz() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(0.8F, 10.0F)
                .sound(SoundType.STONE);
    }

    public static void registerBlocks(net.minecraftforge.registries.DeferredRegister<Block> blocks) {
        blocks.register(DARK_QUARTZ_BLOCK.getPath(), () -> new Block(quartz()));
        blocks.register(CHISELED_DARK_QUARTZ_BLOCK.getPath(), () -> new Block(quartz()));
        blocks.register(DARK_QUARTZ_PILLAR.getPath(), () -> new RotatedPillarBlock(quartz()));
        blocks.register(DARK_QUARTZ_SLAB.getPath(), () -> new SlabBlock(quartz()));
        blocks.register(DARK_QUARTZ_STAIRS.getPath(), () -> new StairBlock(
                () -> ForgeRegistries.BLOCKS.getValue(DARK_QUARTZ_BLOCK).defaultBlockState(), quartz()));
        blocks.register(DARK_QUARTZ_FENCE.getPath(), () -> new net.minecraft.world.level.block.FenceBlock(quartz()));
        blocks.register(DARK_QUARTZ_PRESSURE_PLATE.getPath(), () -> new net.minecraft.world.level.block.PressurePlateBlock(
                net.minecraft.world.level.block.PressurePlateBlock.Sensitivity.MOBS,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).noCollission().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY),
                net.minecraft.world.level.block.state.properties.BlockSetType.STONE));
        blocks.register(DARK_QUARTZ_BUTTON.getPath(), () -> new net.minecraft.world.level.block.ButtonBlock(
                BlockBehaviour.Properties.of().noCollission().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY),
                net.minecraft.world.level.block.state.properties.BlockSetType.STONE, 20, false));
    }

    public static void registerItems(net.minecraftforge.registries.DeferredRegister<Item> items) {
        items.register(DARK_QUARTZ.getPath(), () -> new Item(new Item.Properties()));
    }

    public static void registerBlockItems(net.minecraftforge.registries.DeferredRegister<Item> items) {
        registerBlockItem(items, DARK_QUARTZ_BLOCK);
        registerBlockItem(items, CHISELED_DARK_QUARTZ_BLOCK);
        registerBlockItem(items, DARK_QUARTZ_PILLAR);
        registerBlockItem(items, DARK_QUARTZ_SLAB);
        registerBlockItem(items, DARK_QUARTZ_STAIRS);
        registerBlockItem(items, DARK_QUARTZ_FENCE);
        registerBlockItem(items, DARK_QUARTZ_PRESSURE_PLATE);
        registerBlockItem(items, DARK_QUARTZ_BUTTON);
    }

    private static void registerBlockItem(net.minecraftforge.registries.DeferredRegister<Item> items, ResourceLocation id) {
        items.register(id.getPath(), () -> {
            Block block = ForgeRegistries.BLOCKS.getValue(id);
            if (block == null) {
                throw new IllegalStateException("Dark quartz block not registered: " + id);
            }
            return new BlockItem(block, new Item.Properties());
        });
    }

}
