package thaumicenergistics.part;

// EN: Essentia export bus: moves essentia from ME storage into a neighbouring container.
// RU: Шина экспорта эссенции: переносит эссенцию из ME в соседний контейнер.
// EN: TODO(PART-03C): apply EssentiaFilter before extracting from ME.
// RU: TODO(PART-03C): применять EssentiaFilter перед извлечением из ME.
// EN: TODO(PART-03D): the TC6 NPE workaround (#361) is intentionally not ported.
// RU: TODO(PART-03D): обход NPE из TC6 (#361) намеренно не переносится.

import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.parts.IPartItem;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aspects.IAspectContainer;
import it.unimi.dsi.fastutil.objects.Object2LongMap;

import thaumicenergistics.integration.appeng.AEEssentiaKey;

public final class PartEssentiaExportBus extends PartEssentiaBusBase {
    public PartEssentiaExportBus(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    protected String getModelPath() {
        return "part/essentia_export_bus/base";
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        boolean didWork = super.tickingRequest(node, ticksSinceLastCall) == TickRateModulation.FASTER;
        IAspectContainer container = getConnectedContainer();
        MEStorage storage = getMEStorage();
        if (container == null || storage == null) {
            return TickRateModulation.SLOWER;
        }

        KeyCounter contents = new KeyCounter();
        storage.getAvailableStacks(contents);
        for (Object2LongMap.Entry<AEKey> entry : contents) {
            if (!(entry.getKey() instanceof AEEssentiaKey key) || !isAllowed(key.getAspect())) {
                continue;
            }
            long amount = Math.min(entry.getLongValue(), getTransferAmount());
            long canExtract = storage.extract(key, amount, Actionable.SIMULATE, getActionSource());
            if (canExtract <= 0) {
                continue;
            }
            int leftover = container.addToContainer(key.getAspect(), (int) canExtract);
            long accepted = canExtract - leftover;
            if (accepted > 0) {
                storage.extract(key, accepted, Actionable.MODULATE, getActionSource());
                didWork = true;
            }
        }
        return didWork ? TickRateModulation.FASTER : TickRateModulation.SAME;
    }
}
