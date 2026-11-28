package thaumicenergistics.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.tile.TileInfusionProvider;

/** EN: Block and block-entity registration. RU: Регистрация блоков и block entity. */
public final class ThEBlocks {
    private ThEBlocks() {
    }

    public static final RegistryObject<Block> INFUSION_PROVIDER = ThaumicEnergistics.BLOCKS.register(
            "infusion_provider",
            () -> new thaumicenergistics.block.BlockInfusionProvider(
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f)));

    public static final RegistryObject<Item> INFUSION_PROVIDER_ITEM = ThaumicEnergistics.ITEMS.register(
            "infusion_provider", () -> new BlockItem(INFUSION_PROVIDER.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<TileInfusionProvider>> INFUSION_PROVIDER_BE =
            ThaumicEnergistics.BLOCK_ENTITIES.register("infusion_provider",
                    () -> BlockEntityType.Builder.of(TileInfusionProvider::new, INFUSION_PROVIDER.get()).build(null));

    public static void register() {
        // Forces static registration.
    }
}
