package arcaneresearch.common.crops;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.items.crops.InfusedGrainItem;
import arcaneresearch.common.items.crops.InfusedSeedsItem;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Aspect-infused grain crop. The seed decides which aspect it grows. */
public final class InfusedGrainBlock extends CropBlock implements EntityBlock {
    public static final EnumProperty<CropKind> KIND = EnumProperty.create("kind", CropKind.class);

    public InfusedGrainBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .instabreak()
                .sound(SoundType.CROP));
        registerDefaultState(defaultBlockState().setValue(KIND, CropKind.GENERIC));
    }

    public BlockState stateFor(Aspect aspect) {
        return defaultBlockState().setValue(KIND, CropKind.of(aspect));
    }

    public BlockState withAspect(BlockState state, Aspect aspect) {
        return state.setValue(KIND, CropKind.of(aspect));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(KIND);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InfusedGrainBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.INFUSED_GRAIN.get()) {
            return null;
        }
        return (tickLevel, pos, tickState, entity) ->
                InfusedGrainBlockEntity.tick(tickLevel, pos, tickState, (InfusedGrainBlockEntity) entity);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof InfusedFarmlandBlock;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return false;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Growth is driven by the block entity tick instead.
    }

    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(getMaxAge(), getAge(state) + getBonemealAgeIncrease(level));
        level.setBlock(pos, state.setValue(BlockStateProperties.AGE_7, age), 2);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.INFUSED_SEEDS.get();
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ServerLevel level = params.getLevel();
        BlockEntity entity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        Vec3 origin = params.getOptionalParameter(LootContextParams.ORIGIN);
        if (!(entity instanceof InfusedGrainBlockEntity) && origin != null) {
            entity = level.getBlockEntity(BlockPos.containing((Position) origin));
        }
        if (!(entity instanceof InfusedGrainBlockEntity grain)) {
            return List.of();
        }
        return drops(level, grain, isMaxAge(state), level.getRandom(), state.getValue(KIND));
    }

    public static List<ItemStack> drops(ServerLevel level, InfusedGrainBlockEntity grain, boolean mature,
                                        RandomSource random, CropKind kind) {
        List<ItemStack> result = new ArrayList<>();
        Aspect aspect = grain.getAspect();
        if (aspect == null) {
            return result;
        }

        // Fire tendencies let the crop mutate its aspect with the residue left
        // in the soil by previous harvests, breeding new aspects.
        Aspect dropped = aspect;
        if (mature && level.getBlockEntity(grain.getBlockPos().below())
                instanceof InfusedFarmlandBlockEntity farmland) {
            int fire = grain.tendencyOfPrimal(Aspect.FIRE);
            for (Aspect residue : farmland.getAspects().getAspects()) {
                int amount = farmland.getAspects().getAmount(residue);
                if (random.nextInt(10) < (fire + 1) * amount * amount) {
                    Aspect combined = arcaneresearch.common.lib.research.ResearchManager
                            .getCombinationResult(residue, aspect);
                    if (combined != null) {
                        dropped = combined;
                        break;
                    }
                }
            }
        }

        ItemStack seeds = InfusedSeedsItem.stackFor(dropped);
        InfusedSeedsItem.setTendencies(seeds, grain.getTendencies());
        int entropy = grain.tendencyOfPrimal(Aspect.ENTROPY);
        while (random.nextInt(10000) < entropy * entropy) {
            seeds.grow(1);
        }
        result.add(seeds);

        if (mature) {
            fertilizeSoil(level, grain, random);
            ItemStack grainStack = InfusedGrainItem.stackFor(dropped);
            result.add(grainStack);
            int order = grain.tendencyOfPrimal(Aspect.ORDER);
            while (random.nextInt(75) < order) {
                result.add(grainStack.copy());
            }
        }
        return result;
    }

    private static void fertilizeSoil(ServerLevel level, InfusedGrainBlockEntity grain, RandomSource random) {
        if (!(level.getBlockEntity(grain.getBlockPos().below()) instanceof InfusedFarmlandBlockEntity farmland)) {
            return;
        }
        int earth = grain.tendencyOfPrimal(Aspect.EARTH);
        do {
            farmland.addResidue(grain.getAspect(), 1);
            farmland.reduceSaturatedAspects(random);
        } while (random.nextInt(55) < earth);
    }
}
