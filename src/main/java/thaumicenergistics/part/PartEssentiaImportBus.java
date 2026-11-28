package thaumicenergistics.part;

// EN: Essentia import bus: moves essentia from a neighbouring container into ME storage.
// RU: Шина импорта эссенции: переносит эссенцию из соседнего контейнера в хранилище ME.
// EN: TODO(PART-BOX-01): collision boxes ported 1:1 from RV6 PartEssentiaImportBus.
// RU: TODO(PART-BOX-01): боксы коллизии перенесены 1:1 из RV6 PartEssentiaImportBus.

import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.parts.IPartCollisionHelper;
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
    public void getBoxes(IPartCollisionHelper box) {
        box.addBox(6, 6, 11, 10, 10, 13);
        box.addBox(5, 5, 13, 11, 11, 14);
        box.addBox(4, 4, 14, 12, 12, 16);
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
