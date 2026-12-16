package arcaneresearch.common.tiles.essentia;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.tiles.aura.TileJarNode;
import arcaneresearch.testutil.NbtSync;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Jars and phials")
class JarAndPhialTest {
    private static TileJarFillable jar() {
        return new TileJarFillable(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
    }

    @Test
    void jarAcceptsOnlyItsAspectAndClampsToCapacity() {
        TileJarFillable jar = jar();
        assertEquals(0, jar.getAmount());
        assertNull(jar.getAspect());

        assertEquals(0, jar.addToContainer(Aspect.FIRE, 10));
        assertSame(Aspect.FIRE, jar.getAspect());
        assertEquals(10, jar.getAmount());

        assertEquals(10, jar.addToContainer(Aspect.WATER, 10));
        assertEquals(10, jar.getAmount());

        assertEquals(300 - (jar.getCapacity() - 10), jar.addToContainer(Aspect.FIRE, 300));
        assertEquals(jar.getCapacity(), jar.getAmount());

        assertTrue(jar.takeFromContainer(Aspect.FIRE, jar.getCapacity()));
        assertEquals(0, jar.getAmount());
        assertNull(jar.getAspect());
    }

    @Test
    void jarFilterIsCheckedByCallers() {
        TileJarFillable jar = jar();
        jar.setAspectFilter(Aspect.WATER);

        assertFalse(jar.doesContainerAccept(Aspect.FIRE));
        assertTrue(jar.doesContainerAccept(Aspect.WATER));
        assertEquals(0, jar.addToContainer(Aspect.WATER, 5));
        assertSame(Aspect.WATER, jar.getAspect());
        
        assertEquals(5, jar.addToContainer(Aspect.FIRE, 5));
        assertEquals(5, jar.getAmount());
    }

    @Test
    void jarNbtKeepsFacingAndFills() {
        TileJarFillable jar = jar();
        jar.setFacing(5);
        jar.addToContainer(Aspect.ENTROPY, 42);

        CompoundTag tag = NbtSync.save(jar);
        assertEquals(5, tag.getIntOr("facing", 0));
        assertEquals(42, tag.getIntOr("Amount", 0));
        assertEquals(Aspect.ENTROPY.getTag(), tag.getStringOr("Aspect", ""));

        TileJarFillable copy = jar();
        tag.putInt("Amount", 9999);
        NbtSync.load(copy, tag);
        assertEquals(copy.getCapacity(), copy.getAmount());
    }

    @Test
    void voidJarClampsToCapacity() {
        TileJarFillableVoid jar = new TileJarFillableVoid(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        assertEquals(0, jar.addToContainer(Aspect.FIRE, 10_000));
        assertEquals(jar.getCapacity(), jar.getAmount());
        assertSame(Aspect.FIRE, jar.getAspect());

        assertEquals(7, jar.addToContainer(Aspect.WATER, 7));
        assertEquals(jar.getCapacity(), jar.getAmount());
    }

    @Test
    void auraJarNodeKeepsEssentiaWithinItsBase() {
        TileJarNode node = new TileJarNode(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        node.setAspects(new AspectList().add(Aspect.WATER, 10));
        assertEquals(10, node.getAspectsBase().getAmount(Aspect.WATER));

        assertTrue(node.takeFromContainer(Aspect.WATER, 4));
        assertEquals(0, node.addToContainer(Aspect.WATER, 4));
        assertEquals(10, node.getAspects().getAmount(Aspect.WATER));
        assertEquals(5, node.addToContainer(Aspect.WATER, 5));
        assertEquals(10, node.getAspects().getAmount(Aspect.WATER));
    }

    @Test
    void phialStorageRoundTripsThroughNbt() {
        
        assertEquals(10, arcaneresearch.common.items.consumables.ItemPhial.PHIAL_CAPACITY);

        AspectList stored = new AspectList().add(Aspect.WATER, 10);
        CompoundTag tag = new CompoundTag();
        stored.writeToNBT(tag);

        AspectList restored = new AspectList();
        restored.readFromNBT(tag);
        assertEquals(1, restored.size());
        assertEquals(10, restored.getAmount(Aspect.WATER));
    }

    @Test
    void jarTiersMatchTheirLidDesign() {
        assertEquals(64, arcaneresearch.common.blocks.essentia.BlockJar.JarType.NORMAL.getCapacity());
        assertEquals(96, arcaneresearch.common.blocks.essentia.BlockJar.JarType.GOLD.getCapacity());
        assertEquals(128, arcaneresearch.common.blocks.essentia.BlockJar.JarType.BRASS.getCapacity());
        assertEquals(256, arcaneresearch.common.blocks.essentia.BlockJar.JarType.THAUMIUM.getCapacity());
        assertEquals(320, arcaneresearch.common.blocks.essentia.BlockJar.JarType.VOID.getCapacity());
    }

    @Test
    void jarFacingUsesLegacyOrdinalSides() {
        TileJarFillable jar = jar();
        assertSame(Direction.NORTH, Direction.values()[jar.getFacing()]);
        jar.setFacing(4);
        assertSame(Direction.WEST, Direction.values()[jar.getFacing()]);
    }
}
