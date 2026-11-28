package thaumicenergistics.integration.appeng.grid;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectContainer;
import arcaneresearch.common.tiles.essentia.TileJar;
import net.minecraft.network.chat.Component;

import thaumicenergistics.integration.appeng.AEEssentiaKey;
import thaumicenergistics.util.EssentiaFilter;

/** EN: Bridge between an ArcaneResearch aspect container and AE2's MEStorage. RU: Мост между контейнером аспектов и MEStorage. */
public final class EssentiaContainerAdapter implements MEStorage {
    private final IAspectContainer container;
    private final EssentiaFilter filter;

    public EssentiaContainerAdapter(IAspectContainer container) {
        this(container, null);
    }

    public EssentiaContainerAdapter(IAspectContainer container, EssentiaFilter filter) {
        this.container = container;
        this.filter = filter;
    }

    @Override
    public Component getDescription() {
        return Component.translatable("container.thaumicenergistics.essentia");
    }

    private boolean allowed(Aspect aspect) {
        return filter == null || filter.isInFilter(aspect);
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEEssentiaKey key) || amount <= 0) return amount;
        Aspect aspect = key.getAspect();
        if (!allowed(aspect) || !container.doesContainerAccept(aspect)) return amount;
        if (mode == Actionable.SIMULATE) {
            // EN: Jars have a fixed capacity; other containers use doesContainerAccept as the hint.
            // RU: Банки имеют фиксированную ёмкость; остальные контейнеры используют doesContainerAccept.
            if (container instanceof TileJar jar) {
                Aspect stored = jar.getAspects().getAspects().length == 0
                        ? aspect : jar.getAspects().getAspects()[0];
                int used = stored == aspect ? jar.containerContains(aspect) : 0;
                int remaining = Math.max(0, TileJar.CAPACITY - used);
                return Math.max(0, amount - remaining);
            }
            return 0;
        }
        int left = container.addToContainer(aspect, (int) Math.min(amount, Integer.MAX_VALUE));
        return Math.max(0, left);
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEEssentiaKey key) || amount <= 0) return 0;
        Aspect aspect = key.getAspect();
        if (!allowed(aspect)) return 0;
        long available = container.containerContains(aspect);
        long toTake = Math.min(amount, available);
        if (toTake <= 0) return 0;
        if (mode == Actionable.SIMULATE) return toTake;
        return container.takeFromContainer(aspect, (int) toTake) ? toTake : 0;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        AspectList aspects = container.getAspects();
        if (aspects == null) return;
        for (Aspect aspect : aspects.getAspects()) {
            int amount = aspects.getAmount(aspect);
            if (amount > 0 && allowed(aspect)) {
                out.add(AEEssentiaKey.of(aspect), amount);
            }
        }
    }
}
