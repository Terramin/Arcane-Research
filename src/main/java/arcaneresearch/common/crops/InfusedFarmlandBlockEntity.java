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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

 
public final class InfusedFarmlandBlockEntity extends BlockEntity implements IAspectContainer {
    public static final int MAX_ASPECTS = 20;

    private AspectList aspects = new AspectList();

    public InfusedFarmlandBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INFUSED_FARMLAND.get(), pos, state);
    }

    public AspectList getAspects() {
        return aspects;
    }

    @Override
    public void setAspects(AspectList aspects) {
        this.aspects = aspects;
        sync();
    }

    public void addResidue(Aspect aspect, int amount) {
        if (aspect == null || amount <= 0 || total() >= MAX_ASPECTS) {
            return;
        }
        aspects.add(aspect, Math.min(amount, MAX_ASPECTS - total()));
        sync();
    }

    private int total() {
        int total = 0;
        for (Aspect aspect : aspects.getAspects()) {
            total += aspects.getAmount(aspect);
        }
        return total;
    }

    public void reduceSaturatedAspects(RandomSource random) {
        int excess = total() - MAX_ASPECTS;
        while (excess > 0) {
            List<Aspect> candidates = List.of(aspects.getAspects());
            if (candidates.isEmpty()) {
                break;
            }
            aspects.remove(candidates.get(random.nextInt(candidates.size())), 1);
            excess--;
        }
        sync();
    }

    private void sync() {
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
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
        return containerContains(aspect) >= amount;
    }

    @Override
    @Deprecated
    public boolean doesContainerContain(AspectList aspects) {
        for (Aspect aspect : aspects.getAspects()) {
            if (!doesContainerContainAmount(aspect, aspects.getAmount(aspect))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int containerContains(Aspect aspect) {
        return aspects.getAmount(aspect);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        CompoundTag list = new CompoundTag();
        aspects.writeToNBT(list);
        tag.put("aspectList", list);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        aspects = new AspectList();
        aspects.readFromNBT(tag.getCompoundOrEmpty("aspectList"));
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        CompoundTag list = new CompoundTag();
        aspects.writeToNBT(list);
        tag.put("aspectList", list);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
