package thaumicenergistics.part;

// EN: Essentia import bus: moves essentia from a neighbouring container into ME storage.
// RU: Шина импорта эссенции: переносит эссенцию из соседнего контейнера в хранилище ME.
// EN: TODO(PART-04C): apply EssentiaFilter (aspect whitelist) before transferring.
// RU: TODO(PART-04C): применять EssentiaFilter (белый список аспектов) перед передачей.
// EN: TODO(PART-04B): transfer amount is fixed at 1 until AE2 speed upgrades are wired in.
// RU: TODO(PART-04B): объём передачи пока равен 1, пока не подключены апгрейды скорости AE2.

import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.parts.IPartItem;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectContainer;

import thaumicenergistics.integration.appeng.AEEssentiaKey;

public final class PartEssentiaImportBus extends PartEssentiaBusBase {
    public PartEssentiaImportBus(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        boolean didWork = super.tickingRequest(node, ticksSinceLastCall) == TickRateModulation.FASTER;
        IAspectContainer container = getConnectedContainer();
        MEStorage storage = getMEStorage();
        if (container == null || storage == null) {
            return TickRateModulation.SLOWER;
        }

        AspectList aspects = container.getAspects();
        if (aspects == null) {
            return TickRateModulation.SLOWER;
        }

        for (Aspect aspect : aspects.getAspects()) {
            if (!isAllowed(aspect)) {
                continue;
            }
            int available = container.containerContains(aspect);
            int amount = Math.min(available, getTransferAmount());
            if (amount <= 0) {
                continue;
            }
            AEEssentiaKey key = AEEssentiaKey.of(aspect);
            long remainder = storage.insert(key, amount, Actionable.SIMULATE, getActionSource());
            long accepted = amount - remainder;
            if (accepted <= 0) {
                continue;
            }
            if (container.takeFromContainer(aspect, (int) accepted)) {
                storage.insert(key, accepted, Actionable.MODULATE, getActionSource());
                didWork = true;
            }
        }
        return didWork ? TickRateModulation.FASTER : TickRateModulation.SAME;
    }
}
