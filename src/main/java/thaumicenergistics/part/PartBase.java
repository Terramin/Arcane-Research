package thaumicenergistics.part;

// EN: Common base for all ThaumicEnergistics AE2 parts.
// RU: Общий базовый класс для всех частей AE2 из ThaumicEnergistics.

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
        bch.addBox(2, 2, 2, 14, 14, 14);
    }

    @Override
    public IPartModel getStaticModels() {
        return new PartModel(ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID,
                "part/essentia_terminal/base"));
    }
}
