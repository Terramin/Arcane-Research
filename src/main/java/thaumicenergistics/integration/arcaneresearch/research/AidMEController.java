package thaumicenergistics.integration.arcaneresearch.research;

// EN: Theorycraft aid exposing an AE2 controller as a required item.
// RU: Помощник теории, требующий контроллер AE2 как предмет.
/** EN: Theorycraft aid that grants AE-themed cards when an ME controller is on the table. RU: Помощник теории с картами AE2. */

import appeng.core.definitions.AEBlocks;
import arcaneresearch.api.research.theorycraft.ITheorycraftAid;
import arcaneresearch.api.research.theorycraft.TheorycraftCard;
import net.minecraft.world.item.ItemStack;

public final class AidMEController implements ITheorycraftAid {
    @Override
    public Object getAidObject() {
        return AEBlocks.CONTROLLER.asItem().getDefaultInstance();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<? extends TheorycraftCard>[] getCards() {
        return new Class[] { CardTinkerAE.class };
    }
}
