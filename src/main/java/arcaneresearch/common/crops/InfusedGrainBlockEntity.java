package arcaneresearch.common.crops;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.NotNull;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectContainer;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

 
public final class InfusedGrainBlockEntity extends BlockEntity implements IAspectContainer {
    public static final int MAX_TENDENCIES = 50;
    public static final int MAX_ABSORBED = 5;
    public static final int GROWTH_LIGHT = 9;

    private Aspect aspect = Aspect.AIR;
    private AspectList tendencies = new AspectList();

    public InfusedGrainBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INFUSED_GRAIN.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, InfusedGrainBlockEntity grain) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (level.getMaxLocalRawBrightness(pos.above()) >= GROWTH_LIGHT
                && grain.growthRoll(level.getRandom())) {
            int age = state.getValue(BlockStateProperties.AGE_7);
            if (age < 7) {
                level.setBlock(pos, state.setValue(BlockStateProperties.AGE_7, age + 1), 3);
            }
        }
        if (grain.exchangeRoll(level.getRandom())) {
            grain.exchange(serverLevel, serverLevel.getRandom());
        }
    }

    public Aspect getAspect() {
        return aspect;
    }

    public AspectList getTendencies() {
        return tendencies;
    }

    public int tendency(Aspect aspect) {
        return tendencies.getAmount(aspect);
    }



    public int tendencyOfPrimal(Aspect primal) {
        int total = tendency(primal);
        for (Aspect aspect : tendencies.getAspects()) {
            if (aspect != primal && CropKind.primalOf(aspect) == primal) {
                total += tendency(aspect);
            }
        }
        return total;
    }

    public void setup(Aspect aspect, AspectList tendencies) {
        this.aspect = aspect == null ? Aspect.AIR : aspect;
        this.tendencies = tendencies == null ? new AspectList() : tendencies.copy();
        refreshKind();
        sync();
    }

    public void setAspect(Aspect aspect) {
        this.aspect = aspect == null ? Aspect.AIR : aspect;
        refreshKind();
        sync();
    }

    private void refreshKind() {
        if (level == null || !(getBlockState().getBlock() instanceof InfusedGrainBlock crop)) {
            return;
        }
        BlockState updated = crop.withAspect(getBlockState(), aspect);
        if (updated != getBlockState()) {
            level.setBlock(worldPosition, updated, 2);
        }
    }

    public boolean growthRoll(RandomSource random) {
        int amount = tendencyOfPrimal(Aspect.WATER);
        return random.nextInt(Math.max(1, (2510 - amount * amount) * 6)) == 0;
    }

    public boolean exchangeRoll(RandomSource random) {
        int amount = tendencyOfPrimal(Aspect.AIR);
        return random.nextInt(Math.max(1, (2550 - amount * amount) * 10)) == 0 && !aspect.isPrimal();
    }

    private void exchange(ServerLevel level, RandomSource random) {
        for (Direction direction : Direction.values()) {
            BlockEntity neighbour = level.getBlockEntity(worldPosition.relative(direction));
            if (!(neighbour instanceof InfusedGrainBlockEntity other)) {
                continue;
            }

            if (tendency(other.aspect) < MAX_ABSORBED) {
                tendencies.add(other.aspect, 1);
                reduceSaturatedAspects(random);
                sync();
                return;
            }
            Aspect[] candidates = other.tendencies.getAspects();
            if (candidates.length == 0) {
                continue;
            }
            Aspect chosen = candidates[random.nextInt(candidates.length)];
            if (other.tendency(chosen) >= tendency(chosen)) {
                other.tendencies.remove(chosen, 1);
                tendencies.add(chosen, 1);
                other.sync();
                reduceSaturatedAspects(random);
                sync();
            }
            return;
        }
    }

    public void reduceSaturatedAspects(RandomSource random) {
        int excess = total() - MAX_TENDENCIES;
        while (excess > 0) {
            List<Aspect> candidates = List.of(tendencies.getAspects());
            if (candidates.isEmpty()) {
                break;
            }
            tendencies.remove(candidates.get(random.nextInt(candidates.size())), 1);
            excess--;
        }
    }

    private int total() {
        int total = 0;
        for (Aspect aspect : tendencies.getAspects()) {
            total += tendencies.getAmount(aspect);
        }
        return total;
    }

    private void sync() {
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public AspectList getAspects() {
        return new AspectList().add(aspect, 1);
    }

    @Override
    public void setAspects(AspectList aspects) {

    }

    @Override
    public boolean doesContainerAccept(Aspect aspect) {
        return false;
    }

    @Override
    public int addToContainer(Aspect aspect, int amount) {
        return amount;
    }

    @Override
    public boolean takeFromContainer(Aspect aspect, int amount) {
        return false;
    }

    /**
     * @deprecated use the per-aspect overload {@link #takeFromContainer(Aspect, int)};
     *             no equivalent single call exists.
     */
    @Override
    @Deprecated
    public boolean takeFromContainer(AspectList aspects) {
        return false;
    }

    @Override
    public boolean doesContainerContainAmount(Aspect aspect, int amount) {
        return false;
    }

    /**
     * @deprecated use {@link #doesContainerContainAmount(Aspect, int)} per aspect;
     *             no equivalent single call exists.
     */
    @Override
    @Deprecated
    public boolean doesContainerContain(AspectList aspects) {
        return false;
    }

    @Override
    public int containerContains(Aspect aspect) {
        return 0;
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        tag.putString("aspect", aspect.getTag());
        CompoundTag list = new CompoundTag();
        tendencies.writeToNBT(list);
        tag.put("tendencies", list);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        Aspect parsed = Aspect.getAspect(tag.getStringOr("aspect", ""));
        aspect = parsed == null ? Aspect.AIR : parsed;
        tendencies = new AspectList();
        tendencies.readFromNBT(tag.getCompoundOrEmpty("tendencies"));
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putString("aspect", aspect.getTag());
        CompoundTag list = new CompoundTag();
        tendencies.writeToNBT(list);
        tag.put("tendencies", list);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
