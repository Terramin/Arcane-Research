package arcaneresearch.common.blocks.misc;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;








public final class DarkQuartz {
    public static final Identifier DARK_QUARTZ = id("dark_quartz");
    public static final Identifier DARK_QUARTZ_BLOCK = id("dark_quartz_block");
    public static final Identifier CHISELED_DARK_QUARTZ_BLOCK = id("chiseled_dark_quartz_block");
    public static final Identifier DARK_QUARTZ_PILLAR = id("dark_quartz_pillar");
    public static final Identifier DARK_QUARTZ_SLAB = id("dark_quartz_slab");
    public static final Identifier DARK_QUARTZ_STAIRS = id("dark_quartz_stairs");
    public static final Identifier DARK_QUARTZ_FENCE = id("dark_quartz_fence");
    public static final Identifier DARK_QUARTZ_PRESSURE_PLATE = id("dark_quartz_pressure_plate");
    public static final Identifier DARK_QUARTZ_BUTTON = id("dark_quartz_button");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private static Block baseBlock;
    private static Block chiseledBlock;
    private static Block pillarBlock;
    private static Block slabBlock;
    private static Block stairsBlock;

    private DarkQuartz() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static BlockBehaviour.Properties quartz() {
        return RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_BLACK)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(0.8F, 10.0F)
                .sound(BlockSoundSets.STONE);
    }

    public static void registerBlocks(net.neoforged.neoforge.registries.DeferredRegister<Block> blocks) {
        RegistrationId.register(blocks, DARK_QUARTZ_BLOCK.getPath(), () -> new Block(quartz()));
        RegistrationId.register(blocks, CHISELED_DARK_QUARTZ_BLOCK.getPath(), () -> new Block(quartz()));
        RegistrationId.register(blocks, DARK_QUARTZ_PILLAR.getPath(), () -> new RotatedPillarBlock(quartz()));
        RegistrationId.register(blocks, DARK_QUARTZ_SLAB.getPath(), () -> new SlabBlock(quartz()));
        RegistrationId.register(blocks, DARK_QUARTZ_STAIRS.getPath(), () -> new StairBlock(
                BuiltInRegistries.BLOCK.getValue(DARK_QUARTZ_BLOCK).defaultBlockState(), quartz()));
        RegistrationId.register(blocks, DARK_QUARTZ_FENCE.getPath(), () -> new net.minecraft.world.level.block.FenceBlock(quartz()));
        RegistrationId.register(blocks, DARK_QUARTZ_PRESSURE_PLATE.getPath(), () -> new net.minecraft.world.level.block.PressurePlateBlock(
                net.minecraft.world.level.block.state.properties.BlockSetType.STONE,
                RegistrationId.block(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).noCollision().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.POPPED)));
        RegistrationId.register(blocks, DARK_QUARTZ_BUTTON.getPath(), () -> new net.minecraft.world.level.block.ButtonBlock(
                net.minecraft.world.level.block.state.properties.BlockSetType.STONE, 20,
                RegistrationId.block(BlockBehaviour.Properties.of()).noCollision().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.POPPED)));
    }

    public static void registerItems(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, DARK_QUARTZ.getPath(), () -> new Item(RegistrationId.item(new Item.Properties())));
    }

    public static void registerBlockItems(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        registerBlockItem(items, DARK_QUARTZ_BLOCK);
        registerBlockItem(items, CHISELED_DARK_QUARTZ_BLOCK);
        registerBlockItem(items, DARK_QUARTZ_PILLAR);
        registerBlockItem(items, DARK_QUARTZ_SLAB);
        registerBlockItem(items, DARK_QUARTZ_STAIRS);
        registerBlockItem(items, DARK_QUARTZ_FENCE);
        registerBlockItem(items, DARK_QUARTZ_PRESSURE_PLATE);
        registerBlockItem(items, DARK_QUARTZ_BUTTON);
    }

    private static void registerBlockItem(net.neoforged.neoforge.registries.DeferredRegister<Item> items, Identifier id) {
        RegistrationId.register(items, id.getPath(), () -> {
            Block block = BuiltInRegistries.BLOCK.getValue(id);
            if (block == null) {
                throw new IllegalStateException("Dark quartz block not registered: " + id);
            }
            return new BlockItem(block, RegistrationId.item(new Item.Properties()));
        });
    }

}
