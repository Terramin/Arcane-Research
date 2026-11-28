package thaumicenergistics.integration.appeng.grid;

// EN: Bridge between an ArcaneResearch IAspectContainer and AE2's MEStorage.
// RU: Мост между IAspectContainer из ArcaneResearch и MEStorage из AE2.
// EN: Replaces the old RV6 EssentiaContainerAdapter (IMEInventoryHandler + TC capability).
// RU: Заменяет старый EssentiaContainerAdapter из RV6 (IMEInventoryHandler + TC capability).
// EN: TODO(AE2-07): implement a real SIMULATE path; the old "add then take back" hack is unsafe on jars.
// RU: TODO(AE2-07): реализовать настоящий SIMULATE; старый трюк «добавил и забрал назад» небезопасен для банок.
// EN: TODO(AE2-32): hook up EssentiaFilter (aspect whitelist) once the filter UI is ported (phase 5).
// RU: TODO(AE2-32): подключить EssentiaFilter (белый список аспектов) после переноса GUI фильтра (фаза 5).
// EN: TODO(AE2-33): post IStorageProvider.requestUpdate(...) when the container contents change.
// RU: TODO(AE2-33): посылать IStorageProvider.requestUpdate(...) при изменении содержимого контейнера.

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IAspectContainer;
import net.minecraft.network.chat.Component;

import thaumicenergistics.integration.appeng.AEEssentiaKey;

public final class EssentiaContainerAdapter implements MEStorage {
    private final IAspectContainer container;

    public EssentiaContainerAdapter(IAspectContainer container) {
        this.container = container;
    }

    @Override
    public Component getDescription() {
        return Component.translatable("container.thaumicenergistics.essentia");
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEEssentiaKey key) || amount <= 0) {
            return amount;
        }
        Aspect aspect = key.getAspect();
        if (!container.doesContainerAccept(aspect)) {
            return amount;
        }
        if (mode == Actionable.SIMULATE) {
            // EN: TODO(AE2-07): query remaining capacity without mutating the container.
            // RU: TODO(AE2-07): запрашивать остаток ёмкости без изменения контейнера.
            return 0;
        }
        int left = container.addToContainer(aspect, (int) Math.min(amount, Integer.MAX_VALUE));
        return Math.max(0, left);
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEEssentiaKey key) || amount <= 0) {
            return 0;
        }
        Aspect aspect = key.getAspect();
        long available = container.containerContains(aspect);
        long toTake = Math.min(amount, available);
        if (toTake <= 0) {
            return 0;
        }
        if (mode == Actionable.SIMULATE) {
            return toTake;
        }
        return container.takeFromContainer(aspect, (int) toTake) ? toTake : 0;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        AspectList aspects = container.getAspects();
        if (aspects == null) {
            // EN: TODO(AE2-34): containers must never return null; log and return empty for now.
            // RU: TODO(AE2-34): контейнеры не должны возвращать null; пока логируем и возвращаем пустой список.
            return;
        }
        for (Aspect aspect : aspects.getAspects()) {
            int amount = aspects.getAmount(aspect);
            if (amount > 0) {
                out.add(AEEssentiaKey.of(aspect), amount);
            }
        }
    }
}
