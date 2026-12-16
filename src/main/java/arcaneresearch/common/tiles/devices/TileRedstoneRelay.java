package arcaneresearch.common.tiles.devices;

import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

















public class TileRedstoneRelay extends TileArcaneresearch {

     
    public static final int MIN_DIAL_VALUE = 1;

     
    public static final int MAX_DIAL_VALUE = 15;

     
    public static final int DEFAULT_INPUT_THRESHOLD = 1;

     
    public static final int DEFAULT_OUTPUT_STRENGTH = 15;

     
    private static final String TAG_INPUT = "in";
    private static final String TAG_OUTPUT = "out";

     
    private static final String LEGACY_TAG_INPUT = "In";
    private static final String LEGACY_TAG_OUTPUT = "Out";

    private int inputThreshold = DEFAULT_INPUT_THRESHOLD;
    private int outputStrength = DEFAULT_OUTPUT_STRENGTH;








    public TileRedstoneRelay(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }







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





    public void increaseInput() {
        if (level == null || level.isClientSide()) {
            return;
        }
        setInputThreshold(nextDialValue(inputThreshold));
        markDirtyAndSync();
    }





    public void increaseOutput() {
        if (level == null || level.isClientSide()) {
            return;
        }
        setOutputStrength(nextDialValue(outputStrength));
        markDirtyAndSync();
    }






    public int getInputThreshold() {
        return inputThreshold;
    }







    public void setInputThreshold(int value) {
        int clamped = clampDialValue(value);
        if (inputThreshold != clamped) {
            inputThreshold = clamped;
            setChanged();
        }
    }






    public int getOutputStrength() {
        return outputStrength;
    }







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
            return tag.getByteOr(key, (byte)0);
        }
        if (tag.contains(legacyKey)) {
            return tag.getByteOr(legacyKey, (byte)0);
        }
        return fallback;
    }
}
