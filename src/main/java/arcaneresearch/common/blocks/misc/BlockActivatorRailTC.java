package arcaneresearch.common.blocks.misc;

import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Arcane Activator Rail.
 *
 * <p>The original 1.12 block was registered as {@code new BlockRailPowered()} -
 * technically a regular powered rail - even though it was named, crafted and
 * documented as an activator rail. This port registers a real activator rail:
 * Forge's {@link PoweredRailBlock} exposes a
 * {@code (Properties, boolean isPoweredRail)} constructor, and passing
 * {@code false} makes {@code isActivatorRail()} return {@code true}.</p>
 *
 * <p>The activator flag affects minecarts: they receive vanilla activator-rail
 * behaviour (priming TNT, ejecting passengers, interacting with hopper and
 * command-block minecarts, ...) and the rail connects to other activator rails
 * rather than to powered rails. The block state, shape and waterlogging are all
 * inherited from {@link PoweredRailBlock}.</p>
 *
 * <p>Arcane constructs use the rail as a redstone switch: the arcane bore inverts
 * the powered state, and the crossbow turret disables its AI while the rail is
 * powered. The block is added to the {@code minecraft:rails} block and item tags
 * by the mod's data files, which {@code BaseRailBlock.isRail} requires.</p>
 */
public class BlockActivatorRailTC extends PoweredRailBlock {

    /**
     * Creates the rail with the vanilla activator-rail properties: no collision,
     * hardness {@code 0.7} and a metallic sound.
     */
    public BlockActivatorRailTC() {
        super(BlockBehaviour.Properties.of()
                        .noCollission()
                        .strength(0.7F)
                        .sound(SoundType.METAL),
                false);
    }
}
