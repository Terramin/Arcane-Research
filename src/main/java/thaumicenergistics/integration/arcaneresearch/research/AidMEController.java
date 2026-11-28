package thaumicenergistics.integration.arcaneresearch.research;

// EN: Theorycraft aid exposing an AE2 controller as a required item.
// RU: Помощник теории, требующий контроллер AE2 как предмет.
// EN: TODO(TC-03): register this aid in TheorycraftManager and fill the card array.
// RU: TODO(TC-03): зарегистрировать помощника в TheorycraftManager и заполнить массив карточек.

import arcaneresearch.api.research.theorycraft.ITheorycraftAid;
import arcaneresearch.api.research.theorycraft.TheorycraftCard;
import net.minecraft.world.item.ItemStack;

public final class AidMEController implements ITheorycraftAid {
    @Override
    public Object getAidObject() {
        // EN: TODO(TC-03B): return AEBlocks.CONTROLLER.asItem().getDefaultInstance() once AE2 registry is available.
        // RU: TODO(TC-03B): вернуть AEBlocks.CONTROLLER.asItem() после доступности реестра AE2.
        return ItemStack.EMPTY;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<? extends TheorycraftCard>[] getCards() {
        // EN: TODO(TC-03C): return new Class[]{CardTinkerAE.class} once the card is fully implemented.
        // RU: TODO(TC-03C): вернуть new Class[]{CardTinkerAE.class} после полной реализации карточки.
        return new Class[0];
    }
}
