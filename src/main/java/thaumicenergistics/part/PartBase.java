package thaumicenergistics.part;

// EN: Common base for all ThaumicEnergistics AE2 parts.
// RU: Общий базовый класс для всех частей AE2 из ThaumicEnergistics.
// EN: Ported from RV6 PartBase/PartSharedTerminal: collision boxes and terminal visual states.
// RU: Перенесено из RV6 PartBase/PartSharedTerminal: боксы коллизии и визуальные состояния терминала.
// EN: TODO(PART-VIS-02): only the visual methods are ported here; network/GUI behaviour stays in subclasses.
// RU: TODO(PART-VIS-02): здесь перенесены только визуальные методы; сеть/GUI остаются в подклассах.

import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.parts.AEBasePart;

public abstract class PartBase extends AEBasePart {
    protected PartBase(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        // EN: RV6 PartSharedTerminal boxes (beam + screen).
        // RU: Боксы RV6 PartSharedTerminal (корпус + экран).
        bch.addBox(2, 2, 14, 14, 14, 16);
        bch.addBox(4, 4, 13, 12, 12, 14);
    }

    /** EN: Model prefix for the terminal subclass. RU: Префикс моделей для подкласса терминала. */
    protected String getModelPrefix() {
        return "part/essentia_terminal";
    }

    @Override
    public IPartModel getStaticModels() {
        return ThEPartModels.select(ThEPartModels.terminal(getModelPrefix()), isPowered(), isActive());
    }
}
