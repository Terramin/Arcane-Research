package thaumicenergistics.integration.appeng;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.network.chat.Component;

/** EN: Wraps an ME storage so only essentia keys are exposed. RU: Обёртка ME-хранилища, показывающая только эссенцию. */
public final class EssentiaOnlyStorage implements MEStorage {
    private final MEStorage delegate;

    public EssentiaOnlyStorage(MEStorage delegate) {
        this.delegate = delegate;
    }

    @Override
    public Component getDescription() {
        return Component.translatable("container.thaumicenergistics.essentia");
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEEssentiaKey)) return amount;
        return delegate.insert(what, amount, mode, source);
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof AEEssentiaKey)) return 0;
        return delegate.extract(what, amount, mode, source);
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        KeyCounter all = new KeyCounter();
        delegate.getAvailableStacks(all);
        for (Object2LongMap.Entry<AEKey> entry : all) {
            if (entry.getKey() instanceof AEEssentiaKey) {
                out.add(entry.getKey(), entry.getLongValue());
            }
        }
    }
}
