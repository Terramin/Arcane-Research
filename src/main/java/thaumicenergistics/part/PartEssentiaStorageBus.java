package thaumicenergistics.part;

// EN: Essentia storage bus: exposes a neighbouring ArcaneResearch essentia container to ME.
// RU: Шина хранения эссенции: открывает соседний контейнер эссенции ArcaneResearch для ME.
// EN: NOTE(PART-05): restore the RV6 filter (63 slots) and 5 upgrade slots in the container/GUI.
// RU: NOTE(PART-05): вернуть фильтр RV6 (63 слота) и 5 слотов апгрейдов в контейнере/GUI.
// EN: TODO(PART-BOX-02): collision boxes ported 1:1 from RV6 PartEssentiaStorageBus.
// RU: TODO(PART-BOX-02): боксы коллизии перенесены 1:1 из RV6 PartEssentiaStorageBus.

import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;

public final class PartEssentiaStorageBus extends PartEssentiaBusBase {
    public PartEssentiaStorageBus(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    protected String getModelPath() {
        return "part/essentia_storage_bus/base";
    }

    @Override
    public void getBoxes(IPartCollisionHelper box) {
        box.addBox(3, 3, 15, 13, 13, 16);
        box.addBox(2, 2, 14, 14, 14, 15);
        box.addBox(5, 5, 12, 11, 11, 14);
    }
}
