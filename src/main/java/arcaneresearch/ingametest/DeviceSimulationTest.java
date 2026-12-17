package arcaneresearch.ingametest;

import arcaneresearch.common.blocks.devices.BlockArcaneEar;
import arcaneresearch.common.blocks.devices.BlockRedstoneRelay;
import arcaneresearch.common.lib.events.WorldEvents;
import arcaneresearch.common.tiles.crafting.TilePatternCrafter;
import arcaneresearch.common.tiles.devices.TileArcaneEar;
import arcaneresearch.common.tiles.devices.TileRedstoneRelay;
import arcaneresearch.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.ArrayList;

public final class DeviceSimulationTest {

    private DeviceSimulationTest() {
    }

    public static void relayGatesAndStrengthens(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos localPos = new BlockPos(10, 2, 10);
        BlockPos pos = helper.absolutePos(localPos);

        helper.setBlock(localPos.below(), Blocks.STONE);
        helper.setBlock(localPos.south(), Blocks.REDSTONE_LAMP);
        BlockState state = ModBlocks.REDSTONE_RELAY.get().defaultBlockState()
                .setValue(BlockRedstoneRelay.FACING, Direction.NORTH);
        helper.setBlock(localPos, state);

        if (!(level.getBlockEntity(pos) instanceof TileRedstoneRelay relay)) {
            helper.fail("No redstone relay block entity at " + pos);
            return;
        }
        relay.setInputThreshold(10);
        relay.setOutputStrength(7);

        helper.setBlock(localPos.north(), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(5, () -> {
            BlockState poweredState = level.getBlockState(pos);
            int signal = level.getSignal(pos, Direction.NORTH);
            if (!poweredState.getValue(BlockStateProperties.POWERED)) {
                helper.fail("Relay did not turn on; input signal was "
                        + level.getSignal(pos.north(), Direction.NORTH));
                return;
            }
            if (signal != 7) {
                helper.fail("Relay emitted " + signal + " instead of the configured output strength");
                return;
            }
            helper.assertBlockProperty(localPos.south(), BlockStateProperties.LIT, true);
            helper.setBlock(localPos.north(), Blocks.AIR);
            helper.runAfterDelay(10, () -> {
                BlockState offState = level.getBlockState(pos);
                int offSignal = level.getSignal(pos, Direction.NORTH);
                boolean lampLit = level.getBlockState(helper.absolutePos(localPos.south()))
                        .getValue(BlockStateProperties.LIT);
                if (offState.getValue(BlockStateProperties.POWERED) || offSignal != 0 || lampLit) {
                    helper.fail("Relay stayed on after input removal: powered="
                            + offState.getValue(BlockStateProperties.POWERED)
                            + " signal=" + offSignal + " lamp=" + lampLit);
                    return;
                }
                helper.succeed();
            });
        });
    }

    public static void earDetectsNoteAndToggles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos localPulse = new BlockPos(20, 2, 20);
        BlockPos localToggle = new BlockPos(24, 2, 20);
        BlockPos pulsePos = helper.absolutePos(localPulse);
        BlockPos togglePos = helper.absolutePos(localToggle);
        String dimKey = level.dimension().identifier().toString();

        helper.setBlock(localPulse.below(), Blocks.STONE);
        helper.setBlock(localToggle.below(), Blocks.STONE);
        helper.setBlock(localPulse, ModBlocks.ARCANE_EAR.get().defaultBlockState()
                .setValue(BlockArcaneEar.FACING, Direction.UP));
        helper.setBlock(localToggle, ModBlocks.ARCANE_EAR_TOGGLE.get().defaultBlockState()
                .setValue(BlockArcaneEar.FACING, Direction.UP));

        if (!(level.getBlockEntity(pulsePos) instanceof TileArcaneEar pulse)) {
            helper.fail("No arcane ear block entity at " + pulsePos);
            return;
        }
        if (!(level.getBlockEntity(togglePos) instanceof TileArcaneEar toggle)) {
            helper.fail("No arcane ear toggle block entity at " + togglePos);
            return;
        }

        pulse.note = 5;
        pulse.instrument = 0;

        WorldEvents.noteBlockEvents.computeIfAbsent(dimKey, key -> new ArrayList<>())
                .add(new WorldEvents.NoteBlockData(pulsePos.getX(), pulsePos.getY(), pulsePos.getZ(), 0, 5));

        TileArcaneEar.serverTick(level, pulsePos, level.getBlockState(pulsePos), pulse);
        if (pulse.getRedstoneOutput() != 15) {
            helper.fail("Arcane ear did not power on after a matching note");
            return;
        }
        helper.assertBlockProperty(localPulse, BlockArcaneEar.ENABLED, true);

        WorldEvents.noteBlockEvents.get(dimKey).clear();

        for (int i = 0; i < 10; i++) {
            TileArcaneEar.serverTick(level, pulsePos, level.getBlockState(pulsePos), pulse);
        }
        if (pulse.getRedstoneOutput() != 0) {
            helper.fail("Arcane ear kept its pulse after the signal decayed: " + pulse.redstoneSignal);
            return;
        }
        helper.assertBlockProperty(localPulse, BlockArcaneEar.ENABLED, false);

        toggle.note = 7;
        toggle.instrument = 0;
        WorldEvents.noteBlockEvents.computeIfAbsent(dimKey, key -> new ArrayList<>())
                .add(new WorldEvents.NoteBlockData(togglePos.getX(), togglePos.getY(), togglePos.getZ(), 0, 7));

        TileArcaneEar.serverTick(level, togglePos, level.getBlockState(togglePos), toggle);
        if (!toggle.getToggleState() || toggle.getRedstoneOutput() != 15) {
            helper.fail("Arcane ear toggle did not latch on: state=" + toggle.getToggleState()
                    + " output=" + toggle.getRedstoneOutput() + " mode=" + toggle.isToggleMode());
            return;
        }

        toggle.instrument = 0;
        TileArcaneEar.serverTick(level, togglePos, level.getBlockState(togglePos), toggle);
        if (toggle.getToggleState() || toggle.getRedstoneOutput() != 0) {
            helper.fail("Arcane ear toggle did not latch off: state=" + toggle.getToggleState()
                    + " output=" + toggle.getRedstoneOutput() + " mode=" + toggle.isToggleMode());
            return;
        }

        WorldEvents.noteBlockEvents.remove(dimKey);
        helper.succeed();
    }

    public static void patternCrafterCraftsFromChests(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos localPos = new BlockPos(35, 2, 35);
        BlockPos pos = helper.absolutePos(localPos);
        BlockPos abovePos = pos.above();
        BlockPos belowPos = pos.below();

        helper.setBlock(localPos, ModBlocks.PATTERN_CRAFTER.get().defaultBlockState());
        helper.setBlock(localPos.above(), Blocks.CHEST);
        helper.setBlock(localPos.below(), Blocks.CHEST);

        BlockEntity aboveEntity = level.getBlockEntity(abovePos);
        BlockEntity belowEntity = level.getBlockEntity(belowPos);
        if (!(aboveEntity instanceof Container above)) {
            helper.fail("No container above the pattern crafter");
            return;
        }
        if (!(belowEntity instanceof Container below)) {
            helper.fail("No container below the pattern crafter");
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof TilePatternCrafter crafter)) {
            helper.fail("No pattern crafter block entity at " + pos);
            return;
        }

        above.setItem(0, new ItemStack(Items.IRON_INGOT, 9));
        CompoundTag tag = new CompoundTag();
        tag.putFloat("power", 5.0F);
        crafter.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));

        BlockState state = level.getBlockState(pos);
        for (int i = 0; i < 20; i++) {
            TilePatternCrafter.serverTick(level, pos, state, crafter);
        }

        int crafted = 0;
        for (int slot = 0; slot < below.getContainerSize(); slot++) {
            ItemStack stack = below.getItem(slot);
            if (stack.is(Items.IRON_BLOCK)) {
                crafted += stack.getCount();
            }
        }
        if (crafted != 1) {
            helper.fail("Pattern crafter produced " + crafted + " iron blocks instead of one");
            return;
        }
        if (!above.getItem(0).isEmpty()) {
            helper.fail("Pattern crafter did not consume the input ingots");
            return;
        }
        helper.succeed();
    }
}
