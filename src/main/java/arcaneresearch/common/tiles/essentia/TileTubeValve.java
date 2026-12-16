package arcaneresearch.common.tiles.essentia;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.blocks.essentia.BlockTube;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileTubeValve extends TileTube {

    private static final Direction[] DIRECTIONS = Direction.values();

    public boolean allowFlow = true;
    public float rotation = 0.0f;
    private boolean wasPoweredLastTick = false;

    public TileTubeValve(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileTubeValve(BlockPos pos, BlockState state) {
        this(ModBlockEntities.TUBE_VALVE.get(), pos, state);
    }

    public static void serverTickValve(Level level, BlockPos pos, BlockState state, TileTubeValve tile) {
        if (tile.count % 5 == 0) {
            boolean gettingPower = tile.gettingPower();
            if (!tile.wasPoweredLastTick && gettingPower && tile.allowFlow) {
                tile.allowFlow = false;
                level.playSound(null, pos, ModSounds.SQUEEK.get(), SoundSource.BLOCKS,
                        0.7f, 0.9f + level.getRandom().nextFloat() * 0.2f);
                tile.markDirtyAndSync();
            } else if (tile.wasPoweredLastTick && !gettingPower && !tile.allowFlow) {
                tile.allowFlow = true;
                level.playSound(null, pos, ModSounds.SQUEEK.get(), SoundSource.BLOCKS,
                        0.7f, 0.9f + level.getRandom().nextFloat() * 0.2f);
                tile.markDirtyAndSync();
            }
            tile.wasPoweredLastTick = gettingPower;
        }
        TileTube.serverTick(level, pos, state, tile);
    }

    public static void clientTickValve(Level level, BlockPos pos, BlockState state, TileTubeValve tile) {
        if (!tile.allowFlow && tile.rotation < 360.0f) {
            tile.rotation += 20.0f;
        } else if (tile.allowFlow && tile.rotation > 0.0f) {
            tile.rotation -= 20.0f;
        }
        TileTube.clientTick(level, pos, state, tile);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        tag.putBoolean("HadPower", wasPoweredLastTick);
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putBoolean("Flow", allowFlow);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        allowFlow = tag.contains("Flow") ? tag.getBooleanOr("Flow", false) : tag.getBooleanOr("flow", false);
        wasPoweredLastTick = tag.contains("HadPower") ? tag.getBooleanOr("HadPower", false) : tag.getBooleanOr("hadpower", false);
    }

    public boolean gettingPower() {
        return level != null && level.getBestNeighborSignal(worldPosition) > 0;
    }

    @Override
    public boolean onCasterRightClick(Level level, ItemStack casterStack, Player player,
                                      BlockPos pos, Direction side, InteractionHand hand) {
        if (player == null) return false;
        int subHit = BlockTube.getSubHit(level, pos, player);
        if (subHit >= 0 && subHit < 6) {
            Direction dir = DIRECTIONS[subHit];
            level.playSound(player, worldPosition, ModSounds.TOOL.get(), SoundSource.BLOCKS, 0.5f,
                    0.9f + level.getRandom().nextFloat() * 0.2f);
            player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            openSides[subHit] = !openSides[subHit];
            markDirtyAndSync();
            syncConnectionState();
            if (level != null) {
                BlockEntity te = level.getBlockEntity(worldPosition.relative(dir));
                if (te instanceof TileTube otherTube) {
                    otherTube.openSides[dir.getOpposite().ordinal()] = openSides[subHit];
                    otherTube.markDirtyAndSync();
                    otherTube.syncConnectionState();
                }
            }
            return true;
        }
        if (subHit == 6) {
            level.playSound(player, worldPosition, ModSounds.TOOL.get(), SoundSource.BLOCKS, 0.5f,
                    0.9f + level.getRandom().nextFloat() * 0.2f);
            player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            if (facing != null) {
                int base = facing.ordinal();
                for (int i = 1; i < 20; i++) {
                    Direction candidate = DIRECTIONS[(base + i) % 6];
                    if (!canConnectSide(candidate)) {
                        facing = candidate;
                        markDirtyAndSync();
                        syncConnectionState();
                        break;
                    }
                }
            }
            return true;
        }
        if (player.isShiftKeyDown()) {
            level.playSound(player, worldPosition, ModSounds.TOOL.get(), SoundSource.BLOCKS, 0.5f,
                    0.9f + level.getRandom().nextFloat() * 0.2f);
            player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            if (facing != null) {
                int base = facing.ordinal();
                for (int i = 1; i < 20; i++) {
                    Direction candidate = DIRECTIONS[(base + i) % 6];
                    if (!canConnectSide(candidate)) {
                        facing = candidate;
                        markDirtyAndSync();
                        syncConnectionState();
                        break;
                    }
                }
            }
            return true;
        }
        return super.onCasterRightClick(level, casterStack, player, pos, side, hand);
    }

    @Override
    public boolean isConnectable(Direction face) {
        return face != facing && super.isConnectable(face);
    }

    @Override
    public void setSuction(Aspect aspect, int amount) {
        if (allowFlow) {
            super.setSuction(aspect, amount);
        }
    }

    public boolean isOpen() {
        return allowFlow;
    }

    public void setOpen(boolean open) {
        if (this.allowFlow != open) {
            this.allowFlow = open;
            markDirtyAndSync();
        }
    }
}