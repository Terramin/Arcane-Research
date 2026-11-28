package thaumicenergistics.tile;

// EN: Exposes the ME network's essentia as an ArcaneResearch aspect source for infusion altars.
// RU: Отдаёт эссенцию ME в виде источника аспектов для инфузии.
// EN: RV6 TileInfusionProvider parity: IAspectSource backed by MEStorage; client aspect mirror and the
// RU: Паритет RV6 TileInfusionProvider: IAspectSource поверх MEStorage; клиентская копия аспектов и
// EN: grid node host now come from TileNetwork / IManagedGridNode instead of the removed RV6 grid API.
// RU: хост узла сети теперь берётся из TileNetwork / IManagedGridNode вместо удалённого API RV6.
// EN: TODO(TILE-INF-01): client mirror updates only on block updates (no watcher for live ME changes).
// RU: TODO(TILE-INF-01): клиентская копия обновляется только при update блока (без watcher'а живых изменений ME).

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectSource;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import thaumicenergistics.init.ThEBlocks;
import thaumicenergistics.integration.appeng.AEEssentiaKey;

public final class TileInfusionProvider extends TileNetwork implements IAspectSource {
    /** EN: Client-side mirror used by goggles to draw aspect icons. RU: Клиентская копия для очков аспектов. */
    private final AspectList clientAspects = new AspectList();

    public TileInfusionProvider(BlockPos pos, BlockState state) {
        super(ThEBlocks.INFUSION_PROVIDER_BE.get(), pos, state);
    }

    private MEStorage storage() {
        var grid = getMainNode().getGrid();
        return grid == null ? null : grid.getStorageService().getInventory();
    }

    @Override
    public AspectList getAspects() {
        if (level != null && level.isClientSide) {
            return clientAspects;
        }
        AspectList result = new AspectList();
        MEStorage storage = storage();
        if (storage == null) return result;
        KeyCounter counter = new KeyCounter();
        storage.getAvailableStacks(counter);
        for (Object2LongMap.Entry<appeng.api.stacks.AEKey> entry : counter) {
            if (entry.getKey() instanceof AEEssentiaKey key) {
                result.add(key.getAspect(), (int) Math.min(Integer.MAX_VALUE, entry.getLongValue()));
            }
        }
        return result;
    }

    @Override
    public void setAspects(AspectList aspects) {
        // EN: The ME network is the source of truth; direct set is not supported.
        // RU: Источник истины — сеть ME; прямая установка не поддерживается.
    }

    @Override
    public boolean doesContainerAccept(Aspect aspect) {
        return aspect != null && storage() != null;
    }

    @Override
    public int addToContainer(Aspect aspect, int amount) {
        MEStorage storage = storage();
        if (storage == null) return amount;
        return (int) storage.insert(AEEssentiaKey.of(aspect), amount, Actionable.MODULATE,
                IActionSource.empty());
    }

    @Override
    public boolean takeFromContainer(Aspect aspect, int amount) {
        MEStorage storage = storage();
        if (storage == null) return false;
        return storage.extract(AEEssentiaKey.of(aspect), amount, Actionable.MODULATE,
                IActionSource.empty()) == amount;
    }

    @Override
    public boolean doesContainerContainAmount(Aspect aspect, int amount) {
        return containerContains(aspect) >= amount;
    }

    @Override
    public int containerContains(Aspect aspect) {
        MEStorage storage = storage();
        if (storage == null) return 0;
        return (int) Math.min(Integer.MAX_VALUE,
                storage.extract(AEEssentiaKey.of(aspect), Long.MAX_VALUE, Actionable.SIMULATE,
                        IActionSource.empty()));
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean takeFromContainer(AspectList aspects) {
        for (Aspect aspect : aspects.getAspects()) {
            if (!takeFromContainer(aspect, aspects.getAmount(aspect))) return false;
        }
        return true;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean doesContainerContain(AspectList aspects) {
        for (Aspect aspect : aspects.getAspects()) {
            if (containerContains(aspect) < aspects.getAmount(aspect)) return false;
        }
        return true;
    }

    @Override
    public boolean isBlocked() {
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (level == null || !level.isClientSide) {
            getAspects().writeToNBT(tag, "storedAspects");
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("storedAspects", CompoundTag.TAG_LIST)) {
            clientAspects.readFromNBT(tag, "storedAspects");
        }
    }
}
