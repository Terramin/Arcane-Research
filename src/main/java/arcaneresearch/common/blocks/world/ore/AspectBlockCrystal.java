package arcaneresearch.common.blocks.world.ore;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.common.world.aura.AuraHandler;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.ArrayList;
import java.util.List;




public class AspectBlockCrystal extends BlockCrystalBase {
    public static final IntegerProperty GENERATION = IntegerProperty.create("gen", 1, 4);

    private final Aspect aspect;

    public AspectBlockCrystal(Aspect aspect) {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(getColorForAspect(aspect))
                .strength(0.25f)
                .sound(ModSounds.CRYSTAL_TYPE.getKey())
                .lightLevel(state -> 7)
                .noOcclusion()
                .noCollision()
                .randomTicks());
        this.aspect = aspect;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(SIZE, 0)
                .setValue(GENERATION, 1));
    }

    private static MapColor getColorForAspect(Aspect aspect) {
        if (aspect == Aspect.AIR) return MapColor.COLOR_YELLOW;
        if (aspect == Aspect.FIRE) return MapColor.COLOR_RED;
        if (aspect == Aspect.WATER) return MapColor.COLOR_BLUE;
        if (aspect == Aspect.EARTH) return MapColor.COLOR_GREEN;
        if (aspect == Aspect.ORDER) return MapColor.QUARTZ;
        if (aspect == Aspect.ENTROPY) return MapColor.COLOR_GRAY;
        if (aspect == Aspect.FLUX) return MapColor.COLOR_PURPLE;
        return MapColor.QUARTZ;
    }

    public static BlockPos spreadCrystal(Level level, BlockPos pos, RandomSource random) {
        int x = pos.getX() + random.nextInt(3) - 1;
        int y = pos.getY() + random.nextInt(3) - 1;
        int z = pos.getZ() + random.nextInt(3) - 1;
        BlockPos targetPos = new BlockPos(x, y, z);
        if (targetPos.equals(pos)) {
            return null;
        }
        BlockState targetState = level.getBlockState(targetPos);
        FluidState fluid = level.getFluidState(targetPos);
        if (!fluid.isEmpty()) {
            return null;
        }
        if ((level.isEmptyBlock(targetPos) || targetState.canBeReplaced())
                && random.nextInt(16) == 0
                && isTouchingRock(level, targetPos)) {
            return targetPos;
        }
        return null;
    }

    public Aspect getAspect() {
        return aspect;
    }

    @Override
    public boolean mayAttachTo(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) {
        if (!state.isFaceSturdy(level, pos, face)) {
            return false;
        }
        if (state.is(NO_CRYSTAL_SUPPORT)) {
            return false;
        }
        return state.getSounds()
                .map(sound -> sound == BlockSoundSets.STONE || sound == BlockSoundSets.DEEPSLATE)
                .orElse(false)
                || state.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD);
    }

    @Override
    public int getColor() {
        return 0xFF000000 | aspect.getColor();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(GENERATION);
    }

    public int getGeneration(BlockState state) {
        return state.getValue(GENERATION);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int generation = getGeneration(state);
        if (random.nextInt(3 + generation) != 0) {
            return;
        }
        int threshold = 10;
        int growth = getGrowth(state);
        if (aspect != Aspect.FLUX) {
            if (AuraHelper.getVis(level, pos) <= threshold) {
                if (growth > 0) {
                    level.setBlock(pos, state.setValue(SIZE, growth - 1), 3);
                    AuraHelper.addVis(level, pos, threshold);
                } else if (isTouchingSelf(level, pos)) {
                    level.removeBlock(pos, false);
                    AuraHandler.addVis(level, pos, threshold);
                }
            } else if (AuraHelper.getVis(level, pos) > AuraHandler.getAuraBase(level, pos) + threshold) {
                if (growth < 3 && growth < 5 - generation + pos.asLong() % 3L) {
                    if (AuraHelper.drainVis(level, pos, threshold, false) > 0.0f) {
                        level.setBlock(pos, state.setValue(SIZE, growth + 1), 3);
                    }
                } else if (generation < 4) {
                    BlockPos spreadPos = spreadCrystal(level, pos, random);
                    if (spreadPos != null && AuraHelper.drainVis(level, pos, threshold, false) > 0.0f) {
                        if (random.nextInt(6) == 0) {
                            generation--;
                        }
                        level.setBlock(spreadPos, this.defaultBlockState().setValue(GENERATION, generation + 1), 3);
                    }
                }
            }
        } else {
            if (AuraHelper.getFlux(level, pos) <= threshold) {
                if (growth > 0) {
                    level.setBlock(pos, state.setValue(SIZE, growth - 1), 3);
                    AuraHelper.polluteAura(level, pos, threshold, false);
                } else if (isTouchingSelf(level, pos)) {
                    level.removeBlock(pos, false);
                    AuraHelper.polluteAura(level, pos, threshold, false);
                }
            } else if (AuraHelper.getFlux(level, pos) > AuraHandler.getAuraBase(level, pos) + threshold) {
                if (growth < 3 && growth < 5 - generation + pos.asLong() % 3L) {
                    if (AuraHelper.drainFlux(level, pos, threshold, false) > 0.0f) {
                        level.setBlock(pos, state.setValue(SIZE, growth + 1), 3);
                    }
                } else if (generation < 4) {
                    BlockPos spreadPos = spreadCrystal(level, pos, random);
                    if (spreadPos != null && AuraHelper.drainFlux(level, pos, threshold, false) > 0.0f) {
                        if (random.nextInt(6) == 0) {
                            generation--;
                        }
                        level.setBlock(spreadPos, this.defaultBlockState().setValue(GENERATION, generation + 1), 3);
                    }
                }
            }
        }
    }

    private boolean isTouchingSelf(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            if (level.getBlockState(pos.relative(dir)).getBlock() == this) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        int count = getGrowth(state) + 1;
        for (int i = 0; i < count; i++) {
            ItemStack crystal = ArcaneresearchApiHelper.makeCrystal(aspect);
            if (!crystal.isEmpty()) {
                drops.add(crystal);
            }
        }
        return drops;
    }
}
