package arcaneresearch.common.tiles;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.tiles.crafting.TileCrucible;
import arcaneresearch.common.tiles.devices.TileSpa;
import arcaneresearch.common.tiles.devices.TileWaterJug;
import arcaneresearch.common.tiles.essentia.TileRiftJar;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;









@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class TileCapabilities {

    private TileCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            Block block = holder.get();
            if (!(block instanceof EntityBlock)) {
                continue;
            }
            event.registerBlock(Capabilities.Item.BLOCK,
                    (level, pos, state, blockEntity, side) -> {
                        if (blockEntity instanceof TileArcaneresearchInventory inventory) {
                            return inventory.getCapability(Capabilities.Item.BLOCK, side);
                        }
                        if (blockEntity instanceof TileRiftJar riftJar) {
                            return riftJar.getCapability(Capabilities.Item.BLOCK, side);
                        }
                        return null;
                    },
                    block);
            event.registerBlock(Capabilities.Fluid.BLOCK,
                    (level, pos, state, blockEntity, side) -> {
                        if (blockEntity instanceof TileCrucible crucible) {
                            return crucible.getCapability(Capabilities.Fluid.BLOCK, side);
                        }
                        if (blockEntity instanceof TileSpa spa) {
                            return spa.getCapability(Capabilities.Fluid.BLOCK, side);
                        }
                        if (blockEntity instanceof TileWaterJug jug) {
                            return jug.getCapability(Capabilities.Fluid.BLOCK, side);
                        }
                        return null;
                    },
                    block);
        }

        event.registerBlockEntity(ArcaneresearchCapabilities.RIFT_JAR, ModBlockEntities.RIFT_JAR.get(),
                (blockEntity, side) -> blockEntity.getRiftJar());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.VIS_GENERATOR.get(),
                (blockEntity, side) -> side != null && side == blockEntity.getFacing() ? blockEntity : null);
    }
}
