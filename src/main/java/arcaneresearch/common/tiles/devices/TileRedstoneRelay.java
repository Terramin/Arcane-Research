package arcaneresearch.common.tiles.devices;

import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity of the redstone relay.
 *
 * <p>It stores the two values configured by the relay's dials:</p>
 * <ul>
 *   <li>{@link #getInputThreshold() input threshold} - the minimum input signal
 *       (1..15) required to power the relay;</li>
 *   <li>{@link #getOutputStrength() output strength} - the signal (1..15) emitted
 *       on the output side while the relay is powered.</li>
 * </ul>
 *
 * <p>The redstone logic itself lives in
 * {@link arcaneresearch.common.blocks.devices.BlockRedstoneRelay}, which reads
 * these values through the block entity. The values are saved with the block
 * entity and synchronized to the client for the relay's model and overlays.</p>
 */
public class TileRedstoneRelay extends TileArcaneresearch {

    /** Smallest value a dial can hold. */
    public static final int MIN_DIAL_VALUE = 1;

    /** Largest value a dial can hold. */
    public static final int MAX_DIAL_VALUE = 15;

    /** Threshold used when no block entity data is available yet. */
    public static final int DEFAULT_INPUT_THRESHOLD = 1;

    /** Output strength used by a newly placed relay. */
    public static final int DEFAULT_OUTPUT_STRENGTH = 15;

    /** NBT keys used by the original 1.12 implementation. */
    private static final String TAG_INPUT = "in";
    private static final String TAG_OUTPUT = "out";

    /** Uppercase NBT keys accepted for worlds written by earlier ports. */
    private static final String LEGACY_TAG_INPUT = "In";
    private static final String LEGACY_TAG_OUTPUT = "Out";

    private int inputThreshold = DEFAULT_INPUT_THRESHOLD;
    private int outputStrength = DEFAULT_OUTPUT_STRENGTH;

    /**
     * Creates the block entity.
     *
     * @param type  the registered block entity type
     * @param pos   the block position
     * @param state the relay block state
     */
    public TileRedstoneRelay(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * Creates a block entity for the registered relay type.
     *
     * @param pos   the block position
     * @param state the relay block state
     */
    public TileRedstoneRelay(BlockPos pos, BlockState state) {
        this(ModBlockEntities.REDSTONE_RELAY.get(), pos, state);
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putByte(TAG_INPUT, (byte) inputThreshold);
        tag.putByte(TAG_OUTPUT, (byte) outputStrength);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        setInputThreshold(readDial(tag, TAG_INPUT, LEGACY_TAG_INPUT, DEFAULT_INPUT_THRESHOLD));
        setOutputStrength(readDial(tag, TAG_OUTPUT, LEGACY_TAG_OUTPUT, DEFAULT_OUTPUT_STRENGTH));
    }

    /**
     * Cycles the input threshold up by one, wrapping from 15 back to 1.
     * Does nothing on the client.
     */
    public void increaseInput() {
        if (level == null || level.isClientSide) {
            return;
        }
        setInputThreshold(nextDialValue(inputThreshold));
        markDirtyAndSync();
    }

    /**
     * Cycles the output strength up by one, wrapping from 15 back to 1.
     * Does nothing on the client.
     */
    public void increaseOutput() {
        if (level == null || level.isClientSide) {
            return;
        }
        setOutputStrength(nextDialValue(outputStrength));
        markDirtyAndSync();
    }

    /**
     * Returns the minimum input signal required to power the relay.
     *
     * @return a value between {@value #MIN_DIAL_VALUE} and {@value #MAX_DIAL_VALUE}
     */
    public int getInputThreshold() {
        return inputThreshold;
    }

    /**
     * Sets the minimum input signal required to power the relay.
     * The value is clamped to {@value #MIN_DIAL_VALUE}..{@value #MAX_DIAL_VALUE}.
     *
     * @param value the new threshold
     */
    public void setInputThreshold(int value) {
        int clamped = clampDialValue(value);
        if (inputThreshold != clamped) {
            inputThreshold = clamped;
            setChanged();
        }
    }

    /**
     * Returns the signal strength emitted while the relay is powered.
     *
     * @return a value between {@value #MIN_DIAL_VALUE} and {@value #MAX_DIAL_VALUE}
     */
    public int getOutputStrength() {
        return outputStrength;
    }

    /**
     * Sets the signal strength emitted while the relay is powered.
     * The value is clamped to {@value #MIN_DIAL_VALUE}..{@value #MAX_DIAL_VALUE}.
     *
     * @param value the new output strength
     */
    public void setOutputStrength(int value) {
        int clamped = clampDialValue(value);
        if (outputStrength != clamped) {
            outputStrength = clamped;
            setChanged();
        }
    }

    private static int nextDialValue(int value) {
        return value >= MAX_DIAL_VALUE ? MIN_DIAL_VALUE : value + 1;
    }

    private static int clampDialValue(int value) {
        return Math.max(MIN_DIAL_VALUE, Math.min(MAX_DIAL_VALUE, value));
    }

    private static int readDial(CompoundTag tag, String key, String legacyKey, int fallback) {
        if (tag.contains(key)) {
            return tag.getByte(key);
        }
        if (tag.contains(legacyKey)) {
            return tag.getByte(legacyKey);
        }
        return fallback;
    }
}
