package thaumicenergistics.tile;

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectSource;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import thaumicenergistics.init.ThEBlocks;
import thaumicenergistics.integration.appeng.AEEssentiaKey;

/** EN: Exposes the ME network's essentia as an ArcaneResearch aspect source for infusion altars. RU: Отдаёт эссенцию ME в виде источника аспектов для инфузии. */
public final class TileInfusionProvider extends BlockEntity implements IAspectSource {
    public TileInfusionProvider(BlockPos pos, BlockState state) {
        super(ThEBlocks.INFUSION_PROVIDER_BE.get(), pos, state);
    }

    private MEStorage storage() {
        var host = GridHelper.getNodeHost(level, worldPosition);
        if (host != null) {
            var node = host.getGridNode(Direction.UP);
            if (node != null && node.getGrid() != null) {
                return node.getGrid().getStorageService().getInventory();
            }
        }
        return null;
    }

    @Override
    public AspectList getAspects() {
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
}
