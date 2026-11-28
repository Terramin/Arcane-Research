package thaumicenergistics.part;

// EN: Common base for all ThaumicEnergistics AE2 parts.
// RU: Общий базовый класс для всех частей AE2 из ThaumicEnergistics.
// EN: TODO(PART-01): the old part extended RV6 IPart directly; now we extend AEBasePart from the full AE2 artifact.
// RU: TODO(PART-01): старая часть реализовывала IPart из RV6; теперь наследуем AEBasePart из полного артефакта AE2.
// EN: TODO(PART-09): replace the placeholder AE2 model with the original part models from assets/thaumicenergistics/models/part.
// RU: TODO(PART-09): заменить заглушечную модель AE2 оригинальными моделями из assets/.../models/part.

import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.parts.AEBasePart;
import appeng.parts.PartModel;
import net.minecraft.resources.ResourceLocation;

import thaumicenergistics.ThaumicEnergistics;

public abstract class PartBase extends AEBasePart {
    protected PartBase(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        // EN: TODO(PART-02): tune collision boxes for buses and terminals (old code had per-part shapes).
        // RU: TODO(PART-02): подстроить боксы коллизии для шин и терминалов (старый код имел свои формы).
        bch.addBox(2, 2, 2, 14, 14, 14);
    }

    @Override
    public IPartModel getStaticModels() {
        // EN: TODO(PART-09): terminals share one model; give each terminal its own on/off/has_channel states.
        // RU: TODO(PART-09): терминалы使用一个 модель; задать каждому свои состояния on/off/has_channel.
        return new PartModel(ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID,
                "part/essentia_terminal/base"));
    }
}
