package thaumicenergistics.part;

// EN: Essentia storage bus: exposes a neighbouring ArcaneResearch essentia container to ME.
// RU: Шина хранения эссенции: открывает соседний контейнер эссенции ArcaneResearch для ME.
// EN: NOTE(PART-05): restore the RV6 filter (63 slots) and 5 upgrade slots in the container/GUI.
// RU: NOTE(PART-05): вернуть фильтр RV6 (63 слота) и 5 слотов апгрейдов в контейнере/GUI.

import appeng.api.parts.IPartItem;

public final class PartEssentiaStorageBus extends PartEssentiaBusBase {
    public PartEssentiaStorageBus(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    protected String getModelPath() {
        return "part/essentia_storage_bus/base";
    }
}
